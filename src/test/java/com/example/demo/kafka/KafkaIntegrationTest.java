package com.example.demo.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** 내장(Embedded) Kafka 브로커로 producer -> topic -> consumer 흐름을 검증한다. Docker 불필요. */
@SpringBootTest(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
@EmbeddedKafka(partitions = 1, topics = "demo-messages")
@AutoConfigureMockMvc
@DirtiesContext
class KafkaIntegrationTest {

	@Autowired
	private MessageProducer producer;

	@Autowired
	private MessageConsumer consumer;

	@Autowired
	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		consumer.clear();
	}

	@Test
	void producerSendsAndConsumerReceives() {
		producer.send(new MessageEvent("k1", "hello kafka"));

		await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
				assertThat(consumer.getReceived())
						.containsExactly(new MessageEvent("k1", "hello kafka")));
	}

	@Test
	void restApiPublishesAndReceivedMessagesAreQueryable() throws Exception {
		mockMvc.perform(post("/api/kafka/messages")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"key\":\"k2\",\"message\":\"via rest\"}"))
				.andExpect(status().isAccepted());

		await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
				mockMvc.perform(get("/api/kafka/messages"))
						.andExpect(status().isOk())
						.andExpect(jsonPath("$[0].key", is("k2")))
						.andExpect(jsonPath("$[0].message", is("via rest"))));
	}

	@Test
	void blankMessageIsRejected() throws Exception {
		mockMvc.perform(post("/api/kafka/messages")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"key\":\"k3\",\"message\":\"\"}"))
				.andExpect(status().isBadRequest());
	}
}
