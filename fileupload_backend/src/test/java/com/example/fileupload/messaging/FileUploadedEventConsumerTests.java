package com.example.fileupload.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

class FileUploadedEventConsumerTests {

	@Test
	void sendsEmailWithUploadedFileDetails() {
		JavaMailSender mailSender = mock(JavaMailSender.class);
		FileUploadedEventConsumer consumer =
				new FileUploadedEventConsumer(mailSender, "sender@gmail.com", "recipient@gmail.com");
		FileUploadedEvent event = new FileUploadedEvent(
				UUID.fromString("11111111-2222-3333-4444-555555555555"),
				"report.pdf",
				"application/pdf",
				2048,
				Instant.parse("2026-12-15T00:00:00Z"));

		consumer.onFileUploaded(event);

		org.mockito.ArgumentCaptor<SimpleMailMessage> messageCaptor =
				org.mockito.ArgumentCaptor.forClass(SimpleMailMessage.class);
		verify(mailSender).send(messageCaptor.capture());
		SimpleMailMessage message = messageCaptor.getValue();
		assertThat(message.getFrom()).isEqualTo("sender@gmail.com");
		assertThat(message.getTo()).containsExactly("recipient@gmail.com");
		assertThat(message.getSubject()).isEqualTo("File upload notification");
		assertThat(message.getText()).contains("report.pdf", "application/pdf", "2048 bytes");
	}

	@Test
	void rejectsMissingRecipientConfiguration() {
		JavaMailSender mailSender = mock(JavaMailSender.class);
		FileUploadedEventConsumer consumer = new FileUploadedEventConsumer(mailSender, "sender@gmail.com", "");
		FileUploadedEvent event = new FileUploadedEvent(
				UUID.randomUUID(), "report.pdf", "application/pdf", 2048, Instant.now());

		org.assertj.core.api.Assertions.assertThatThrownBy(() -> consumer.onFileUploaded(event))
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("FILE_UPLOAD_NOTIFICATION_TO");
		org.mockito.Mockito.verifyNoInteractions(mailSender);
	}
}
