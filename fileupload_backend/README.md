# fileupload_backend

Java 17 Spring Boot REST service for uploading, listing, downloading, and deleting files.

## Requirements and run

- Java 17

From this directory:

```powershell
.\mvnw.cmd spring-boot:run
```

The health endpoint is available at `http://localhost:8080/actuator/health`.
Multipart uploads are limited to 10 MB per file and request. Uploaded file
contents are stored under UUID-based names in the `uploads` directory by
default; set `FILE_UPLOAD_DIR` to choose another storage directory.

## Metadata database

File metadata is stored in the temporary H2 in-memory database
`jdbc:h2:mem:fileupload`. The database is created when Spring Boot starts, and
`src/main/resources/schema.sql` creates the `uploaded_file` table automatically.
Metadata is cleared when the backend process stops. The actual uploaded files
remain in the storage directory until deleted, so files left there after a
restart are not listed by the API.

## File APIs

- `POST /api/files` — upload one multipart field named `file`; returns `201`
  with the generated ID and metadata.
- `GET /api/files` — list all file metadata.
- `GET /api/files/{id}` — retrieve metadata for one file.
- `GET /api/files/{id}/download` — download the file as an attachment.
- `DELETE /api/files/{id}` — permanently remove the stored file and its metadata;
  returns `204`.

Unknown IDs return `404`. The OpenAPI specification is at
`http://localhost:8080/v3/api-docs`; Swagger UI is at
`http://localhost:8080/swagger-ui/index.html`.

## Build and test

```powershell
.\mvnw.cmd test
```
