package com.example.fileupload.messaging;

import com.example.fileupload.service.FileStorageException;
import java.util.concurrent.CompletionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class FileUploadedEventPublisher {

	private final KafkaTemplate<String, FileUploadedEvent> kafkaTemplate;
	private final String topic;

	public FileUploadedEventPublisher(
			KafkaTemplate<String, FileUploadedEvent> kafkaTemplate,
			@Value("${fileupload.kafka.uploaded-topic}") String topic) {
		this.kafkaTemplate = kafkaTemplate;
		this.topic = topic;
	}

	public void publish(FileUploadedEvent event) {
		try {
			kafkaTemplate.send(topic, event.id().toString(), event).join();
		} catch (CompletionException exception) {
			Throwable cause = exception.getCause() == null ? exception : exception.getCause();
			throw new FileStorageException("Unable to publish file upload event", cause);
		}
	}
}
