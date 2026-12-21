# Kafka 테스트 정리

## 개요

- 대상 클래스: `src/test/java/com/example/demo/kafka/KafkaIntegrationTest.java`
- 방식: `@EmbeddedKafka`로 내장 브로커를 띄워 **producer → topic(`demo-messages`) → consumer** 흐름을 검증합니다. Docker가 필요 없습니다.
- 실행: `./gradlew test`
- 결과: 3개 테스트 모두 성공 (기존 `PostControllerTest` 2개 포함 총 5개 성공)

## 테스트 구성

```java
@SpringBootTest(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
@EmbeddedKafka(partitions = 1, topics = "demo-messages")
@AutoConfigureMockMvc
@DirtiesContext
class KafkaIntegrationTest { ... }
```

| 어노테이션 | 역할 |
|---|---|
| `@EmbeddedKafka` | 테스트용 Kafka 브로커를 JVM 안에서 기동 (파티션 1개, 토픽 `demo-messages`) |
| `properties = ...embedded.kafka.brokers` | 앱의 `bootstrap-servers`를 내장 브로커 주소로 덮어씀 |
| `@AutoConfigureMockMvc` | REST 엔드포인트를 MockMvc로 호출 |
| `@DirtiesContext` | 테스트 후 컨텍스트를 폐기해 브로커/컨슈머를 정리 |

각 테스트 전에 `consumer.clear()`로 수신 목록을 비웁니다.

## 테스트 케이스

### 1. `producerSendsAndConsumerReceives`
- `MessageProducer.send()`로 `("k1", "hello kafka")` 발행
- Awaitility로 최대 10초 대기하며 `MessageConsumer.getReceived()`에 같은 메시지가 도착했는지 검증
- 확인 대상: 프로듀서 → 브로커 → `@KafkaListener` 컨슈머 전달

### 2. `restApiPublishesAndReceivedMessagesAreQueryable`
- `POST /api/kafka/messages` 로 `{"key":"k2","message":"via rest"}` 요청 → **202 Accepted**
- 최대 10초 대기하며 `GET /api/kafka/messages` 가 `$[0].key == "k2"`, `$[0].message == "via rest"` 를 반환하는지 검증
- 확인 대상: REST → 발행 → 수신 → 조회 전체 흐름

### 3. `blankMessageIsRejected`
- `message`가 빈 문자열인 요청을 보내면 **400 Bad Request**
- 확인 대상: `@NotBlank` 검증 (Kafka로 발행되지 않음)

## 비동기 검증 방식

Kafka 전달은 비동기이므로 단순 assert 대신 Awaitility를 사용합니다.

```java
await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
        assertThat(consumer.getReceived())
                .containsExactly(new MessageEvent("k1", "hello kafka")));
```

## 관련 코드

| 파일 | 설명 |
|---|---|
| `MessageProducer` | `KafkaTemplate`으로 토픽에 발행 |
| `MessageConsumer` | `@KafkaListener`로 수신해 메모리 리스트에 저장 |
| `KafkaController` | `POST/GET /api/kafka/messages` |
| `MessageEvent` | `key`, `message` 레코드 (`@NotBlank`) |
| `KafkaTopicConfig` | `demo-messages` 토픽 생성 |
