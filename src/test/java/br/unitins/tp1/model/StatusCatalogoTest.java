package br.unitins.tp1.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class StatusCatalogoTest {

    @Test
    void resolvesStableIdsAndKeepsEnumNames() {
        assertEquals(StatusCatalogo.RASCUNHO, StatusCatalogo.valueOf(1));
        assertEquals(StatusCatalogo.PUBLICADO, StatusCatalogo.valueOf(2));
        assertEquals(StatusCatalogo.INATIVO, StatusCatalogo.valueOf(3));
        assertNull(StatusCatalogo.valueOf(99));
        assertEquals("PUBLICADO", StatusCatalogo.PUBLICADO.name());
        assertEquals("Publicado", StatusCatalogo.PUBLICADO.getLABEL());
    }
}
