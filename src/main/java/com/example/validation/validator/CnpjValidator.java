package com.example.validation.validator;

import com.example.validation.annotation.CNPJ;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Locale;

public class CnpjValidator implements ConstraintValidator<CNPJ, String> {

    private static final int[] FIRST_WEIGHTS = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] SECOND_WEIGHTS = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return false;
        }
        String normalizedValue = normalize(value);
        if (!normalizedValue.matches("[A-Z0-9]{14}")) {
            return false;
        }
        if (!Character.isDigit(normalizedValue.charAt(12)) || !Character.isDigit(normalizedValue.charAt(13))) {
            return false;
        }
        if (hasAllCharactersEqual(normalizedValue)) {
            return false;
        }
        int firstDigit = calculateDigit(normalizedValue.substring(0, 12), FIRST_WEIGHTS);
        int secondDigit = calculateDigit(normalizedValue.substring(0, 12) + firstDigit, SECOND_WEIGHTS);
        int receivedFirstDigit = normalizedValue.charAt(12) - '0';
        int receivedSecondDigit = normalizedValue.charAt(13) - '0';
        return firstDigit == receivedFirstDigit && secondDigit == receivedSecondDigit;
    }

    private String normalize(String value) {
        return value.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
    }

    private boolean hasAllCharactersEqual(String value) {
        return value.chars().distinct().count() == 1;
    }

    private int calculateDigit(String base, int[] weights) {
        int sum = 0;
        for (int i = 0; i < weights.length; i++) {
            sum += toCalculationValue(base.charAt(i)) * weights[i];
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }

    private int toCalculationValue(char character) {
        if (Character.isDigit(character)) {
            return character - '0';
        }
        return character - 48;
    }
}
