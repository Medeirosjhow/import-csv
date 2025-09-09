package com.example.demo.application.validation;

import java.util.*;

public class CompositeValidator implements RowValidator {
    private final List<RowValidator> validators;

    public CompositeValidator(List<RowValidator> validators) {
        this.validators = validators;
    }

    @Override
    public ValidationResult validate(Map<String, String> rowMap, long rowNumber) {
        ValidationResult result = new ValidationResult();
        for (RowValidator v : validators) {
            ValidationResult r = v.validate(rowMap, rowNumber);
            r.errors().forEach(e -> result.add(e.field(), e.message()));
        }
        return result;
    }
}
