package com.pedidos.estoque.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Estoque {

    @EqualsAndHashCode.Include
    private Long id;

    @EqualsAndHashCode.Include
    private String produtoSku;

    private Integer quantidadeDisponivel;
    private Integer quantidadeReservada;
    private Integer quantidadeMinima;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Estoque(String produtoSku, Integer quantidadeDisponivel, Integer quantidadeMinima) {
        this();
        validarProdutoSku(produtoSku);
        validarQuantidades(quantidadeDisponivel, quantidadeMinima);

        this.produtoSku = produtoSku.trim().toUpperCase();
        this.quantidadeDisponivel = quantidadeDisponivel;
        this.quantidadeReservada = 0;
        this.quantidadeMinima = quantidadeMinima;
    }

    private void validarProdutoSku(String produtoSku) {
        if (produtoSku == null || produtoSku.trim().isEmpty()) {
            throw new IllegalArgumentException("SKU do produto é obrigatório");
        }
    }

    private void validarQuantidades(Integer quantidadeDisponivel, Integer quantidadeMinima) {
        if (quantidadeDisponivel == null || quantidadeDisponivel < 0) {
            throw new IllegalArgumentException("Quantidade disponível deve ser maior ou igual a zero");
        }
        if (quantidadeMinima == null || quantidadeMinima < 0) {
            throw new IllegalArgumentException("Quantidade mínima deve ser maior ou igual a zero");
        }
    }

    public boolean temEstoqueDisponivel(Integer quantidade) {
        return this.quantidadeDisponivel >= quantidade;
    }

    public void reservarEstoque(Integer quantidade) {
        if (!temEstoqueDisponivel(quantidade)) {
            throw new IllegalArgumentException("Estoque insuficiente para reserva");
        }
        this.quantidadeDisponivel -= quantidade;
        this.quantidadeReservada += quantidade;
        this.updatedAt = LocalDateTime.now();
    }

    public void liberarReserva(Integer quantidade) {
        if (this.quantidadeReservada < quantidade) {
            throw new IllegalArgumentException("Quantidade a liberar é maior que a reservada");
        }
        this.quantidadeReservada -= quantidade;
        this.quantidadeDisponivel += quantidade;
        this.updatedAt = LocalDateTime.now();
    }

    public void confirmarReserva(Integer quantidade) {
        if (this.quantidadeReservada < quantidade) {
            throw new IllegalArgumentException("Quantidade a confirmar é maior que a reservada");
        }
        this.quantidadeReservada -= quantidade;
        this.updatedAt = LocalDateTime.now();
    }

    public void adicionarEstoque(Integer quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }
        this.quantidadeDisponivel += quantidade;
        this.updatedAt = LocalDateTime.now();
    }

    public Integer getQuantidadeTotal() {
        return this.quantidadeDisponivel + this.quantidadeReservada;
    }

    public boolean estaAbaixoDoMinimo() {
        return getQuantidadeTotal() < this.quantidadeMinima;
    }

    public void atualizarQuantidadeMinima(Integer novaQuantidadeMinima) {
        validarQuantidades(this.quantidadeDisponivel, novaQuantidadeMinima);
        this.quantidadeMinima = novaQuantidadeMinima;
        this.updatedAt = LocalDateTime.now();
    }
}