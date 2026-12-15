package com.example.fileupload.repository;

import com.azure.core.exception.AzureException;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import java.io.IOException;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
@ConditionalOnProperty(
		name = "fileupload.storage.provider",
		havingValue = "azure")
public class AzureBlobFileStorageRepository implements FileStorageRepository {

	private final BlobContainerClient containerClient;

	public AzureBlobFileStorageRepository(
			@Value("${fileupload.storage.azure.connection-string}") String connectionString,
			@Value("${fileupload.storage.azure.container:file-upload}") String containerName) {
		if (!StringUtils.hasText(connectionString)) {
			throw new IllegalStateException(
					"AZURE_STORAGE_CONNECTION_STRING must be configured when fileupload.storage.provider=azure");
		}

		this.containerClient = new BlobServiceClientBuilder()
				.connectionString(connectionString)
				.buildClient()
				.getBlobContainerClient(containerName);
		containerClient.createIfNotExists();
	}

	@Override
	public void save(UUID id, byte[] contents) throws IOException {
		try {
			containerClient.getBlobClient(id.toString()).upload(
					com.azure.core.util.BinaryData.fromBytes(contents),
					true);
		} catch (AzureException exception) {
			throw new IOException("Unable to store file in Azure Blob Storage", exception);
		}
	}

	@Override
	public byte[] load(UUID id) throws IOException {
		try {
			return containerClient.getBlobClient(id.toString()).downloadContent().toBytes();
		} catch (AzureException exception) {
			throw new IOException("Unable to read file from Azure Blob Storage", exception);
		}
	}

	@Override
	public void delete(UUID id) throws IOException {
		try {
			containerClient.getBlobClient(id.toString()).deleteIfExists();
		} catch (AzureException exception) {
			throw new IOException("Unable to delete file from Azure Blob Storage", exception);
		}
	}
}
