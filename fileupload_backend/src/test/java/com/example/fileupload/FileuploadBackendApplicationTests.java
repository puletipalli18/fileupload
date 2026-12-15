package com.example.fileupload;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import com.example.fileupload.messaging.FileUploadedEvent;
import com.example.fileupload.messaging.FileUploadedEventPublisher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
		"fileupload.storage.provider=local",
		"fileupload.storage.location=target/test-upload-storage",
		"spring.kafka.listener.auto-startup=false"
})
@AutoConfigureMockMvc
class FileuploadBackendApplicationTests {

	private static final byte[] UPLOAD_CONTENTS = "layered-upload-test".getBytes(StandardCharsets.UTF_8);
	private static final Path STORAGE_DIRECTORY = Path.of("target/test-upload-storage");

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private FileUploadedEventPublisher fileUploadedEventPublisher;

	@Test
	void contextLoads() {
	}

	@Test
	void servesOpenApiSpecification() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.openapi").exists())
				.andExpect(jsonPath("$.paths['/api/files'].post").exists())
				.andExpect(jsonPath("$.paths['/api/files'].get").exists())
				.andExpect(jsonPath("$.paths['/api/files/{id}'].get").exists())
				.andExpect(jsonPath("$.paths['/api/files/{id}/download'].get").exists())
				.andExpect(jsonPath("$.paths['/api/files/{id}'].delete").exists());
	}

	@Test
	void uploadsAndPersistsFile() throws Exception {
		MockMultipartFile upload = new MockMultipartFile("file", "hello.txt", "text/plain", UPLOAD_CONTENTS);

		MvcResult uploadResult = mockMvc.perform(multipart("/api/files").file(upload))
				.andExpect(status().isCreated())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.id").isNotEmpty())
				.andExpect(jsonPath("$.filename").value("hello.txt"))
				.andExpect(jsonPath("$.contentType").value("text/plain"))
				.andExpect(jsonPath("$.size").value(UPLOAD_CONTENTS.length))
				.andExpect(jsonPath("$.uploadedAt").isNotEmpty())
				.andReturn();

		UUID id = idFromLocation(uploadResult);
		org.mockito.ArgumentCaptor<FileUploadedEvent> eventCaptor =
				org.mockito.ArgumentCaptor.forClass(FileUploadedEvent.class);
		verify(fileUploadedEventPublisher).publish(eventCaptor.capture());
		assertThat(eventCaptor.getValue().id()).isEqualTo(id);
		assertThat(eventCaptor.getValue().filename()).isEqualTo("hello.txt");
		assertThat(eventCaptor.getValue().contentType()).isEqualTo("text/plain");
		assertThat(eventCaptor.getValue().size()).isEqualTo(UPLOAD_CONTENTS.length);
		assertThat(eventCaptor.getValue().uploadedAt()).isNotNull();

		Path storedFile = STORAGE_DIRECTORY.resolve(id.toString());
		assertThat(Files.readAllBytes(storedFile)).isEqualTo(UPLOAD_CONTENTS);

		mockMvc.perform(get("/api/files/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id.toString()))
				.andExpect(jsonPath("$.filename").value("hello.txt"));
		mockMvc.perform(get("/api/files"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id").value(org.hamcrest.Matchers.hasItem(id.toString())))
				.andExpect(jsonPath("$[?(@.id == '" + id + "')].filename").value(org.hamcrest.Matchers.contains("hello.txt")));

		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
						.delete("/api/files/{id}", id))
				.andExpect(status().isNoContent());
		assertThat(Files.exists(storedFile)).isFalse();
	}

	@Test
	void downloadsAndPermanentlyDeletesUploadedFile() throws Exception {
		UUID id = upload("download-delete.txt");
		Path storedFile = STORAGE_DIRECTORY.resolve(id.toString());

		mockMvc.perform(get("/api/files/{id}/download", id))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM))
				.andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
						org.hamcrest.Matchers.containsString("download-delete.txt")))
				.andExpect(content().bytes(UPLOAD_CONTENTS));

		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
						.delete("/api/files/{id}", id))
				.andExpect(status().isNoContent());

		assertThat(Files.exists(storedFile)).isFalse();
		mockMvc.perform(get("/api/files/{id}/download", id))
				.andExpect(status().isNotFound());
		mockMvc.perform(get("/api/files"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id").value(org.hamcrest.Matchers.not(
						org.hamcrest.Matchers.hasItem(id.toString()))));
	}

	@Test
	void returnsNotFoundForUnknownFile() throws Exception {
		UUID unknownId = UUID.randomUUID();

		mockMvc.perform(get("/api/files/{id}/download", unknownId))
				.andExpect(status().isNotFound());
		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
						.delete("/api/files/{id}", unknownId))
				.andExpect(status().isNotFound());
	}

	@Test
	void rejectsEmptyUpload() throws Exception {
		MockMultipartFile upload = new MockMultipartFile("file", "empty.txt", "text/plain", new byte[0]);

		mockMvc.perform(multipart("/api/files").file(upload))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("A non-empty file is required"));
	}

	private UUID upload(String filename) throws Exception {
		MockMultipartFile upload = new MockMultipartFile("file", filename, "text/plain", UPLOAD_CONTENTS);
		MvcResult result = mockMvc.perform(multipart("/api/files").file(upload))
				.andExpect(status().isCreated())
				.andReturn();
		return idFromLocation(result);
	}

	private UUID idFromLocation(MvcResult result) {
		String location = result.getResponse().getHeader(HttpHeaders.LOCATION);
		assertThat(location).isNotNull();
		return UUID.fromString(location.substring(location.lastIndexOf('/') + 1));
	}
}
