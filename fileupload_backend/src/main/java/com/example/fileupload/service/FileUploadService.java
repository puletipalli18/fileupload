package com.example.fileupload.service;

import com.example.fileupload.repository.FileStorageRepository;
import java.io.IOException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileUploadService {

	private final FileStorageRepository fileStorageRepository;

	public FileUploadService(FileStorageRepository fileStorageRepository) {
		this.fileStorageRepository = fileStorageRepository;
	}

	public FileUploadResult upload(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new InvalidFileUploadException("A non-empty file is required");
		}

		String filename = getSafeFilename(file.getOriginalFilename());
		String contentType = file.getContentType() == null
				? "application/octet-stream"
				: file.getContentType();
		UUID id = UUID.randomUUID();

		try {
			fileStorageRepository.save(id, file.getBytes());
		} catch (IOException exception) {
			throw new FileStorageException("Unable to store uploaded file", exception);
		}

		return new FileUploadResult(id, filename, contentType, file.getSize());
	}

	private String getSafeFilename(String originalFilename) {
		if (!StringUtils.hasText(originalFilename)) {
			throw new InvalidFileUploadException("A filename is required");
		}

		String cleanPath = StringUtils.cleanPath(originalFilename);
		int lastSeparator = cleanPath.lastIndexOf('/');
		String filename = cleanPath.substring(lastSeparator + 1);
		if (!StringUtils.hasText(filename) || ".".equals(filename) || "..".equals(filename)) {
			throw new InvalidFileUploadException("A valid filename is required");
		}
		return filename;
	}
}
