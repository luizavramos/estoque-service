package com.pedidos.estoque.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Estoque Domain Tests")
class EstoqueTest {

    @Nested
    @DisplayName("Criação de Estoque")
    class CriacaoEstoque {

        @Test
        @DisplayName("Deve criar estoque com dados válidos")
        void deveCriarEstoqueComDadosValidos() {
            String produtoSku = "PROD-001";
            Integer quantidadeDisponivel = 100;
            Integer quantidadeMinima = 10;

            Estoque estoque = new Estoque(produtoSku, quantidadeDisponivel, quantidadeMinima);

            assertEquals("PROD-001", estoque.getProdutoSku());
            assertEquals(100, estoque.getQuantidadeDisponivel());
            assertEquals(0, estoque.getQuantidadeReservada());
            assertEquals(10, estoque.getQuantidadeMinima());
            assertNotNull(estoque.getCreatedAt());
            assertNotNull(estoque.getUpdatedAt());
        }

        @Test
        @DisplayName("Deve normalizar SKU em maiúsculo")
        void deveNormalizarSkuEmMaiusculo() {
            Estoque estoque = new Estoque("prod-001", 100, 10);
            assertEquals("PROD-001", estoque.getProdutoSku());
        }

        @Test
        @DisplayName("Deve remover espaços em branco do SKU")
        void deveRemoverEspacosEmBrancoDoSku() {
            Estoque estoque = new Estoque("  PROD-001  ", 100, 10);
            assertEquals("PROD-001", estoque.getProdutoSku());
        }

        @Test
        @DisplayName("Deve lançar exceção quando SKU for nulo")
        void deveLancarExcecaoQuandoSkuForNulo() {
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Estoque(null, 100, 10)
            );
            assertEquals("SKU do produto é obrigatório", exception.getMessage());
        }

