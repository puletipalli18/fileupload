package com.example.fileupload.service;

import java.time.Instant;
import java.util.UUID;

public record FileUploadResult(UUID id, String filename, String contentType, long size, Instant uploadedAt) {
}
