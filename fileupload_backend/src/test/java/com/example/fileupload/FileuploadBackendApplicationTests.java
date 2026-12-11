package com.example.fileupload;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "fileupload.storage.location=target/test-upload-storage")
@AutoConfigureMockMvc
class FileuploadBackendApplicationTests {

	private static final byte[] UPLOAD_CONTENTS = "layered-upload-test".getBytes(StandardCharsets.UTF_8);
	private static final Path STORAGE_DIRECTORY = Path.of("target/test-upload-storage");

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void servesOpenApiSpecification() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.openapi").exists())
				.andExpect(jsonPath("$.paths['/api/files'].post").exists());
	}

	@Test
	void uploadsAndPersistsFile() throws Exception {
		MockMultipartFile upload = new MockMultipartFile("file", "hello.txt", "text/plain", UPLOAD_CONTENTS);

		mockMvc.perform(multipart("/api/files").file(upload))
				.andExpect(status().isCreated())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.id").isNotEmpty())
				.andExpect(jsonPath("$.filename").value("hello.txt"))
				.andExpect(jsonPath("$.contentType").value("text/plain"))
				.andExpect(jsonPath("$.size").value(UPLOAD_CONTENTS.length));

		List<Path> storedFiles;
		try (var files = Files.list(STORAGE_DIRECTORY)) {
			storedFiles = files.toList();
		}
		Path matchingFile = null;
		for (Path storedFile : storedFiles) {
			if (Arrays.equals(Files.readAllBytes(storedFile), UPLOAD_CONTENTS)) {
				matchingFile = storedFile;
				break;
			}
		}
		assertThat(matchingFile).isNotNull();
		assertThat(Files.readAllBytes(matchingFile)).isEqualTo(UPLOAD_CONTENTS);
		Files.deleteIfExists(matchingFile);
	}

	@Test
	void rejectsEmptyUpload() throws Exception {
		MockMultipartFile upload = new MockMultipartFile("file", "empty.txt", "text/plain", new byte[0]);

		mockMvc.perform(multipart("/api/files").file(upload))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("A non-empty file is required"));
	}
}
