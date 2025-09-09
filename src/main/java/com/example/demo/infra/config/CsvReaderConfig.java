package com.example.demo.infra.config;

import com.example.demo.core.csv.CsvReader;
import com.example.demo.core.csv.CsvSettings;
import com.example.demo.core.csv.Rfc4180CsvReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.Charset;

@Configuration
public class CsvReaderConfig {

    @Bean
    public CsvReader csvReader(CsvProperties props) {
        CsvSettings settings = new CsvSettings(
                props.delimiterChar(),
                props.quoteChar(),
                props.isSkipBlankLines(),
                props.getMaxColumns(),
                props.getMaxFieldLength(),
                props.getMaxRecordLength(),
                Charset.forName(props.getCharset()),
                props.isPermissiveQuotes()
        );
        return new Rfc4180CsvReader(settings);
    }
}