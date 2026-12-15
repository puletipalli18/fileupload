package com.example.fileupload.messaging;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.fileupload.service.FileStorageException;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

class FileUploadedEventPublisherTests {

	private static final String TOPIC = "file-uploaded";
	private static final UUID FILE_ID = UUID.randomUUID();

	private KafkaTemplate<String, FileUploadedEvent> kafkaTemplate;
	private FileUploadedEventPublisher publisher;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() {
		kafkaTemplate = mock(KafkaTemplate.class);
		publisher = new FileUploadedEventPublisher(kafkaTemplate, TOPIC);
	}

	@Test
	void publishesEventUsingFileIdAsMessageKey() {
		FileUploadedEvent event = new FileUploadedEvent(
				FILE_ID, "example.txt", "text/plain", 10, Instant.parse("2026-12-15T00:00:00Z"));
		when(kafkaTemplate.send(TOPIC, FILE_ID.toString(), event))
				.thenReturn(CompletableFuture.completedFuture(null));

		publisher.publish(event);

		verify(kafkaTemplate).send(TOPIC, FILE_ID.toString(), event);
	}

	@Test
	void reportsBrokerFailure() {
		FileUploadedEvent event = new FileUploadedEvent(
				FILE_ID, "example.txt", "text/plain", 10, Instant.parse("2026-12-15T00:00:00Z"));
		CompletableFuture<SendResult<String, FileUploadedEvent>> failedSend = new CompletableFuture<>();
		RuntimeException brokerFailure = new RuntimeException("broker unavailable");
		failedSend.completeExceptionally(brokerFailure);
		when(kafkaTemplate.send(TOPIC, FILE_ID.toString(), event)).thenReturn(failedSend);

		assertThatThrownBy(() -> publisher.publish(event))
				.isInstanceOf(FileStorageException.class)
				.hasMessage("Unable to publish file upload event")
				.hasCause(brokerFailure);
	}
}
