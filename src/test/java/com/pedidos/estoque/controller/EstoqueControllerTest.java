package com.pedidos.estoque.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pedidos.estoque.controller.json.EstoqueJson;
import com.pedidos.estoque.controller.json.ReservaEstoqueJson;
import com.pedidos.estoque.domain.Estoque;
import com.pedidos.estoque.exception.EstoqueInsuficienteException;
import com.pedidos.estoque.exception.EstoqueNaoEncontradoException;
import com.pedidos.estoque.usecase.GerenciarEstoqueUsecase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EstoqueController.class)
@DisplayName("EstoqueController Tests")
class EstoqueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GerenciarEstoqueUsecase gerenciarEstoqueUsecase;

    @Autowired
    private ObjectMapper objectMapper;

    private Estoque estoqueExistente;
    private EstoqueJson estoqueJson;
    private ReservaEstoqueJson reservaJson;

    private final String PRODUTO_SKU = "PROD-001";
    private final String PEDIDO_ID = "PED-123";

    @BeforeEach
    void setUp() {
        estoqueExistente = new Estoque(PRODUTO_SKU, 100, 10);
        estoqueExistente.setId(1L);
        
        estoqueJson = EstoqueJson.builder()
                .produtoSku(PRODUTO_SKU)
                .quantidadeDisponivel(100)
                .quantidadeMinima(10)
                .build();

        reservaJson = ReservaEstoqueJson.builder()
                .produtoSku(PRODUTO_SKU)
                .quantidade(50)
                .pedidoId(PEDIDO_ID)
                .build();
    }

    @Nested
    @DisplayName("Criação de Estoque")
    class CriacaoEstoque {

        @Test
        @DisplayName("Deve criar estoque com sucesso")
        void deveCriarEstoqueComSucesso() throws Exception {
            when(gerenciarEstoqueUsecase.criarEstoque(anyString(), anyInt(), anyInt()))
                    .thenReturn(estoqueExistente);

            mockMvc.perform(post("/api/estoque")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(estoqueJson)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.produtoSku").value(PRODUTO_SKU))
                    .andExpect(jsonPath("$.quantidadeDisponivel").value(100))
                    .andExpect(jsonPath("$.quantidadeMinima").value(10));

            verify(gerenciarEstoqueUsecase).criarEstoque(PRODUTO_SKU, 100, 10);
        }

        @Test
        @DisplayName("Deve retornar bad request quando dados inválidos")
        void deveRetornarBadRequestQuandoDadosInvalidos() throws Exception {
            when(gerenciarEstoqueUsecase.criarEstoque(anyString(), anyInt(), anyInt()))
                    .thenThrow(new IllegalArgumentException("Dados inválidos"));

            mockMvc.perform(post("/api/estoque")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(estoqueJson)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Dados inválidos"));
        }

        @Test
        @DisplayName("Deve retornar internal server error quando erro inesperado")
        void deveRetornarInternalServerErrorQuandoErroInesperado() throws Exception {
            when(gerenciarEstoqueUsecase.criarEstoque(anyString(), anyInt(), anyInt()))
                    .thenThrow(new RuntimeException("Erro inesperado"));

            mockMvc.perform(post("/api/estoque")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(estoqueJson)))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.message").value("Erro interno do servidor"));
        }
    }

    @Nested
    @DisplayName("Consulta de Estoque")
    class ConsultaEstoque {

        @Test
        @DisplayName("Deve consultar estoque por SKU com sucesso")
        void deveConsultarEstoquePorSkuComSucesso() throws Exception {
            when(gerenciarEstoqueUsecase.buscarEstoquePorSku(PRODUTO_SKU))
                    .thenReturn(estoqueExistente);

            mockMvc.perform(get("/api/estoque/produto/{sku}", PRODUTO_SKU))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.produtoSku").value(PRODUTO_SKU))
                    .andExpect(jsonPath("$.quantidadeDisponivel").value(100));

            verify(gerenciarEstoqueUsecase).buscarEstoquePorSku(PRODUTO_SKU);
        }

        @Test
        @DisplayName("Deve retornar not found quando estoque não existe")
        void deveRetornarNotFoundQuandoEstoqueNaoExiste() throws Exception {
            when(gerenciarEstoqueUsecase.buscarEstoquePorSku(PRODUTO_SKU))
                    .thenThrow(new EstoqueNaoEncontradoException("Estoque não encontrado"));

            mockMvc.perform(get("/api/estoque/produto/{sku}", PRODUTO_SKU))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Estoque não encontrado"));
        }

        @Test
        @DisplayName("Deve consultar quantidade disponível com sucesso")
        void deveConsultarQuantidadeDisponivelComSucesso() throws Exception {
            when(gerenciarEstoqueUsecase.consultarQuantidadeDisponivel(PRODUTO_SKU))
                    .thenReturn(80);

            mockMvc.perform(get("/api/estoque/produto/{sku}/quantidade", PRODUTO_SKU))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.produtoSku").value(PRODUTO_SKU))
                    .andExpect(jsonPath("$.quantidade").value(80));

            verify(gerenciarEstoqueUsecase).consultarQuantidadeDisponivel(PRODUTO_SKU);
        }
    }

    @Nested
    @DisplayName("Reserva de Estoque")
    class ReservaEstoque {

        @Test
        @DisplayName("Deve reservar estoque com sucesso")
        void deveReservarEstoqueComSucesso() throws Exception {
            doNothing().when(gerenciarEstoqueUsecase)
                    .reservarEstoque(anyString(), anyInt(), anyString());

            mockMvc.perform(post("/api/estoque/reservar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(reservaJson)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("Estoque reservado com sucesso"));

            verify(gerenciarEstoqueUsecase).reservarEstoque(PRODUTO_SKU, 50, PEDIDO_ID);
        }

        @Test
        @DisplayName("Deve retornar bad request quando estoque insuficiente")
        void deveRetornarBadRequestQuandoEstoqueInsuficiente() throws Exception {
            doThrow(new EstoqueInsuficienteException("Estoque insuficiente"))
                    .when(gerenciarEstoqueUsecase)
                    .reservarEstoque(anyString(), anyInt(), anyString());

            mockMvc.perform(post("/api/estoque/reservar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(reservaJson)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Estoque insuficiente"));
        }

        @Test
        @DisplayName("Deve liberar reserva com sucesso")
        void deveLiberarReservaComSucesso() throws Exception {
            doNothing().when(gerenciarEstoqueUsecase)
                    .liberarReserva(anyString(), anyInt(), anyString());

            mockMvc.perform(post("/api/estoque/liberar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(reservaJson)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("Reserva liberada com sucesso"));

            verify(gerenciarEstoqueUsecase).liberarReserva(PRODUTO_SKU, 50, PEDIDO_ID);
        }

        @Test
        @DisplayName("Deve confirmar reserva com sucesso")
        void deveConfirmarReservaComSucesso() throws Exception {
            doNothing().when(gerenciarEstoqueUsecase)
                    .confirmarReserva(anyString(), anyInt(), anyString());

            mockMvc.perform(post("/api/estoque/confirmar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(reservaJson)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("Reserva confirmada com sucesso"));

            verify(gerenciarEstoqueUsecase).confirmarReserva(PRODUTO_SKU, 50, PEDIDO_ID);
        }
    }
}