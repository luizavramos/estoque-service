package com.pedidos.estoque.gateway;

import com.pedidos.estoque.domain.Estoque;
import com.pedidos.estoque.domain.MovimentacaoEstoque;

import java.util.List;
import java.util.Optional;

public interface EstoqueGateway {
    Estoque salvar(Estoque estoque);
    Optional<Estoque> buscarPorId(Long id);
    Optional<Estoque> buscarPorProdutoSku(String produtoSku);
    List<Estoque> buscarTodos();
    List<Estoque> buscarEstoquesAbaixoDoMinimo();
    boolean existePorProdutoSku(String produtoSku);
    void deletar(Long id);

    // Movimentações
    MovimentacaoEstoque salvarMovimentacao(MovimentacaoEstoque movimentacao);
    List<MovimentacaoEstoque> buscarMovimentacoesPorSku(String produtoSku);
}

