package br.unitins.tp1.validation;

import br.unitins.tp1.model.CpfUtils;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CpfConstraintValidator implements ConstraintValidator<Cpf, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || CpfUtils.isValid(value);
    }
}
