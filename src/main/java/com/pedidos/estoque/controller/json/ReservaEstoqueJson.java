package com.pedidos.estoque.controller.json;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados para reserva/liberação de estoque")
public class ReservaEstoqueJson {

    @NotBlank(message = "SKU do produto é obrigatório")
    @Schema(description = "SKU do produto", example = "PROD001", requiredMode = Schema.RequiredMode.REQUIRED)
    private String produtoSku;

    @NotNull(message = "Quantidade é obrigatória")
    @Min(value = 1, message = "Quantidade deve ser maior que zero")
    @Schema(description = "Quantidade a ser reservada/liberada", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer quantidade;

    @NotBlank(message = "ID do pedido é obrigatório")
    @Schema(description = "ID do pedido", example = "PED12345", requiredMode = Schema.RequiredMode.REQUIRED)
    private String pedidoId;
}