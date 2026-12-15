package com.example.fileupload.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(
		name = "fileupload.storage.provider",
		havingValue = "local",
		matchIfMissing = true)
public class LocalFileStorageRepository implements FileStorageRepository {

	private final Path storageDirectory;

	public LocalFileStorageRepository(@Value("${fileupload.storage.location:uploads}") String storageLocation) {
		this.storageDirectory = Path.of(storageLocation).toAbsolutePath().normalize();
	}

	@Override
	public void save(UUID id, byte[] contents) throws IOException {
		Files.createDirectories(storageDirectory);
		Files.write(pathFor(id), contents, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
	}

	@Override
	public byte[] load(UUID id) throws IOException {
		return Files.readAllBytes(pathFor(id));
	}

	@Override
	public void delete(UUID id) throws IOException {
		Files.deleteIfExists(pathFor(id));
	}

	private Path pathFor(UUID id) {
		return storageDirectory.resolve(id.toString()).normalize();
	}
}
