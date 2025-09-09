package com.example.demo.application.pipeline;

import com.example.demo.api.dto.UploadSummary;
import com.example.demo.application.validation.RowValidator;
import com.example.demo.application.validation.ValidationResult;
import com.example.demo.core.csv.CsvReader;
import com.example.demo.core.csv.CsvRow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * Pipeline genérica de ingestão: parse -> validação -> mapeamento -> sink.
 * Responsabilidade: orquestrar o fluxo, contar métricas de sucesso/erro e não conhecer detalhes de domínio.
 */
public class IngestionPipeline<T> {
    private static final Logger log = LoggerFactory.getLogger(IngestionPipeline.class);

    private final CsvReader reader;
    private final Charset charset;

    public interface RowMapper<T> {
        T map(Map<String, String> row, long rowNumber);
    }

    public IngestionPipeline(CsvReader reader, Charset charset) {
        this.reader = reader;
        this.charset = charset;
    }

    public com.example.demo.api.dto.UploadSummary run(InputStream in, RowMapper<T> mapper, RowValidator validator, Consumer<T> sink) {
        AtomicLong total = new AtomicLong();
        AtomicLong ok = new AtomicLong();
        AtomicLong err = new AtomicLong();

        reader.read(new InputStreamReader(in, charset), (CsvRow row) -> {
            long n = total.incrementAndGet();
            Map<String, String> map = row.asMap();

            ValidationResult vr = (validator != null) ? validator.validate(map, n) : new ValidationResult();
            if (!vr.isValid()) {
                err.incrementAndGet();
                vr.errors().forEach(e -> log.warn("Validação falhou linha {}: {} -> {}", n, e.field(), e.message()));
                return; // pula a linha inválida (idempotência)
            }
            try {
                T obj = mapper.map(map, n);
                sink.accept(obj);
                ok.incrementAndGet();
            } catch (RuntimeException ex) {
                err.incrementAndGet();
                log.warn("Falha ao mapear/processar linha {}: {} | row={}", n, ex.getMessage(), map);
            }
        });
        return new UploadSummary(total.get(), ok.get(), err.get());
    }
}
