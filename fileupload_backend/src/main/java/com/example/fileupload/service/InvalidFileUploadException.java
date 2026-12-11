package com.example.fileupload.service;

public class InvalidFileUploadException extends RuntimeException {

	public InvalidFileUploadException(String message) {
		super(message);
	}
}
