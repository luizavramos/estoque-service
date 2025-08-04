CREATE TABLE tb_movimentacao_estoque (
    id BIGSERIAL PRIMARY KEY,
    produto_sku VARCHAR(50) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    quantidade INTEGER NOT NULL,
    observacao VARCHAR(500),
    pedido_id VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_movimentacao_produto_sku ON tb_movimentacao_estoque(produto_sku);
CREATE INDEX idx_movimentacao_pedido_id ON tb_movimentacao_estoque(pedido_id);
CREATE INDEX idx_movimentacao_created_at ON tb_movimentacao_estoque(created_at);

COMMENT ON TABLE tb_movimentacao_estoque IS 'Histórico de movimentações de estoque';
