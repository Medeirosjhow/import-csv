package com.example.demo.application.validation;

import java.util.*;

public class ValidationResult {
    private final List<ValidationError> errors = new ArrayList<>();

    public void add(String field, String message) {
        errors.add(new ValidationError(field, message));
    }

    public boolean isValid() {
        return errors.isEmpty();
    }

    public List<ValidationError> errors() {
        return Collections.unmodifiableList(errors);
    }
}
