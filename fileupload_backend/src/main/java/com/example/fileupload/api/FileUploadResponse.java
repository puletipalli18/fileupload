package com.example.fileupload.api;

import java.util.UUID;

public record FileUploadResponse(UUID id, String filename, String contentType, long size) {
}
