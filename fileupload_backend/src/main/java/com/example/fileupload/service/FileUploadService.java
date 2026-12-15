package com.example.fileupload.service;

import com.example.fileupload.messaging.FileUploadedEvent;
import com.example.fileupload.messaging.FileUploadedEventPublisher;
import com.example.fileupload.repository.FileMetadataRepository;
import com.example.fileupload.repository.FileStorageRepository;
import com.example.fileupload.repository.StoredFile;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileUploadService {

	private final FileStorageRepository fileStorageRepository;
	private final FileMetadataRepository fileMetadataRepository;
	private final FileUploadedEventPublisher fileUploadedEventPublisher;

	public FileUploadService(
			FileStorageRepository fileStorageRepository,
			FileMetadataRepository fileMetadataRepository,
			FileUploadedEventPublisher fileUploadedEventPublisher) {
		this.fileStorageRepository = fileStorageRepository;
		this.fileMetadataRepository = fileMetadataRepository;
		this.fileUploadedEventPublisher = fileUploadedEventPublisher;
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
		Instant uploadedAt = Instant.now();

		try {
			fileStorageRepository.save(id, file.getBytes());
		} catch (IOException exception) {
			throw new FileStorageException("Unable to store uploaded file", exception);
		}

		StoredFile storedFile = new StoredFile(id, filename, contentType, file.getSize(), uploadedAt);
		try {
			fileMetadataRepository.save(storedFile);
		} catch (DataAccessException exception) {
			try {
				fileStorageRepository.delete(id);
			} catch (IOException cleanupException) {
				exception.addSuppressed(cleanupException);
			}
			throw new FileStorageException("Unable to store uploaded file metadata", exception);
		}

		fileUploadedEventPublisher.publish(
				new FileUploadedEvent(id, filename, contentType, file.getSize(), uploadedAt));

		return new FileUploadResult(id, filename, contentType, file.getSize(), uploadedAt);
	}

	public List<StoredFile> listFiles() {
		return fileMetadataRepository.findAll();
	}

	public StoredFile getFile(UUID id) {
		return fileMetadataRepository.findById(id)
				.orElseThrow(() -> new UploadedFileNotFoundException(id));
	}

	public byte[] downloadFile(StoredFile file) {
		try {
			return fileStorageRepository.load(file.id());
		} catch (IOException exception) {
			throw new FileStorageException("Unable to read uploaded file", exception);
		}
	}

	public void deleteFile(UUID id) {
		getFile(id);
		try {
			fileStorageRepository.delete(id);
		} catch (IOException exception) {
			throw new FileStorageException("Unable to delete uploaded file", exception);
		}
		fileMetadataRepository.deleteById(id);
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
