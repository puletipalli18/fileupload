package com.example.fileupload.api;

import java.time.Instant;
import java.util.UUID;

public record FileUploadResponse(UUID id, String filename, String contentType, long size, Instant uploadedAt) {
}
