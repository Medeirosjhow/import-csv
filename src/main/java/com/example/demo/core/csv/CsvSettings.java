package com.example.demo.core.csv;

import java.nio.charset.Charset;

public final class CsvSettings {
    public final char delimiter;
    public final char quote;
    public final boolean skipBlankLines;
    public final int maxColumns;
    public final int maxFieldLength;
    public final int maxRecordLength;
    public final Charset charset;
    public final boolean permissiveQuotes;

    public CsvSettings(char delimiter, char quote, boolean skipBlankLines,
                       int maxColumns, int maxFieldLength, int maxRecordLength,
                       Charset charset, boolean permissiveQuotes) {
        this.delimiter = delimiter;
        this.quote = quote;
        this.skipBlankLines = skipBlankLines;
        this.maxColumns = maxColumns;
        this.maxFieldLength = maxFieldLength;
        this.maxRecordLength = maxRecordLength;
        this.charset = charset;
        this.permissiveQuotes = permissiveQuotes;
    }
}