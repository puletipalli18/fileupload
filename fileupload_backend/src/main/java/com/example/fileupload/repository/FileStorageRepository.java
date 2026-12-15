package com.example.fileupload.repository;

import java.io.IOException;
import java.util.UUID;

public interface FileStorageRepository {

	void save(UUID id, byte[] contents) throws IOException;

	byte[] load(UUID id) throws IOException;

	void delete(UUID id) throws IOException;
}
