package com.example.demo.kafka;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class MessageConsumer {

	private static final Logger log = LoggerFactory.getLogger(MessageConsumer.class);

	private final List<MessageEvent> received = new CopyOnWriteArrayList<>();

	@KafkaListener(topics = "${app.kafka.topic}")
	public void consume(org.apache.kafka.clients.consumer.ConsumerRecord<String, String> record) {
		log.info("received key={}, value={}", record.key(), record.value());
		received.add(new MessageEvent(record.key(), record.value()));
	}

	public List<MessageEvent> getReceived() {
		return List.copyOf(received);
	}

	public void clear() {
		received.clear();
	}
}
