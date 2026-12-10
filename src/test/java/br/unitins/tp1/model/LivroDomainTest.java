package br.unitins.tp1.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class LivroDomainTest {

    @Test
    void appliesOnlyValidDiscountPercentagesAndRoundsToCents() {
        LivroFisico livro = new LivroFisico();
        definirPrecoInicial(livro, "99.99");

        BigDecimal precoComDesconto = livro.aplicarDesconto(new BigDecimal("12.5"));

        assertEquals(new BigDecimal("87.49"), precoComDesconto);
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> livro.aplicarDesconto(new BigDecimal("101.0")));
        assertEquals("O percentual de desconto deve estar entre 0 e 100.", exception.getMessage());
    }

    @Test
    void roundsDiscountHalfUpAndRejectsNegativePricesAndPercentages() {
        LivroFisico livro = new LivroFisico();
        definirPrecoInicial(livro, "1.00");

        assertEquals(new BigDecimal("0.88"), livro.aplicarDesconto(new BigDecimal("12.5")));
        assertThrows(IllegalArgumentException.class, () -> livro.aplicarDesconto(new BigDecimal("-0.01")));
        assertThrows(IllegalArgumentException.class, () -> livro.aplicarDesconto(null));
    }

    @Test
    void startsAsDraftAndRoundsPricesToCents() {
        LivroFisico livro = new LivroFisico();
        assertEquals(StatusCatalogo.RASCUNHO, livro.getStatusCatalogo());
        definirPrecoInicial(livro, "10.005");
        assertEquals(new BigDecimal("10.01"), livro.getPreco());
    }

    @Test
    void publicationAndInactivationControlPurchaseEligibility() {
        LivroFisico livro = new LivroFisico();
        assertEquals(StatusCatalogo.RASCUNHO, livro.getStatusCatalogo());
        assertFalse(livro.podeSerAdicionadoACompra());

        livro.publicar();
        assertEquals(StatusCatalogo.PUBLICADO, livro.getStatusCatalogo());
        assertTrue(livro.podeSerAdicionadoACompra());

        livro.inativar();
        assertEquals(StatusCatalogo.INATIVO, livro.getStatusCatalogo());
        assertFalse(livro.podeSerAdicionadoACompra());
    }

    private void definirPrecoInicial(LivroFisico livro, String preco) {
        BigDecimal valor = new BigDecimal(preco).setScale(2, java.math.RoundingMode.HALF_UP);
        livro.alterarPrecoComHistorico(new HistoricoPrecoLivro(
                livro, null, valor, LocalDateTime.now()));
    }

    @Test
    void reducesStockOnlyWhenEnoughUnitsAreAvailable() {
        LivroFisico livro = new LivroFisico();
        livro.setQuantidadeEstoque(4);

        livro.baixarEstoque(3);

        assertEquals(1, livro.getQuantidadeEstoque());
        IllegalStateException stockException = assertThrows(
                IllegalStateException.class,
                () -> livro.baixarEstoque(2));
        assertEquals("Estoque insuficiente.", stockException.getMessage());

        IllegalArgumentException quantityException = assertThrows(
                IllegalArgumentException.class,
                () -> livro.baixarEstoque(0));
        assertEquals("A quantidade a baixar deve ser positiva.", quantityException.getMessage());
    }
}
