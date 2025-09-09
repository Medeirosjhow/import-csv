package com.example.demo.application.validation;

import java.util.Map;

/**
 * Valida o mapa colula->valor de uma linha
 */
public interface RowValidator {
    ValidationResult validate(Map<String, String> rowMap, long rowNumber);
}
