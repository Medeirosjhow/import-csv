package com.example.demo.application.validation;

import java.util.*;

public class RequiredFieldsValidator implements RowValidator {
    private final List<String> required;

    public RequiredFieldsValidator(String... required) {
        this.required = List.of(required);
    }

    @Override
    public ValidationResult validate(Map<String, String> rowMap, long rowNumber) {
        ValidationResult r = new ValidationResult();
        for (String field : required) {
            String v = rowMap.get(field);
            if (v == null || v.trim().isEmpty()) {
                r.add(field, "Campo obrigatório ausente");
            }
        }
        return r;
    }
}
