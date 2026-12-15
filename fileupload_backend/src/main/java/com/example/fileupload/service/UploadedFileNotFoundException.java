package com.example.fileupload.service;

import java.util.UUID;

public class UploadedFileNotFoundException extends RuntimeException {

	public UploadedFileNotFoundException(UUID id) {
		super("File not found: " + id);
	}
}
