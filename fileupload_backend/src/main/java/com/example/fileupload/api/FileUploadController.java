package com.example.fileupload.api;

import com.example.fileupload.service.FileUploadResult;
import com.example.fileupload.service.FileUploadService;
import com.example.fileupload.repository.StoredFile;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
		FileUploadResponse response = toResponse(result);
		return ResponseEntity.status(HttpStatus.CREATED)
				.header(HttpHeaders.LOCATION, "/api/files/" + result.id())
				.body(response);
	}

	@GetMapping
	public List<FileUploadResponse> list() {
		return fileUploadService.listFiles().stream()
				.map(this::toResponse)
				.toList();
	}

	@GetMapping("/{id}")
	public FileUploadResponse get(@PathVariable UUID id) {
		return toResponse(fileUploadService.getFile(id));
	}

	@GetMapping("/{id}/download")
	public ResponseEntity<byte[]> download(@PathVariable UUID id) {
		StoredFile file = fileUploadService.getFile(id);
		byte[] contents = fileUploadService.downloadFile(file);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_OCTET_STREAM)
				.contentLength(contents.length)
				.header(HttpHeaders.CONTENT_DISPOSITION,
						ContentDisposition.attachment()
								.filename(file.filename(), StandardCharsets.UTF_8)
								.build()
								.toString())
				.body(contents);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable UUID id) {
		fileUploadService.deleteFile(id);
		return ResponseEntity.noContent().build();
	}

	private FileUploadResponse toResponse(StoredFile file) {
		return new FileUploadResponse(
				file.id(), file.filename(), file.contentType(), file.size(), file.uploadedAt());
	}

	private FileUploadResponse toResponse(FileUploadResult result) {
		return new FileUploadResponse(
				result.id(), result.filename(), result.contentType(), result.size(), result.uploadedAt());
	}
}
