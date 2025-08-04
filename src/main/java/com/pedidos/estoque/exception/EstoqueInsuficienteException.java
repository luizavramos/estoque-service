package com.pedidos.estoque.exception;

public class EstoqueInsuficienteException extends SystemBaseException {
    private static final long serialVersionUID = 1L;

    public EstoqueInsuficienteException(String message) {
        super(message);
    }
}
