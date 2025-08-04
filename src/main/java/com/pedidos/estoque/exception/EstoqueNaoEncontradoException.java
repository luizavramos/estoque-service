package com.pedidos.estoque.exception;

public class EstoqueNaoEncontradoException extends SystemBaseException {
    private static final long serialVersionUID = 1L;

    public EstoqueNaoEncontradoException(String message) {
        super(message);
    }
}