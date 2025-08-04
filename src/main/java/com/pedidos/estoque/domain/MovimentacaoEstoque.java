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
public class MovimentacaoEstoque {

    @EqualsAndHashCode.Include
    private Long id;

    private String produtoSku;
    private TipoMovimentacao tipo;
    private Integer quantidade;
    private String observacao;
    private String pedidoId;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    public MovimentacaoEstoque(String produtoSku, TipoMovimentacao tipo, Integer quantidade, String observacao) {
        this();
        this.produtoSku = produtoSku;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.observacao = observacao;
    }

    public enum TipoMovimentacao {
        ENTRADA("Entrada"),
        SAIDA("Saída"),
        RESERVA("Reserva"),
        LIBERACAO_RESERVA("Liberação de Reserva"),
        CONFIRMACAO_RESERVA("Confirmação de Reserva"),
        AJUSTE("Ajuste");

        private final String descricao;

        TipoMovimentacao(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }
    }
}