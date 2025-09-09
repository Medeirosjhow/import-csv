package com.example.demo.core.csv;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Representa uma linha lógica de CSV. O parser não valida regras de negócio.
 */
public record CsvRow(List<String> header, List<String> fields, long rowNumber) {
    public Map<String, String> asMap() {
        Map<String, String> m = new LinkedHashMap<>();
        int max = Math.max(header.size(), fields.size());
        for (int i = 0; i < max; i++) {
            String key = i < header.size() ? header.get(i).trim() : "_extra_col_" + i;
            String val = i < fields.size() ? fields.get(i) : "";
            m.put(key, val);
        }
        return m;
    }
}
