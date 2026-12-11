package com.example.fileupload.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

@Repository
public class LocalFileStorageRepository implements FileStorageRepository {

	private final Path storageDirectory;

	public LocalFileStorageRepository(@Value("${fileupload.storage.location:uploads}") String storageLocation) {
		this.storageDirectory = Path.of(storageLocation).toAbsolutePath().normalize();
	}

	@Override
	public void save(UUID id, byte[] contents) throws IOException {
		Path destination = storageDirectory.resolve(id.toString()).normalize();
		Files.createDirectories(storageDirectory);
		Files.write(destination, contents, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
	}
}
