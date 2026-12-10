package br.unitins.tp1.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.validation.CpfConstraintValidator;

class CpfUtilsTest {

    @Test
    void validatesAndNormalizesCpf() {
        assertTrue(CpfUtils.isValid("529.982.247-25"));
        assertEquals("52998224725", CpfUtils.normalize("529.982.247-25"));
        assertFalse(CpfUtils.isValid("529.982.247-24"));
        assertFalse(CpfUtils.isValid("111.111.111-11"));
        assertFalse(CpfUtils.isValid("abcdefghijk"));
    }

    @Test
    void jakartaConstraintValidatorUsesCpfCheckDigits() {
        CpfConstraintValidator validator = new CpfConstraintValidator();

        assertTrue(validator.isValid("529.982.247-25", null));
        assertFalse(validator.isValid("529.982.247-24", null));
    }
}
