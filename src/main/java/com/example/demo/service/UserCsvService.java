package com.example.demo.service;

import com.example.demo.api.dto.UploadSummary;
import com.example.demo.application.pipeline.IngestionPipeline;
import com.example.demo.application.validation.CompositeValidator;
import com.example.demo.application.validation.RegexValidator;
import com.example.demo.application.validation.RequiredFieldsValidator;
import com.example.demo.application.validation.RowValidator;
import com.example.demo.core.csv.CsvReader;
import com.example.demo.core.csv.Rfc4180CsvReader;
import com.example.demo.domain.UserRecord;
import com.example.demo.domain.UserRecordMapper;
import com.example.demo.infra.config.CsvProperties;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.List;
import java.util.function.Consumer;

@Service
public class UserCsvService {


    private final CsvReader reader;
    private final Charset charset;


    public UserCsvService(CsvReader reader, CsvProperties props) {
        this.reader = reader;
        this.charset = Charset.forName(props.getCharset());
    }


    public UploadSummary process(InputStream inputStream, Consumer<UserRecord> sink) {
        IngestionPipeline<UserRecord> pipeline = new IngestionPipeline<>(reader, charset);


        RowValidator validator = new CompositeValidator(List.of(
            new RequiredFieldsValidator("id", "name", "email", "birthDate"),
            new RegexValidator("email", "^[^@]+@[^@]+\\.[^@]+$", "Formato de e-mail inválido")
        ));


        return pipeline.run(inputStream, new UserRecordMapper(), validator, sink);
    }
}
