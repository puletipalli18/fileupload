package com.example.fileupload.messaging;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class FileUploadedEventConsumer {

	private final JavaMailSender mailSender;
	private final String fromAddress;
	private final String toAddress;

	public FileUploadedEventConsumer(
			JavaMailSender mailSender,
			@Value("${fileupload.notification.email.from:}") String fromAddress,
			@Value("${fileupload.notification.email.to:}") String toAddress) {
		this.mailSender = mailSender;
		this.fromAddress = fromAddress;
		this.toAddress = toAddress;
	}

	@KafkaListener(
			topics = "${fileupload.kafka.uploaded-topic}",
			groupId = "${spring.kafka.consumer.group-id}")
	public void onFileUploaded(FileUploadedEvent event) {
		if (!StringUtils.hasText(fromAddress)) {
			throw new IllegalStateException("GMAIL_USERNAME must be configured to send upload notifications");
		}
		if (!StringUtils.hasText(toAddress)) {
			throw new IllegalStateException(
					"FILE_UPLOAD_NOTIFICATION_TO must be configured to send upload notifications");
		}

		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(fromAddress);
		message.setTo(toAddress);
		message.setSubject("File upload notification");
		message.setText(String.format(
				"A file was uploaded successfully.%n%nFile ID: %s%nFilename: %s%nContent type: %s%n"
						+ "Size: %d bytes%nUploaded at: %s",
				event.id(),
				event.filename(),
				event.contentType(),
				event.size(),
				event.uploadedAt()));
		mailSender.send(message);
	}
}
