package com.example.demo.api;

import com.example.demo.api.dto.UploadSummary;
import com.example.demo.service.UserCsvService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@RestController
@RequestMapping(path = "/api/v1/csv")
@RequiredArgsConstructor
@Slf4j
/**
 * Controller REST para upload e ingestão de CSV.
 * Expõe endpoints para multipart/form-data e text/csv.
 */
public class CsvUploadController {


    private final UserCsvService userCsvService;

    // Support Multipart
    @PostMapping(path = "/users", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UploadSummary> uploadUsersMultipart(@RequestPart("file")MultipartFile file) throws IOException {
        validateFile(file);
        var summary = userCsvService.process(file.getInputStream(), user -> log.info("[USER] {}", user));
        return ResponseEntity.status(HttpStatus.CREATED).body(summary);
    }

    // Support text/csv (optional)
    @PostMapping(path = "/users", consumes = { "text/csv", MediaType.TEXT_PLAIN_VALUE }, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UploadSummary> uploadUsersRaw(@RequestBody byte[] body){
        var summary = userCsvService.process(new ByteArrayInputStream(body), user -> log.info("[USER] {}", user));
        return ResponseEntity.status(HttpStatus.CREATED).body(summary);
    }

    private void validateFile(MultipartFile file){
        if (file == null || file.isEmpty()){
            throw new IllegalArgumentException("Arquivo vazio ou ausente");
        }
        String filename = file.getOriginalFilename();
        if (!StringUtils.hasText(filename) || !filename.toLowerCase().endsWith(".csv")){
            throw new IllegalArgumentException("Arquivo deve ter extensão .csv");
        }
        String contentType = file.getContentType();
        if (contentType != null && !(contentType.contains("csv") || contentType.contains("text"))){
            throw new IllegalArgumentException("Content-Type inválido para CSV: " + contentType);
        }
    }
}
