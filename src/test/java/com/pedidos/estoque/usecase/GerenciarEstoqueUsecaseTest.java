package com.pedidos.estoque.usecase;

import com.pedidos.estoque.domain.Estoque;
import com.pedidos.estoque.domain.MovimentacaoEstoque;
import com.pedidos.estoque.exception.EstoqueInsuficienteException;
import com.pedidos.estoque.exception.EstoqueNaoEncontradoException;
import com.pedidos.estoque.gateway.EstoqueCacheGateway;
import com.pedidos.estoque.gateway.EstoqueGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GerenciarEstoqueUsecase Tests")
class GerenciarEstoqueUsecaseTest {

    @Mock
    private EstoqueGateway estoqueGateway;

    @Mock
    private EstoqueCacheGateway cacheGateway;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private GerenciarEstoqueUsecase gerenciarEstoqueUsecase;

    private Estoque estoqueExistente;
    private final String PRODUTO_SKU = "PROD-001";
    private final String PEDIDO_ID = "PED-123";

    @BeforeEach
    void setUp() {
        estoqueExistente = new Estoque(PRODUTO_SKU, 100, 10);
        estoqueExistente.setId(1L);
    }

    @Nested
    @DisplayName("Criação de Estoque")
    class CriacaoEstoque {

        @Test
        @DisplayName("Deve criar estoque com sucesso")
        void deveCriarEstoqueComSucesso() {
            when(estoqueGateway.existePorProdutoSku(PRODUTO_SKU)).thenReturn(false);
            when(estoqueGateway.salvar(any(Estoque.class))).thenReturn(estoqueExistente);

            Estoque resultado = gerenciarEstoqueUsecase.criarEstoque(PRODUTO_SKU, 100, 10);

            assertNotNull(resultado);
            assertEquals(PRODUTO_SKU, resultado.getProdutoSku());
            assertEquals(100, resultado.getQuantidadeDisponivel());
            assertEquals(10, resultado.getQuantidadeMinima());

            verify(estoqueGateway).existePorProdutoSku(PRODUTO_SKU);
            verify(estoqueGateway).salvar(any(Estoque.class));
            verify(cacheGateway).atualizarEstoque(PRODUTO_SKU, 100);
            verify(estoqueGateway).salvarMovimentacao(any(MovimentacaoEstoque.class));
            verify(kafkaTemplate).send(eq("estoque-events"), any());
        }

        @Test
        @DisplayName("Deve lançar exceção quando estoque já existe")
        void deveLancarExcecaoQuandoEstoqueJaExiste() {
            when(estoqueGateway.existePorProdutoSku(PRODUTO_SKU)).thenReturn(true);

            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> gerenciarEstoqueUsecase.criarEstoque(PRODUTO_SKU, 100, 10)
            );