        @Test
        @DisplayName("Deve lançar exceção quando SKU for vazio")
        void deveLancarExcecaoQuandoSkuForVazio() {
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Estoque("", 100, 10)
            );
            assertEquals("SKU do produto é obrigatório", exception.getMessage());
        }

        @Test
        @DisplayName("Deve lançar exceção quando quantidade disponível for negativa")
        void deveLancarExcecaoQuandoQuantidadeDisponivelForNegativa() {
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Estoque("PROD-001", -1, 10)
            );
            assertEquals("Quantidade disponível deve ser maior ou igual a zero", exception.getMessage());
        }

        @Test
        @DisplayName("Deve lançar exceção quando quantidade mínima for negativa")
        void deveLancarExcecaoQuandoQuantidadeMinimaForNegativa() {
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Estoque("PROD-001", 100, -1)
            );
            assertEquals("Quantidade mínima deve ser maior ou igual a zero", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Operações de Reserva")
    class OperacoesReserva {

        @Test
        @DisplayName("Deve verificar se tem estoque disponível")
        void deveVerificarSeTemEstoqueDisponivel() {
            Estoque estoque = new Estoque("PROD-001", 100, 10);

            assertTrue(estoque.temEstoqueDisponivel(50));
            assertTrue(estoque.temEstoqueDisponivel(100));
            assertFalse(estoque.temEstoqueDisponivel(101));
        }

        @Test
        @DisplayName("Deve reservar estoque com sucesso")
        void deveReservarEstoqueComSucesso() {
            Estoque estoque = new Estoque("PROD-001", 100, 10);

            estoque.reservarEstoque(30);

            assertEquals(70, estoque.getQuantidadeDisponivel());
            assertEquals(30, estoque.getQuantidadeReservada());
        }

        @Test
        @DisplayName("Deve lançar exceção ao tentar reservar mais que disponível")
        void deveLancarExcecaoAoTentarReservarMaisQueDisponivel() {
            Estoque estoque = new Estoque("PROD-001", 100, 10);

            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> estoque.reservarEstoque(101)
            );
            assertEquals("Estoque insuficiente para reserva", exception.getMessage());
        }

        @Test
        @DisplayName("Deve liberar reserva com sucesso")
        void deveLiberarReservaComSucesso() {
            Estoque estoque = new Estoque("PROD-001", 100, 10);
            estoque.reservarEstoque(30);

            estoque.liberarReserva(20);

            assertEquals(90, estoque.getQuantidadeDisponivel());
            assertEquals(10, estoque.getQuantidadeReservada());
        }

        @Test
        @DisplayName("Deve lançar exceção ao tentar liberar mais que reservado")
        void deveLancarExcecaoAoTentarLiberarMaisQueReservado() {
            Estoque estoque = new Estoque("PROD-001", 100, 10);
            estoque.reservarEstoque(30);

            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> estoque.liberarReserva(31)
            );
            assertEquals("Quantidade a liberar é maior que a reservada", exception.getMessage());
        }

        @Test
        @DisplayName("Deve confirmar reserva com sucesso")
        void deveConfirmarReservaComSucesso() {
            Estoque estoque = new Estoque("PROD-001", 100, 10);
            estoque.reservarEstoque(30);

            estoque.confirmarReserva(20);

            assertEquals(70, estoque.getQuantidadeDisponivel());
            assertEquals(10, estoque.getQuantidadeReservada());
        }

        @Test
        @DisplayName("Deve lançar exceção ao tentar confirmar mais que reservado")
        void deveLancarExcecaoAoTentarConfirmarMaisQueReservado() {
            Estoque estoque = new Estoque("PROD-001", 100, 10);
            estoque.reservarEstoque(30);

            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> estoque.confirmarReserva(31)
            );
            assertEquals("Quantidade a confirmar é maior que a reservada", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Operações de Estoque")
    class OperacoesEstoque {

        @Test
        @DisplayName("Deve adicionar estoque com sucesso")
        void deveAdicionarEstoqueComSucesso() {
            Estoque estoque = new Estoque("PROD-001", 100, 10);

            estoque.adicionarEstoque(50);

            assertEquals(150, estoque.getQuantidadeDisponivel());
        }

        @Test
        @DisplayName("Deve lançar exceção ao tentar adicionar quantidade inválida")
        void deveLancarExcecaoAoTentarAdicionarQuantidadeInvalida() {
            Estoque estoque = new Estoque("PROD-001", 100, 10);

            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> estoque.adicionarEstoque(0)
            );
            assertEquals("Quantidade deve ser maior que zero", exception.getMessage());
        }

        @Test
        @DisplayName("Deve calcular quantidade total corretamente")
        void deveCalcularQuantidadeTotalCorretamente() {
            Estoque estoque = new Estoque("PROD-001", 100, 10);
            estoque.reservarEstoque(30);

            assertEquals(100, estoque.getQuantidadeTotal());
        }

        @Test
        @DisplayName("Deve verificar se está abaixo do mínimo")
        void deveVerificarSeEstaAbaixoDoMinimo() {
            Estoque estoque = new Estoque("PROD-001", 15, 20);

            assertTrue(estoque.estaAbaixoDoMinimo());

            estoque.adicionarEstoque(10);
            assertFalse(estoque.estaAbaixoDoMinimo());
        }

        @Test
        @DisplayName("Deve atualizar quantidade mínima com sucesso")
        void deveAtualizarQuantidadeMinimaComSucesso() {
            Estoque estoque = new Estoque("PROD-001", 100, 10);

            estoque.atualizarQuantidadeMinima(20);

            assertEquals(20, estoque.getQuantidadeMinima());
        }

        @Test
        @DisplayName("Deve lançar exceção ao tentar atualizar quantidade mínima inválida")
        void deveLancarExcecaoAoTentarAtualizarQuantidadeMinimaInvalida() {
            Estoque estoque = new Estoque("PROD-001", 100, 10);

            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> estoque.atualizarQuantidadeMinima(-1)
            );
            assertEquals("Quantidade mínima deve ser maior ou igual a zero", exception.getMessage());
        }
    }
}