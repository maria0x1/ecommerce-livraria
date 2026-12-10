package br.unitins.tp1.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class TipoEnderecoTest {

    @Test
    void resolvesStableIdsAndLabels() {
        assertEquals(TipoEndereco.CASA, TipoEndereco.valueOf(1));
        assertEquals(TipoEndereco.TRABALHO, TipoEndereco.valueOf(2));
        assertEquals(TipoEndereco.OUTRO, TipoEndereco.valueOf(3));
        assertNull(TipoEndereco.valueOf(99));
        assertEquals("Casa", TipoEndereco.CASA.getLABEL());
    }
}
