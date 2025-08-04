package com.pedidos.estoque.gateway;

public interface EstoqueCacheGateway {
    void atualizarEstoque(String produtoSku, Integer quantidade);
    Integer buscarQuantidade(String produtoSku);
    void removerEstoque(String produtoSku);
    boolean existeNoCache(String produtoSku);
}