package com.example.demo.application.validation;

import java.util.Map;
import java.util.regex.Pattern;

public class RegexValidator implements RowValidator {
    private final String field;
    private final Pattern pattern;
    private final String message;

    public RegexValidator(String field, String regex, String message) {
        this.field = field;
        this.pattern = Pattern.compile(regex);
        this.message = message;
    }

    @Override
    public ValidationResult validate(Map<String, String> rowMap, long rowNumber) {
        ValidationResult r = new ValidationResult();
        String v = rowMap.get(field);
        if (v != null && !v.isBlank() && !pattern.matcher(v).matches()) {
            r.add(field, message);
        }
        return r;
    }
}
