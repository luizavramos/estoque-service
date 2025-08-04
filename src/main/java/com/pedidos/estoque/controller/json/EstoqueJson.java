package com.pedidos.estoque.controller.json;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.pedidos.estoque.domain.Estoque;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Representação JSON do estoque")
public class EstoqueJson {

    @Schema(description = "ID único do estoque", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "SKU do produto é obrigatório")
    @Schema(description = "SKU do produto", example = "PROD001", requiredMode = Schema.RequiredMode.REQUIRED)
    private String produtoSku;

    @NotNull(message = "Quantidade disponível é obrigatória")
    @Min(value = 0, message = "Quantidade disponível deve ser maior ou igual a zero")
    @Schema(description = "Quantidade disponível", example = "100", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer quantidadeDisponivel;

    @Schema(description = "Quantidade reservada", example = "10", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer quantidadeReservada;

    @NotNull(message = "Quantidade mínima é obrigatória")
    @Min(value = 0, message = "Quantidade mínima deve ser maior ou igual a zero")
    @Schema(description = "Quantidade mínima de estoque", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer quantidadeMinima;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Data de criação", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Data de atualização", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;

    @Schema(description = "Quantidade total (disponível + reservada)", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer quantidadeTotal;

    @Schema(description = "Indica se está abaixo do mínimo", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean abaixoDoMinimo;

    public static EstoqueJson fromDomain(Estoque estoque) {
        return EstoqueJson.builder()
                .id(estoque.getId())
                .produtoSku(estoque.getProdutoSku())
                .quantidadeDisponivel(estoque.getQuantidadeDisponivel())
                .quantidadeReservada(estoque.getQuantidadeReservada())
                .quantidadeMinima(estoque.getQuantidadeMinima())
                .createdAt(estoque.getCreatedAt())
                .updatedAt(estoque.getUpdatedAt())
                .quantidadeTotal(estoque.getQuantidadeTotal())
                .abaixoDoMinimo(estoque.estaAbaixoDoMinimo())
                .build();
    }

    public Estoque toDomain() {
        return new Estoque(this.produtoSku, this.quantidadeDisponivel, this.quantidadeMinima);
    }
}