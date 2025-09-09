package com.example.demo.infra.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "csv")
public class CsvProperties {
    private String delimiter = ",";
    private String quote = "\"";
    private String charset = "UTF-8";
    private boolean skipBlankLines = true;
    private int maxColumns = 2000;
    private int maxFieldLength = 1_048_576; // 1 MiB
    private int maxRecordLength = 10_485_760; // 10 MiB

    public String getDelimiter() {
        return delimiter;
    }

    public void setDelimiter(String delimiter) {
        this.delimiter = delimiter;
    }

    public String getQuote() {
        return quote;
    }

    public void setQuote(String quote) {
        this.quote = quote;
    }

    public String getCharset() {
        return charset;
    }

    public void setCharset(String charset) {
        this.charset = charset;
    }

    public boolean isSkipBlankLines() {
        return skipBlankLines;
    }

    public void setSkipBlankLines(boolean skipBlankLines) {
        this.skipBlankLines = skipBlankLines;
    }

    public int getMaxColumns() {
        return maxColumns;
    }

    public void setMaxColumns(int maxColumns) {
        this.maxColumns = maxColumns;
    }

    public int getMaxFieldLength() {
        return maxFieldLength;
    }

    public void setMaxFieldLength(int maxFieldLength) {
        this.maxFieldLength = maxFieldLength;
    }

    public int getMaxRecordLength() {
        return maxRecordLength;
    }

    public void setMaxRecordLength(int maxRecordLength) {
        this.maxRecordLength = maxRecordLength;
    }

    public char delimiterChar() {
        return delimiter.charAt(0);
    }

    public char quoteChar() {
        return quote.charAt(0);
    }

    private boolean permissiveQuotes = false;

    public boolean isPermissiveQuotes() {
        return permissiveQuotes;
    }

    public void setPermissiveQuotes(boolean permissiveQuotes) {
        this.permissiveQuotes = permissiveQuotes;
    }
}