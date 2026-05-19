# event-outcome-service

Produces `event-outcomes` to Kafka via a transactional outbox.

## 1. Start infra (Kafka + Postgres + RocketMQ)

Kafka and Postgres are in this docker compose file. 
Postgres DB is used to store `event_outcomes` and `bet_settlement_outbox`.
RocketMQ is in sibling's project's compose file.

```bash
# In sibling project — starts Kafka + Postgres
cd ../event-outcome-service
docker compose up -d

# In this project — starts RocketMQ namesrv + broker + dashboard
cd ../bet-settlement-service
docker compose up -d
```

## 2. Run event-outcome-service

This service produces the `event-outcomes` Kafka topic that
so start it first:

```bash
cd ../event-outcome-service
./mvnw spring-boot:run
```

It listens on `http://localhost:8080` and exposes
`POST /api/v1/event-outcomes` for publishing outcomes:

```bash
curl -X POST http://localhost:8080/api/v1/event-outcomes \
  -H 'Content-Type: application/json' \
  -d '{"eventId":42,"eventName":"Match A","eventWinnerId":100}'
```

## 3. Run bet-settlement-service

```bash
cd ../bet-settlement-service
./mvnw spring-boot:run
```

Service listens on `http://localhost:8081`.

## 4. Endpoint

### `POST /api/v1/bets`

Place a bet that will be matched when its event outcome arrives on Kafka.

Request body:

```json
{
  "userId": 1,
  "eventId": 42,
  "eventMarketId": 7,
  "eventWinnerId": 100,
  "betAmount": 25.00
}
```

`curl` example:

```bash
curl -X POST http://localhost:8081/api/v1/bets \
  -H 'Content-Type: application/json' \
  -d '{"userId":1,"eventId":42,"eventMarketId":7,"eventWinnerId":100,"betAmount":25.00}'
```

Returns the created `Bet` row. Once an event outcome for `eventId=42` is
published to Kafka by `event-outcome-service`, this service will write a
`bet_settlement_outbox` row, mark the bet settled, and the scheduler will
publish it to the RocketMQ `bet-settlements` topic.
