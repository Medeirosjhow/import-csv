package com.example.demo.domain;

import com.example.demo.application.pipeline.IngestionPipeline.RowMapper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Mapeia uma linha CSV (mapa coluna->valor) para {@link UserRecord}.
 * Responsável apenas por conversão e validação de formato/campo obrigatório.
 */
public class UserRecordMapper implements RowMapper<UserRecord> {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;        // yyyy-MM-dd
    private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public UserRecord map(Map<String, String> row, long rowNumber) {
        Long id = parseLong(required(row, "id"), "id");
        String name = required(row, "name");
        String email = required(row, "email");
        LocalDate birth = parseDate(required(row, "birthDate"), "birthDate");
        return new UserRecord(id, name, email, birth);
    }

    private static String required(Map<String, String> row, String key) {
        String v = row.get(key);
        if (v == null || v.trim().isEmpty()) {
            throw new IllegalArgumentException("Campo obrigatório: " + key);
        }
        return v.trim();
    }

    private static Long parseLong(String v, String key) {
        try {
            return Long.parseLong(v);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Campo '" + key + "' inválido (número)");
        }
    }

    private static LocalDate parseDate(String v, String key) {
        // Aceita yyyy-MM-dd e dd/MM/yyyy
        try {
            return LocalDate.parse(v, ISO);
        } catch (DateTimeParseException e1) {
            try {
                return LocalDate.parse(v, BR);
            } catch (DateTimeParseException e2) {
                throw new IllegalArgumentException("Campo '" + key + "' inválido (yyyy-MM-dd ou dd/MM/yyyy)");
            }
        }
    }
}
