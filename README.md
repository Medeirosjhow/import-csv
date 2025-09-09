# CSV Upload API — Clean Architecture (Spring Boot)

**Resumo**: API REST que recebe CSV (multipart ou `text/csv`), faz parsing **nativo** (RFC 4180 estrito),
valida, mapeia para domínio e executa um *sink* (ex.: logar, salvar em DB).

## Arquitetura
- `core/csv`: parser agnóstico (`CsvReader`, `Rfc4180CsvReader`, `CsvSettings`).
- `application/validation`: validadores plugáveis (`RequiredFieldsValidator`, `RegexValidator`, `CompositeValidator`).
- `application/pipeline`: orquestra parse → validação → map → sink.
- `domain`: `UserRecord`, `UserRecordMapper` (não dependem de Spring).
- `api`: `CsvUploadController` + `GlobalExceptionHandler`.
- `infra/config`: `CsvProperties`, `CsvReaderConfig` (configura parser via propriedades).
- `scripts/`: utilitários `dev.sh`, `test.sh`, `package.sh`.

## Execução
```bash
./mvnw spring-boot:run
# ou
./scripts/dev.sh
```

## Upload (multipart)
```bash
curl -X POST "http://localhost:8082/api/v1/csv/users"           -H "Accept: application/json"           -F "file=@users.csv"
```

## Upload (`text/csv`)
```bash
curl -X POST "http://localhost:8082/api/v1/csv/users"           -H "Content-Type: text/csv"           --data-binary @users.csv
```

## CSV esperado
- Delimitador configurável (`csv.delimiter`, padrão `;` neste projeto).
- Aspas internas: duplicadas `""` e campo todo **entre aspas** (RFC 4180).
- Datas: `yyyy-MM-dd` **ou** `dd/MM/yyyy`.

## Propriedades (`application.yml`)
```yaml
csv:
  delimiter: ";"
  quote: '"'
  charset: UTF-8
  skip-blank-lines: true
  max-columns: 2000
  max-field-length: 1048576
  max-record-length: 10485760
```

## Testes
```bash
./scripts/test.sh
```

## Empacotar
```bash
./scripts/package.sh
```
