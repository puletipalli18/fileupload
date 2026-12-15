package com.example.fileupload.api;

import com.example.fileupload.service.FileStorageException;
import com.example.fileupload.service.InvalidFileUploadException;
import com.example.fileupload.service.UploadedFileNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(InvalidFileUploadException.class)
	public ResponseEntity<ApiErrorResponse> handleInvalidUpload(InvalidFileUploadException exception) {
		return error(HttpStatus.BAD_REQUEST, exception.getMessage());
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<ApiErrorResponse> handleUploadTooLarge(MaxUploadSizeExceededException exception) {
		return error(HttpStatus.CONTENT_TOO_LARGE, "Uploaded file exceeds the 10 MB limit");
	}

	@ExceptionHandler(FileStorageException.class)
	public ResponseEntity<ApiErrorResponse> handleStorageFailure(FileStorageException exception) {
		return error(HttpStatus.INTERNAL_SERVER_ERROR, exception.getMessage());
	}

	@ExceptionHandler(UploadedFileNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleFileNotFound(UploadedFileNotFoundException exception) {
		return error(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	private ResponseEntity<ApiErrorResponse> error(HttpStatus status, String message) {
		ApiErrorResponse response = new ApiErrorResponse(status.value(), status.getReasonPhrase(), message);
		return ResponseEntity.status(status).body(response);
	}
}
