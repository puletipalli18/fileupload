package com.example.fileupload.api;

import com.example.fileupload.service.FileUploadResult;
import com.example.fileupload.service.FileUploadService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
public class FileUploadController {

	private final FileUploadService fileUploadService;

	public FileUploadController(FileUploadService fileUploadService) {
		this.fileUploadService = fileUploadService;
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<FileUploadResponse> upload(@RequestPart("file") MultipartFile file) {
		FileUploadResult result = fileUploadService.upload(file);
		FileUploadResponse response = new FileUploadResponse(
				result.id(),
				result.filename(),
				result.contentType(),
				result.size());
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
}
