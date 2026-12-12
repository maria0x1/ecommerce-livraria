package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.model.LivroFisico;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.StatusCatalogo;
import br.unitins.tp1.model.Editora;
import br.unitins.tp1.repository.HistoricoPrecoLivroRepository;
import br.unitins.tp1.repository.LivroRepository;
import jakarta.persistence.EntityManager;

class LivroLifecycleServiceTest {

    private HistoricoPrecoLivroRepository historicoRepository;
    private EntityManager entityManager;
    private LivroLifecycleService lifecycleService;

    @BeforeEach
    void setUp() {
        historicoRepository = mock(HistoricoPrecoLivroRepository.class);
        entityManager = mock(EntityManager.class);
        lifecycleService = new LivroLifecycleService();
        lifecycleService.historicoPrecoLivroRepository = historicoRepository;
        lifecycleService.entityManager = entityManager;
    }

    @Test
    void publicationMakesBookVisibleToThePublicCatalogQuery() {
        LivroFisico livro = new LivroFisico();
        lifecycleService.publicar(livro);
        Editora editora = new Editora();
        editora.setId(4L);
        livro.setEditora(editora);
        LivroRepository repository = mock(LivroRepository.class);
        when(repository.findCatalogo()).thenReturn(List.of(livro));
        LivroServiceImpl catalogService = new LivroServiceImpl();
        catalogService.livroRepository = repository;

        List<?> catalogo = catalogService.findAll();

        assertEquals(1, catalogo.size());
        assertEquals(StatusCatalogo.PUBLICADO, livro.getStatusCatalogo());
        verify(repository).findCatalogo();
    }

    @Test
    void inactivationRemovesBookFromPurchaseEligibility() {
        LivroFisico livro = new LivroFisico();
        lifecycleService.publicar(livro);
        lifecycleService.inativar(livro);

        assertEquals(StatusCatalogo.INATIVO, livro.getStatusCatalogo());
        assertFalse(livro.podeSerAdicionadoACompra());
    }

    @Test
    void refusesPhysicalDeletionWhenPriceHistoryMustBePreserved() {
        LivroFisico livro = new LivroFisico();
        livro.setId(12L);
        when(historicoRepository.existeParaLivro(12L)).thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> lifecycleService.excluirFisicamente(livro));

        assertEquals(
                "Não é possível excluir fisicamente o livro: existem registros de histórico de preços. Inative-o para preservar o histórico.",
                exception.getMessage());
        verifyNoInteractions(entityManager);
    }

    @Test
    void physicallyDeletesWhenThereAreNoKnownDependencies() {
        LivroFisico livro = new LivroFisico();
        livro.setId(13L);
        when(historicoRepository.existeParaLivro(13L)).thenReturn(false);

        lifecycleService.excluirFisicamente(livro);

        verify(entityManager).remove(livro);
        verify(entityManager).flush();
    }
}
