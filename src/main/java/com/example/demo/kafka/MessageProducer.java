package com.example.demo.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class MessageProducer {

	private static final Logger log = LoggerFactory.getLogger(MessageProducer.class);

	private final KafkaTemplate<String, String> kafkaTemplate;
	private final String topic;

	public MessageProducer(KafkaTemplate<String, String> kafkaTemplate,
			@Value("${app.kafka.topic}") String topic) {
		this.kafkaTemplate = kafkaTemplate;
		this.topic = topic;
	}

	public void send(MessageEvent event) {
		kafkaTemplate.send(topic, event.key(), event.message())
				.whenComplete((result, ex) -> {
					if (ex != null) {
						log.error("send failed: {}", event, ex);
					} else {
						log.info("sent {} -> partition={}, offset={}", event,
								result.getRecordMetadata().partition(),
								result.getRecordMetadata().offset());
					}
				});
	}
}
