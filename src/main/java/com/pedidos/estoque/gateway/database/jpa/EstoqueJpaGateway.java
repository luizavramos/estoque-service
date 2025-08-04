package com.pedidos.estoque.gateway.database.jpa;

import com.pedidos.estoque.domain.Estoque;
import com.pedidos.estoque.domain.MovimentacaoEstoque;
import com.pedidos.estoque.exception.ErroAoAcessarRepositorioException;
import com.pedidos.estoque.gateway.EstoqueGateway;
import com.pedidos.estoque.gateway.database.jpa.entity.EstoqueEntity;
import com.pedidos.estoque.gateway.database.jpa.entity.MovimentacaoEstoqueEntity;
import com.pedidos.estoque.gateway.database.jpa.repository.EstoqueRepository;
import com.pedidos.estoque.gateway.database.jpa.repository.MovimentacaoEstoqueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class EstoqueJpaGateway implements EstoqueGateway {

    private final EstoqueRepository estoqueRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;

    @Override
    public Estoque salvar(Estoque estoque) {
        try {
            EstoqueEntity entity = toEntity(estoque);
            EstoqueEntity entitySalva = estoqueRepository.save(entity);
            return toDomain(entitySalva);
        } catch (Exception e) {
            throw new ErroAoAcessarRepositorioException("Erro ao salvar estoque", e);
        }
    }

    @Override
    public Optional<Estoque> buscarPorId(Long id) {
        try {
            return estoqueRepository.findById(id).map(this::toDomain);
        } catch (Exception e) {
            throw new ErroAoAcessarRepositorioException("Erro ao buscar estoque por ID", e);
        }
    }

    @Override
    public Optional<Estoque> buscarPorProdutoSku(String produtoSku) {
        try {
            return estoqueRepository.findByProdutoSku(produtoSku).map(this::toDomain);
        } catch (Exception e) {
            throw new ErroAoAcessarRepositorioException("Erro ao buscar estoque por SKU", e);
        }
    }

    @Override
    public List<Estoque> buscarTodos() {
        try {
            return estoqueRepository.findAll()
                    .stream()
                    .map(this::toDomain)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new ErroAoAcessarRepositorioException("Erro ao buscar todos os estoques", e);
        }
    }

    @Override
    public List<Estoque> buscarEstoquesAbaixoDoMinimo() {
        try {
            return estoqueRepository.findEstoquesAbaixoDoMinimo()
                    .stream()
                    .map(this::toDomain)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new ErroAoAcessarRepositorioException("Erro ao buscar estoques abaixo do mínimo", e);
        }
    }

    @Override
    public boolean existePorProdutoSku(String produtoSku) {
        try {
            return estoqueRepository.existsByProdutoSku(produtoSku);
        } catch (Exception e) {
            throw new ErroAoAcessarRepositorioException("Erro ao verificar existência de estoque", e);
        }
    }

    @Override
    public void deletar(Long id) {
        try {
            estoqueRepository.deleteById(id);
        } catch (Exception e) {
            throw new ErroAoAcessarRepositorioException("Erro ao deletar estoque", e);
        }
    }

    @Override
    public MovimentacaoEstoque salvarMovimentacao(MovimentacaoEstoque movimentacao) {
        try {
            MovimentacaoEstoqueEntity entity = toMovimentacaoEntity(movimentacao);
            MovimentacaoEstoqueEntity entitySalva = movimentacaoRepository.save(entity);
            return toMovimentacaoDomain(entitySalva);
        } catch (Exception e) {
            throw new ErroAoAcessarRepositorioException("Erro ao salvar movimentação", e);
        }
    }

    @Override
    public List<MovimentacaoEstoque> buscarMovimentacoesPorSku(String produtoSku) {
        try {
            return movimentacaoRepository.findByProdutoSkuOrderByCreatedAtDesc(produtoSku)
                    .stream()
                    .map(this::toMovimentacaoDomain)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new ErroAoAcessarRepositorioException("Erro ao buscar movimentações", e);
        }
    }

    private EstoqueEntity toEntity(Estoque estoque) {
        EstoqueEntity entity = new EstoqueEntity();
        entity.setId(estoque.getId());
        entity.setProdutoSku(estoque.getProdutoSku());
        entity.setQuantidadeDisponivel(estoque.getQuantidadeDisponivel());
        entity.setQuantidadeReservada(estoque.getQuantidadeReservada());
        entity.setQuantidadeMinima(estoque.getQuantidadeMinima());
        entity.setCreatedAt(estoque.getCreatedAt());
        entity.setUpdatedAt(estoque.getUpdatedAt());
        return entity;
    }

    private Estoque toDomain(EstoqueEntity entity) {
        Estoque estoque = new Estoque();
        estoque.setId(entity.getId());
        estoque.setProdutoSku(entity.getProdutoSku());
        estoque.setQuantidadeDisponivel(entity.getQuantidadeDisponivel());
        estoque.setQuantidadeReservada(entity.getQuantidadeReservada());
        estoque.setQuantidadeMinima(entity.getQuantidadeMinima());
        estoque.setCreatedAt(entity.getCreatedAt());
        estoque.setUpdatedAt(entity.getUpdatedAt());
        return estoque;
    }

    private MovimentacaoEstoqueEntity toMovimentacaoEntity(MovimentacaoEstoque movimentacao) {
        MovimentacaoEstoqueEntity entity = new MovimentacaoEstoqueEntity();
        entity.setId(movimentacao.getId());
        entity.setProdutoSku(movimentacao.getProdutoSku());
        entity.setTipo(movimentacao.getTipo());
        entity.setQuantidade(movimentacao.getQuantidade());
        entity.setObservacao(movimentacao.getObservacao());
        entity.setPedidoId(movimentacao.getPedidoId());
        entity.setCreatedAt(movimentacao.getCreatedAt());
        return entity;
    }

    private MovimentacaoEstoque toMovimentacaoDomain(MovimentacaoEstoqueEntity entity) {
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setId(entity.getId());
        movimentacao.setProdutoSku(entity.getProdutoSku());
        movimentacao.setTipo(entity.getTipo());
        movimentacao.setQuantidade(entity.getQuantidade());
        movimentacao.setObservacao(entity.getObservacao());
        movimentacao.setPedidoId(entity.getPedidoId());
        movimentacao.setCreatedAt(entity.getCreatedAt());
        return movimentacao;
    }
}
