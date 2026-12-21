package com.example.demo.kafka;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/kafka")
public class KafkaController {

	private final MessageProducer producer;
	private final MessageConsumer consumer;

	public KafkaController(MessageProducer producer, MessageConsumer consumer) {
		this.producer = producer;
		this.consumer = consumer;
	}

	/** 메시지를 Kafka 토픽으로 발행 */
	@PostMapping("/messages")
	@ResponseStatus(HttpStatus.ACCEPTED)
	public void publish(@Valid @RequestBody MessageEvent event) {
		producer.send(event);
	}

	/** 컨슈머가 지금까지 수신한 메시지 조회 */
	@GetMapping("/messages")
	public List<MessageEvent> received() {
		return consumer.getReceived();
	}
}
