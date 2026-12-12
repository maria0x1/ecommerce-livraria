package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.model.Editora;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.repository.CategoriaRepository;
import br.unitins.tp1.repository.EditoraRepository;
import br.unitins.tp1.repository.LivroRepository;

class MasterDataCrudIntegrityTest {

    @Test
    void categoryReferencedByBooksCannotBeDeleted() {
        CategoriaRepository categories = mock(CategoriaRepository.class);
        LivroRepository books = mock(LivroRepository.class);
        CategoriaServiceImpl service = new CategoriaServiceImpl();
        service.categoriaRepository = categories;
        service.livroRepository = books;
        when(categories.findById(7L)).thenReturn(new Categoria());
        when(books.count("categorias.id", 7L)).thenReturn(1L);

        assertThrows(ConflictException.class, () -> service.delete(7L));
        verify(categories, never()).deleteById(7L);
    }

    @Test
    void publisherReferencedByBooksCannotBeDeleted() {
        EditoraRepository publishers = mock(EditoraRepository.class);
        LivroRepository books = mock(LivroRepository.class);
        EditoraServiceImpl service = new EditoraServiceImpl();
        service.editoraRepository = publishers;
        service.livroRepository = books;
        when(publishers.findById(8L)).thenReturn(new Editora());
        when(books.count("editora.id", 8L)).thenReturn(1L);

        assertThrows(ConflictException.class, () -> service.delete(8L));
        verify(publishers, never()).deleteById(8L);
    }
}
