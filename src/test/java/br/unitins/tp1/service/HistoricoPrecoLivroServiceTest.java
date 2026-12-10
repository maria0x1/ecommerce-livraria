package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.model.HistoricoPrecoLivro;
import br.unitins.tp1.model.LivroFisico;
import br.unitins.tp1.repository.HistoricoPrecoLivroRepository;

class HistoricoPrecoLivroServiceTest {

    private HistoricoPrecoLivroRepository repository;
    private HistoricoPrecoLivroService service;

    @BeforeEach
    void setUp() {
        repository = mock(HistoricoPrecoLivroRepository.class);
        service = new HistoricoPrecoLivroService();
        service.historicoRepository = repository;
    }

    @Test
    void recordsInitialPriceWhenBookIsCreated() {
        LivroFisico livro = new LivroFisico();
        service.prepararPrecoInicial(livro, new BigDecimal("29.90"));

        HistoricoPrecoLivro historico = livro.getHistoricoPrecos().getFirst();
        assertNull(historico.getPrecoAnterior());
        assertEquals(new BigDecimal("29.90"), historico.getPrecoNovo());
        assertEquals(livro, historico.getLivro());
        verifyNoInteractions(repository);
    }

    @Test
    void recordsPriceChangesAndSkipsUnchangedPrices() {
        LivroFisico livro = new LivroFisico();
        service.prepararPrecoInicial(livro, new BigDecimal("29.90"));

        assertTrue(service.alterarPreco(livro, new BigDecimal("35.00")));
        HistoricoPrecoLivro historico = livro.getHistoricoPrecos().getLast();
        assertEquals(new BigDecimal("29.90"), historico.getPrecoAnterior());
        assertEquals(new BigDecimal("35.00"), historico.getPrecoNovo());

        assertFalse(service.alterarPreco(livro, new BigDecimal("35.00")));
        assertEquals(2, livro.getHistoricoPrecos().size());
        verify(repository).persist(historico);
    }

    @Test
    void discountUsesSamePriceHistoryPath() {
        LivroFisico livro = new LivroFisico();
        service.prepararPrecoInicial(livro, new BigDecimal("80.00"));
        BigDecimal precoComDesconto = livro.aplicarDesconto(new BigDecimal("15"));

        service.alterarPreco(livro, precoComDesconto);

        HistoricoPrecoLivro historico = livro.getHistoricoPrecos().getLast();
        assertEquals(new BigDecimal("68.00"), livro.getPreco());
        assertEquals(new BigDecimal("80.00"), historico.getPrecoAnterior());
        assertEquals(new BigDecimal("68.00"), historico.getPrecoNovo());
    }

    @Test
    void rejectsNullAndNegativePricesWithoutPersistingHistory() {
        LivroFisico livro = new LivroFisico();
        assertThrows(IllegalArgumentException.class, () -> service.alterarPreco(livro, null));
        assertThrows(IllegalArgumentException.class,
                () -> service.alterarPreco(livro, new BigDecimal("-1.00")));
        verifyNoInteractions(repository);
    }
}