            assertEquals("Já existe estoque para o produto: " + PRODUTO_SKU, exception.getMessage());
            verify(estoqueGateway).existePorProdutoSku(PRODUTO_SKU);
            verify(estoqueGateway, never()).salvar(any());
        }
    }

    @Nested
    @DisplayName("Reserva de Estoque")
    class ReservaEstoque {

        @Test
        @DisplayName("Deve reservar estoque com sucesso")
        void deveReservarEstoqueComSucesso() {
            when(estoqueGateway.buscarPorProdutoSku(PRODUTO_SKU)).thenReturn(Optional.of(estoqueExistente));
            when(estoqueGateway.salvar(any(Estoque.class))).thenReturn(estoqueExistente);

            assertDoesNotThrow(() -> gerenciarEstoqueUsecase.reservarEstoque(PRODUTO_SKU, 50, PEDIDO_ID));

            verify(estoqueGateway).buscarPorProdutoSku(PRODUTO_SKU);
            verify(estoqueGateway).salvar(estoqueExistente);
            verify(cacheGateway).atualizarEstoque(eq(PRODUTO_SKU), anyInt());
            verify(estoqueGateway).salvarMovimentacao(any(MovimentacaoEstoque.class));
            verify(kafkaTemplate).send(eq("estoque-events"), any());
        }

        @Test
        @DisplayName("Deve lançar exceção quando estoque insuficiente")
        void deveLancarExcecaoQuandoEstoqueInsuficiente() {
            when(estoqueGateway.buscarPorProdutoSku(PRODUTO_SKU)).thenReturn(Optional.of(estoqueExistente));

            EstoqueInsuficienteException exception = assertThrows(
                EstoqueInsuficienteException.class,
                () -> gerenciarEstoqueUsecase.reservarEstoque(PRODUTO_SKU, 150, PEDIDO_ID)
            );

            assertTrue(exception.getMessage().contains("Estoque insuficiente"));
            verify(estoqueGateway).buscarPorProdutoSku(PRODUTO_SKU);
            verify(estoqueGateway, never()).salvar(any());
        }

        @Test
        @DisplayName("Deve lançar exceção quando produto não encontrado")
        void deveLancarExcecaoQuandoProdutoNaoEncontrado() {
            when(estoqueGateway.buscarPorProdutoSku(PRODUTO_SKU)).thenReturn(Optional.empty());

            EstoqueNaoEncontradoException exception = assertThrows(
                EstoqueNaoEncontradoException.class,
                () -> gerenciarEstoqueUsecase.reservarEstoque(PRODUTO_SKU, 50, PEDIDO_ID)
            );

            assertEquals("Estoque não encontrado para o produto: " + PRODUTO_SKU, exception.getMessage());
            verify(estoqueGateway).buscarPorProdutoSku(PRODUTO_SKU);
        }
    }

    @Nested
    @DisplayName("Liberação de Reserva")
    class LiberacaoReserva {

        @BeforeEach
        void setUp() {
            estoqueExistente.reservarEstoque(30);
        }

        @Test
        @DisplayName("Deve liberar reserva com sucesso")
        void deveLiberarReservaComSucesso() {
            when(estoqueGateway.buscarPorProdutoSku(PRODUTO_SKU)).thenReturn(Optional.of(estoqueExistente));
            when(estoqueGateway.salvar(any(Estoque.class))).thenReturn(estoqueExistente);

            assertDoesNotThrow(() -> gerenciarEstoqueUsecase.liberarReserva(PRODUTO_SKU, 20, PEDIDO_ID));

            verify(estoqueGateway).buscarPorProdutoSku(PRODUTO_SKU);
            verify(estoqueGateway).salvar(estoqueExistente);
            verify(cacheGateway).atualizarEstoque(eq(PRODUTO_SKU), anyInt());
            verify(estoqueGateway).salvarMovimentacao(any(MovimentacaoEstoque.class));
            verify(kafkaTemplate).send(eq("estoque-events"), any());
        }

        @Test
        @DisplayName("Deve lançar exceção quando produto não encontrado")
        void deveLancarExcecaoQuandoProdutoNaoEncontrado() {
            when(estoqueGateway.buscarPorProdutoSku(PRODUTO_SKU)).thenReturn(Optional.empty());

            EstoqueNaoEncontradoException exception = assertThrows(
                EstoqueNaoEncontradoException.class,
                () -> gerenciarEstoqueUsecase.liberarReserva(PRODUTO_SKU, 20, PEDIDO_ID)
            );

            assertEquals("Estoque não encontrado para o produto: " + PRODUTO_SKU, exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Confirmação de Reserva")
    class ConfirmacaoReserva {

        @BeforeEach
        void setUp() {
            estoqueExistente.reservarEstoque(30);
        }

        @Test
        @DisplayName("Deve confirmar reserva com sucesso")
        void deveConfirmarReservaComSucesso() {
            when(estoqueGateway.buscarPorProdutoSku(PRODUTO_SKU)).thenReturn(Optional.of(estoqueExistente));
            when(estoqueGateway.salvar(any(Estoque.class))).thenReturn(estoqueExistente);

            assertDoesNotThrow(() -> gerenciarEstoqueUsecase.confirmarReserva(PRODUTO_SKU, 20, PEDIDO_ID));

            verify(estoqueGateway).buscarPorProdutoSku(PRODUTO_SKU);
            verify(estoqueGateway).salvar(estoqueExistente);
            verify(estoqueGateway).salvarMovimentacao(any(MovimentacaoEstoque.class));
            verify(kafkaTemplate).send(eq("estoque-events"), any());
        }

        @Test
        @DisplayName("Deve lançar exceção quando produto não encontrado")
        void deveLancarExcecaoQuandoProdutoNaoEncontrado() {
            when(estoqueGateway.buscarPorProdutoSku(PRODUTO_SKU)).thenReturn(Optional.empty());

            EstoqueNaoEncontradoException exception = assertThrows(
                EstoqueNaoEncontradoException.class,
                () -> gerenciarEstoqueUsecase.confirmarReserva(PRODUTO_SKU, 20, PEDIDO_ID)
            );

            assertEquals("Estoque não encontrado para o produto: " + PRODUTO_SKU, exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Consulta de Estoque")
    class ConsultaEstoque {

        @Test
        @DisplayName("Deve buscar estoque por SKU com sucesso")
        void deveBuscarEstoquePorSkuComSucesso() {
            when(estoqueGateway.buscarPorProdutoSku(PRODUTO_SKU)).thenReturn(Optional.of(estoqueExistente));

            Estoque resultado = gerenciarEstoqueUsecase.buscarEstoquePorSku(PRODUTO_SKU);

            assertNotNull(resultado);
            assertEquals(PRODUTO_SKU, resultado.getProdutoSku());
            verify(estoqueGateway).buscarPorProdutoSku(PRODUTO_SKU);
        }

        @Test
        @DisplayName("Deve lançar exceção quando estoque não encontrado")
        void deveLancarExcecaoQuandoEstoqueNaoEncontrado() {
            when(estoqueGateway.buscarPorProdutoSku(PRODUTO_SKU)).thenReturn(Optional.empty());

            EstoqueNaoEncontradoException exception = assertThrows(
                EstoqueNaoEncontradoException.class,
                () -> gerenciarEstoqueUsecase.buscarEstoquePorSku(PRODUTO_SKU)
            );

            assertEquals("Estoque não encontrado para o produto: " + PRODUTO_SKU, exception.getMessage());
        }

        @Test
        @DisplayName("Deve consultar quantidade disponível do cache")
        void deveConsultarQuantidadeDisponivelDoCache() {
            when(cacheGateway.buscarQuantidade(PRODUTO_SKU)).thenReturn(80);

            Integer quantidade = gerenciarEstoqueUsecase.consultarQuantidadeDisponivel(PRODUTO_SKU);

            assertEquals(80, quantidade);
            verify(cacheGateway).buscarQuantidade(PRODUTO_SKU);
            verify(estoqueGateway, never()).buscarPorProdutoSku(any());
        }

        @Test
        @DisplayName("Deve consultar quantidade disponível do banco quando não está no cache")
        void deveConsultarQuantidadeDisponivelDoBancoQuandoNaoEstaNoCache() {
            when(cacheGateway.buscarQuantidade(PRODUTO_SKU)).thenReturn(null);
            when(estoqueGateway.buscarPorProdutoSku(PRODUTO_SKU)).thenReturn(Optional.of(estoqueExistente));

            Integer quantidade = gerenciarEstoqueUsecase.consultarQuantidadeDisponivel(PRODUTO_SKU);

            assertEquals(100, quantidade);
            verify(cacheGateway).buscarQuantidade(PRODUTO_SKU);
            verify(estoqueGateway).buscarPorProdutoSku(PRODUTO_SKU);
            verify(cacheGateway).atualizarEstoque(PRODUTO_SKU, 100);
        }
    }
}