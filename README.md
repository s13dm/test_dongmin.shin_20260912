# test_dongmin.shin_20260912

Test repository.

## Kafka 예제 (Spring Boot + Java)

- `POST /api/kafka/messages` `{"key":"k","message":"m"}` → 토픽(`demo-messages`)으로 발행
- `GET  /api/kafka/messages` → 컨슈머가 수신한 메시지 조회
- 로컬 실행: `docker compose up -d` 후 `./gradlew bootRun`
- 테스트: `./gradlew test` (EmbeddedKafka 사용, Docker 불필요)
