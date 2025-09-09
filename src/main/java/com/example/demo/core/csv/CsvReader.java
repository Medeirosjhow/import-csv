package com.example.demo.core.csv;

import java.io.Reader;
import java.util.function.Consumer;

public interface CsvReader {
    /**
     * Lê um CSV e envia cada linha (inclui número da linha de dados iniciados em 1) para o consumer.
     * O header é lido da primeira linha do arquivo.
     */
    void read(Reader reader, Consumer<CsvRow> rowConsumer);
}
