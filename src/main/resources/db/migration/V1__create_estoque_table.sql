CREATE TABLE tb_estoque (
    id BIGSERIAL PRIMARY KEY,
    produto_sku VARCHAR(50) NOT NULL UNIQUE,
    quantidade_disponivel INTEGER NOT NULL DEFAULT 0,
    quantidade_reservada INTEGER NOT NULL DEFAULT 0,
    quantidade_minima INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_estoque_produto_sku ON tb_estoque(produto_sku);
CREATE INDEX idx_estoque_quantidade_minima ON tb_estoque(quantidade_minima);

COMMENT ON TABLE tb_estoque IS 'Tabela de controle de estoque dos produtos';
COMMENT ON COLUMN tb_estoque.produto_sku IS 'SKU único do produto';
COMMENT ON COLUMN tb_estoque.quantidade_disponivel IS 'Quantidade disponível para venda';
COMMENT ON COLUMN tb_estoque.quantidade_reservada IS 'Quantidade reservada para pedidos';