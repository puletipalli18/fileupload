# fileupload_backend

Java 17 Spring Boot REST service scaffold with multipart request support.

## Requirements

- Java 17

## Run

From this directory:

```powershell
.\mvnw.cmd spring-boot:run
```

The health endpoint is available at `http://localhost:8080/actuator/health`.
Multipart uploads are limited to 10 MB per file and request by default. Uploaded
files are stored in the `uploads` directory by default; set `FILE_UPLOAD_DIR` to
choose another storage directory.

## Upload API

`POST /api/files` accepts a multipart form field named `file` and returns
`201 Created` with the stored file's generated ID and metadata.

```powershell
curl.exe -F "file=@C:\path\to\file.pdf" http://localhost:8080/api/files
```

The service is layered into the `api` controller/response layer, `service`
validation and orchestration layer, and `repository` storage abstraction with a
local filesystem implementation. Files are stored under a UUID-based name, so
user-supplied filenames are not used as filesystem paths.

## OpenAPI

The OpenAPI JSON specification is available at
`http://localhost:8080/v3/api-docs`. Browse and interact with the API at
`http://localhost:8080/swagger-ui/index.html`.

## Build and test

```powershell
.\mvnw.cmd test
```

The project includes Spring MVC, validation, Actuator, Springdoc OpenAPI, and
Spring Boot test dependencies.
