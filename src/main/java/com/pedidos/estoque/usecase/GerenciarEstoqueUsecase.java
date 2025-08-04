package com.pedidos.estoque.usecase;

import com.pedidos.estoque.domain.Estoque;
import com.pedidos.estoque.domain.MovimentacaoEstoque;
import com.pedidos.estoque.exception.EstoqueInsuficienteException;
import com.pedidos.estoque.exception.EstoqueNaoEncontradoException;
import com.pedidos.estoque.gateway.EstoqueCacheGateway;
import com.pedidos.estoque.gateway.EstoqueGateway;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class GerenciarEstoqueUsecase {

    private final EstoqueGateway estoqueGateway;
    private final EstoqueCacheGateway cacheGateway;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String ESTOQUE_TOPIC = "estoque-events";

    @Transactional
    public Estoque criarEstoque(String produtoSku, Integer quantidadeInicial, Integer quantidadeMinima) {
        log.info("Criando estoque para produto SKU: {}", produtoSku);

        if (estoqueGateway.existePorProdutoSku(produtoSku)) {
            throw new IllegalArgumentException("Já existe estoque para o produto: " + produtoSku);
        }

        Estoque estoque = new Estoque(produtoSku, quantidadeInicial, quantidadeMinima);
        Estoque estoqueSalvo = estoqueGateway.salvar(estoque);

        // Atualizar cache
        cacheGateway.atualizarEstoque(produtoSku, quantidadeInicial);

        // Registrar movimentação
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque(
                produtoSku,
                MovimentacaoEstoque.TipoMovimentacao.ENTRADA,
                quantidadeInicial,
                "Criação inicial do estoque"
        );
        estoqueGateway.salvarMovimentacao(movimentacao);

        // Publicar evento
        publicarEvento("ESTOQUE_CRIADO", estoqueSalvo, quantidadeInicial);

        log.info("Estoque criado com sucesso. ID: {}", estoqueSalvo.getId());
        return estoqueSalvo;
    }

    @Transactional
    public void reservarEstoque(String produtoSku, Integer quantidade, String pedidoId) {
        log.info("Reservando estoque. SKU: {}, Quantidade: {}, Pedido: {}", produtoSku, quantidade, pedidoId);

        Estoque estoque = buscarEstoquePorSku(produtoSku);

        if (!estoque.temEstoqueDisponivel(quantidade)) {
            throw new EstoqueInsuficienteException(
                    String.format("Estoque insuficiente para o produto %s. Disponível: %d, Solicitado: %d",
                            produtoSku, estoque.getQuantidadeDisponivel(), quantidade)
            );
        }

        estoque.reservarEstoque(quantidade);
        estoqueGateway.salvar(estoque);

        // Atualizar cache
        cacheGateway.atualizarEstoque(produtoSku, estoque.getQuantidadeDisponivel());

        // Registrar movimentação
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque(
                produtoSku,
                MovimentacaoEstoque.TipoMovimentacao.RESERVA,
                quantidade,
                "Reserva para pedido: " + pedidoId
        );
        movimentacao.setPedidoId(pedidoId);
        estoqueGateway.salvarMovimentacao(movimentacao);

        // Publicar evento
        publicarEvento("ESTOQUE_RESERVADO", estoque, quantidade);

        log.info("Estoque reservado com sucesso");
    }

    @Transactional
    public void liberarReserva(String produtoSku, Integer quantidade, String pedidoId) {
        log.info("Liberando reserva. SKU: {}, Quantidade: {}, Pedido: {}", produtoSku, quantidade, pedidoId);

        Estoque estoque = buscarEstoquePorSku(produtoSku);
        estoque.liberarReserva(quantidade);
        estoqueGateway.salvar(estoque);

        // Atualizar cache
        cacheGateway.atualizarEstoque(produtoSku, estoque.getQuantidadeDisponivel());

        // Registrar movimentação
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque(
                produtoSku,
                MovimentacaoEstoque.TipoMovimentacao.LIBERACAO_RESERVA,
                quantidade,
                "Liberação de reserva do pedido: " + pedidoId
        );
        movimentacao.setPedidoId(pedidoId);
        estoqueGateway.salvarMovimentacao(movimentacao);

        // Publicar evento
        publicarEvento("ESTOQUE_LIBERADO", estoque, quantidade);

        log.info("Reserva liberada com sucesso");
    }

    @Transactional
    public void confirmarReserva(String produtoSku, Integer quantidade, String pedidoId) {
        log.info("Confirmando reserva. SKU: {}, Quantidade: {}, Pedido: {}", produtoSku, quantidade, pedidoId);

        Estoque estoque = buscarEstoquePorSku(produtoSku);
        estoque.confirmarReserva(quantidade);
        estoqueGateway.salvar(estoque);

        // Cache não precisa ser atualizado pois quantidade disponível não muda

        // Registrar movimentação
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque(
                produtoSku,
                MovimentacaoEstoque.TipoMovimentacao.CONFIRMACAO_RESERVA,
                quantidade,
                "Confirmação de reserva do pedido: " + pedidoId
        );
        movimentacao.setPedidoId(pedidoId);
        estoqueGateway.salvarMovimentacao(movimentacao);

        // Publicar evento
        publicarEvento("ESTOQUE_CONFIRMADO", estoque, quantidade);

        log.info("Reserva confirmada com sucesso");
    }

    public Estoque buscarEstoquePorSku(String produtoSku) {
        return estoqueGateway.buscarPorProdutoSku(produtoSku)
                .orElseThrow(() -> new EstoqueNaoEncontradoException("Estoque não encontrado para o produto: " + produtoSku));
    }

    public Integer consultarQuantidadeDisponivel(String produtoSku) {
        // Primeiro tenta buscar no cache
        Integer quantidadeCache = cacheGateway.buscarQuantidade(produtoSku);
        if (quantidadeCache != null) {
            return quantidadeCache;
        }

        // Se não estiver no cache, busca no banco e atualiza o cache
        Estoque estoque = buscarEstoquePorSku(produtoSku);
        cacheGateway.atualizarEstoque(produtoSku, estoque.getQuantidadeDisponivel());
        return estoque.getQuantidadeDisponivel();
    }

    private void publicarEvento(String tipoEvento, Estoque estoque, Integer quantidade) {
        try {
            EstoqueEventMessage evento = EstoqueEventMessage.builder()
                    .tipoEvento(tipoEvento)
                    .produtoSku(estoque.getProdutoSku())
                    .quantidadeDisponivel(estoque.getQuantidadeDisponivel())
                    .quantidadeReservada(estoque.getQuantidadeReservada())
                    .quantidade(quantidade)
                    .timestamp(System.currentTimeMillis())
                    .build();

            kafkaTemplate.send(ESTOQUE_TOPIC, evento);
            log.debug("Evento Kafka publicado: {}", evento);
        } catch (Exception e) {
            log.error("Erro ao publicar evento Kafka: {}", e.getMessage(), e);
        }
    }

    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class EstoqueEventMessage {
        private String tipoEvento;
        private String produtoSku;
        private Integer quantidadeDisponivel;
        private Integer quantidadeReservada;
        private Integer quantidade;
        private Long timestamp;
    }
}
