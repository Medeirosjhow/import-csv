package com.example.demo.core.csv;

import java.io.*;
import java.util.*;
import java.util.function.Consumer;

/**
 * Parser nativo RFC 4180 (estrito):
 * - Delimitador por caractere (configurável).
 * - Aspas duplas; aspas escapadas por "" ; aspas só podem abrir no início do campo.
 * - CRLF/LF; suporta quebras de linha dentro de campos aspados.
 * - EOF dentro de aspas lança erro.
 * - Linhas em branco opcionais para pular.
 * - Limites de segurança por registro, campo e número de colunas.
 */
public class Rfc4180CsvReader implements CsvReader {

    private final CsvSettings cfg;

    public Rfc4180CsvReader(CsvSettings cfg) {
        this.cfg = Objects.requireNonNull(cfg);
    }

    @Override
    public void read(Reader reader, Consumer<CsvRow> rowConsumer) {
        Objects.requireNonNull(reader, "reader");
        Objects.requireNonNull(rowConsumer, "rowConsumer");

        try (BufferedReader br = new BufferedReader(reader)) {
            List<String> header = readRecord(br);
            if (header == null || header.isEmpty()) {
                throw new CsvParseException("Header ausente ou vazio");
            }

            // Remove BOM (UTF-8) do primeiro header, se presente
            if (!header.isEmpty() && !header.get(0).isEmpty() && header.get(0).charAt(0) == '\uFEFF') {
                header.set(0, header.get(0).substring(1));
            }

            long rowNum = 0;
            List<String> fields;
            while ((fields = readRecord(br)) != null) {
                // Se pular linhas em branco, descarte registros vazios totais
                if (cfg.skipBlankLines && fields.size() == 1 && fields.get(0).isEmpty()) {
                    continue;
                }
                rowConsumer.accept(new CsvRow(header, fields, ++rowNum));
            }
        } catch (IOException e) {
            throw new CsvParseException("Erro de I/O durante parsing", e);
        }
    }

    /**
     * Lê um registro (linha lógica), respeitando aspas e CRLF/LF.
     * Pode consumir múltiplas linhas físicas quando há quebras dentro de campos aspados.
     */
    private List<String> readRecord(BufferedReader br) throws IOException {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        int ch;
        boolean readAny = false;
        int columns = 0;
        int recordChars = 0;

        while (true) {
            br.mark(1);
            ch = br.read();

            // EOF
            if (ch == -1) {
                if (inQuotes) {
                    throw new CsvParseException("Campo entre aspas não foi fechado antes do EOF");
                }
                if (!readAny && out.isEmpty() && cur.length() == 0) {
                    return null; // EOF sem nada lido
                }
                out.add(cur.toString());
                columns++;
                enforceColumnLimit(columns);
                return out;
            }

            readAny = true;
            char c = (char) ch;
            recordChars++;
            enforceRecordLimit(recordChars);

            if (inQuotes) {
                if (c == cfg.quote) {
                    br.mark(1);
                    int next = br.read();
                    if (next == cfg.quote) {
                        // aspas escapada: "" -> "
                        cur.append(cfg.quote);
                        enforceFieldLimit(cur.length());
                    } else {
                        inQuotes = false;
                        if (next != -1) br.reset();
                    }
                } else {
                    cur.append(c);
                    enforceFieldLimit(cur.length());
                }
            } else {
                // Fora de aspas
                if (c == cfg.quote) {
                    if (cur.length() == 0) {
                        inQuotes = true; // só permite abrir aspas no início do campo
                    } else {
                        throw new CsvParseException("Aspas no meio do campo não é permitido (RFC 4180)");
                    }
                } else if (c == cfg.delimiter) {
                    out.add(cur.toString());
                    cur.setLength(0);
                    columns++;
                    enforceColumnLimit(columns);
                } else if (c == '\n') {
                    if (!curHasData(out, cur) && cfg.skipBlankLines) {
                        // linha em branco → reinicia contadores do registro e continua
                        readAny = false; columns = 0; recordChars = 0; cur.setLength(0); out.clear();
                        continue;
                    }
                    out.add(cur.toString());
                    columns++;
                    enforceColumnLimit(columns);
                    return out;
                } else if (c == '\r') {
                    br.mark(1);
                    int next = br.read();
                    if (next != '\n' && next != -1) br.reset();
                    if (!curHasData(out, cur) && cfg.skipBlankLines) {
                        readAny = false; columns = 0; recordChars = 0; cur.setLength(0); out.clear();
                        continue;
                    }
                    out.add(cur.toString());
                    columns++;
                    enforceColumnLimit(columns);
                    return out;
                } else {
                    cur.append(c);
                    enforceFieldLimit(cur.length());
                }
            }
        }
    }

    private boolean curHasData(List<String> out, StringBuilder cur) {
        // true se não for linha totalmente vazia
        return !(out.isEmpty() && cur.length() == 0);
    }

    private void enforceFieldLimit(int len) {
        if (cfg.maxFieldLength > 0 && len > cfg.maxFieldLength) {
            throw new CsvParseException("Tamanho do campo excede o limite de " + cfg.maxFieldLength + " caracteres");
        }
    }

    private void enforceColumnLimit(int cols) {
        if (cfg.maxColumns > 0 && cols > cfg.maxColumns) {
            throw new CsvParseException("Número de colunas excede o limite de " + cfg.maxColumns);
        }
    }

    private void enforceRecordLimit(int chars) {
        if (cfg.maxRecordLength > 0 && chars > cfg.maxRecordLength) {
            throw new CsvParseException("Tamanho do registro excede o limite de " + cfg.maxRecordLength + " caracteres");
        }
    }
}
