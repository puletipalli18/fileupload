package com.example.fileupload.messaging;

import java.time.Instant;
import java.util.UUID;

public record FileUploadedEvent(
		UUID id,
		String filename,
		String contentType,
		long size,
		Instant uploadedAt) {
}
