package com.pedidos.estoque.controller;

import com.pedidos.estoque.controller.json.EstoqueJson;
import com.pedidos.estoque.controller.json.ReservaEstoqueJson;
import com.pedidos.estoque.domain.Estoque;
import com.pedidos.estoque.exception.SystemBaseException;
import com.pedidos.estoque.usecase.GerenciarEstoqueUsecase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/estoque")
@CrossOrigin(origins = "*")
@Tag(name = "Estoque", description = "API para controle de estoque")
@RequiredArgsConstructor
public class EstoqueController {

    private final GerenciarEstoqueUsecase gerenciarEstoqueUsecase;

    @Operation(
            summary = "Criar estoque para produto",
            description = "Cria um novo registro de estoque para um produto específico"
    )
    @ApiResponse(responseCode = "201", description = "Estoque criado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/ErrorResponse")))
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/ErrorResponse")))
    @PostMapping
    public ResponseEntity<?> criarEstoque(@Valid @RequestBody EstoqueJson estoqueJson) {
        try {
            Estoque estoque = gerenciarEstoqueUsecase.criarEstoque(
                    estoqueJson.getProdutoSku(),
                    estoqueJson.getQuantidadeDisponivel(),
                    estoqueJson.getQuantidadeMinima()
            );

            EstoqueJson response = EstoqueJson.fromDomain(estoque);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (SystemBaseException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Erro interno do servidor"));
        }
    }

    @Operation(
            summary = "Consultar estoque por SKU",
            description = "Busca informações completas do estoque de um produto pelo seu SKU"
    )
    @ApiResponse(responseCode = "200", description = "Estoque encontrado com sucesso")
    @ApiResponse(responseCode = "404", description = "Estoque não encontrado", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/ErrorResponse")))
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/ErrorResponse")))
    @GetMapping("/produto/{sku}")
    public ResponseEntity<?> consultarEstoque(
            @Parameter(description = "SKU do produto")
            @PathVariable String sku) {
        try {
            Estoque estoque = gerenciarEstoqueUsecase.buscarEstoquePorSku(sku);
            EstoqueJson response = EstoqueJson.fromDomain(estoque);
            return ResponseEntity.ok(response);

        } catch (SystemBaseException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Erro interno do servidor"));
        }
    }

    @Operation(
            summary = "Consultar quantidade disponível",
            description = "Consulta apenas a quantidade disponível de um produto (otimizada com cache)"
    )
    @ApiResponse(responseCode = "200", description = "Quantidade consultada com sucesso", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/QuantidadeResponse")))
    @ApiResponse(responseCode = "404", description = "Produto não encontrado", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/ErrorResponse")))
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/ErrorResponse")))
    @GetMapping("/produto/{sku}/quantidade")
    public ResponseEntity<?> consultarQuantidade(@PathVariable String sku) {
        try {
            Integer quantidade = gerenciarEstoqueUsecase.consultarQuantidadeDisponivel(sku);
            return ResponseEntity.ok(new QuantidadeResponse(sku, quantidade));

        } catch (SystemBaseException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Erro interno do servidor"));
        }
    }

    @Operation(
            summary = "Reservar estoque",
            description = "Reserva uma quantidade específica de estoque para um pedido"
    )
    @ApiResponse(responseCode = "200", description = "Estoque reservado com sucesso", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/SuccessResponse")))
    @ApiResponse(responseCode = "400", description = "Estoque insuficiente ou dados inválidos", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/ErrorResponse")))
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/ErrorResponse")))
    @PostMapping("/reservar")
    public ResponseEntity<?> reservarEstoque(@Valid @RequestBody ReservaEstoqueJson reservaJson) {
        try {
            gerenciarEstoqueUsecase.reservarEstoque(
                    reservaJson.getProdutoSku(),
                    reservaJson.getQuantidade(),
                    reservaJson.getPedidoId()
            );

            return ResponseEntity.ok(new SuccessResponse("Estoque reservado com sucesso"));

        } catch (SystemBaseException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Erro interno do servidor"));
        }
    }

    @Operation(
            summary = "Liberar reserva de estoque",
            description = "Libera uma reserva de estoque, tornando a quantidade disponível novamente"
    )
    @ApiResponse(responseCode = "200", description = "Reserva liberada com sucesso", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/SuccessResponse")))
    @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/ErrorResponse")))
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/ErrorResponse")))
    @PostMapping("/liberar")
    public ResponseEntity<?> liberarReserva(@Valid @RequestBody ReservaEstoqueJson reservaJson) {
        try {
            gerenciarEstoqueUsecase.liberarReserva(
                    reservaJson.getProdutoSku(),
                    reservaJson.getQuantidade(),
                    reservaJson.getPedidoId()
            );

            return ResponseEntity.ok(new SuccessResponse("Reserva liberada com sucesso"));

        } catch (SystemBaseException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Erro interno do servidor"));
        }
    }

    @Operation(
            summary = "Confirmar reserva de estoque",
            description = "Confirma uma reserva de estoque, removendo definitivamente a quantidade do estoque"
    )
    @ApiResponse(responseCode = "200", description = "Reserva confirmada com sucesso", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/SuccessResponse")))
    @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/ErrorResponse")))
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(ref = "#/components/schemas/ErrorResponse")))
    @PostMapping("/confirmar")
    public ResponseEntity<?> confirmarReserva(@Valid @RequestBody ReservaEstoqueJson reservaJson) {
        try {
            gerenciarEstoqueUsecase.confirmarReserva(
                    reservaJson.getProdutoSku(),
                    reservaJson.getQuantidade(),
                    reservaJson.getPedidoId()
            );

            return ResponseEntity.ok(new SuccessResponse("Reserva confirmada com sucesso"));

        } catch (SystemBaseException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Erro interno do servidor"));
        }
    }

    // Response classes
    public record ErrorResponse(String message, long timestamp) {
        public ErrorResponse(String message) {
            this(message, System.currentTimeMillis());
        }
    }

    public record SuccessResponse(String message, long timestamp) {
        public SuccessResponse(String message) {
            this(message, System.currentTimeMillis());
        }
    }

    public record QuantidadeResponse(String produtoSku, Integer quantidade, long timestamp) {
        public QuantidadeResponse(String produtoSku, Integer quantidade) {
            this(produtoSku, quantidade, System.currentTimeMillis());
        }
    }
}
