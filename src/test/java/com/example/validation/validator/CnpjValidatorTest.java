package com.example.validation.validator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CnpjValidatorTest {

    private final CnpjValidator validator = new CnpjValidator();

    @Test
    void shouldValidateNumericCnpj() {
        assertTrue(validator.isValid("11.222.333/0001-81", null));
    }

    @Test
    void shouldValidateAlphanumericCnpj() {
        String base = "12ABC34501DE";
        String validCnpj = base + calculateDigit(base, new int[]{5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2});
        validCnpj = validCnpj + calculateDigit(validCnpj.substring(0, 13), new int[]{6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2});
        assertTrue(validator.isValid(validCnpj, null));
    }

    @Test
    void shouldRejectWhenDigitsAreInvalid() {
        assertFalse(validator.isValid("11.222.333/0001-82", null));
    }

    @Test
    void shouldRejectWhenNullOrBlank() {
        assertFalse(validator.isValid(null, null));
        assertFalse(validator.isValid(" ", null));
    }

    private int calculateDigit(String base, int[] weights) {
        int sum = 0;
        for (int i = 0; i < weights.length; i++) {
            char character = base.charAt(i);
            int value = Character.isDigit(character) ? character - '0' : character - 48;
            sum += value * weights[i];
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }
}
