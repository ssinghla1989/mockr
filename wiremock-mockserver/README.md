# WireMock Mock Server (Embedded, Java 17)

A single WireMock server for mocking an orchestrator API and its downstream dependencies. Includes realistic mappings demonstrating scenarios, Handlebars templating, dynamic responses, proxying, delays, faults, and echoing. Designed for BDD and automation in lower environments.

## Tech
- Java 17 + Maven (fat JAR via Shade)
- WireMock OSS 3.x (embedded)
- Docker + Compose

## Run Locally

Build and run:
```bash
./scripts/run-local.sh
```
Environment variables:
- MOCK_PORT (default 8080)
- UPSTREAM_PROXY_BASE (optional; enables proxying)

Docker:
```bash
mvn -q -DskipTests package
docker build -t wiremock-mockserver:local .
docker compose up --build
```

Admin UI: GET http://localhost:8080/__admin/mappings

## Structure
```
src/main/resources
  mappings/
    orchestrator-api/
      get-order-status-scenario*.json
      post-order-new.json
      get-order-dynamic.json
    downstream-payments/
      post-charge-success.json
      post-charge-declined.json
      post-charge-fault.json
    downstream-shipping/
      post-shipment-delayed.json
    examples/
      get-random-user-templated.json
      get-echo-request.json
      get-fault-injection.json
  __files/
    samples/
      order-paid.json
      order-fulfilled.json
      user-profile-template.json
```

## Mappings Overview + curl

### Scenario: Order lifecycle NEW → PAID → FULFILLED
1. NEW → PAID
```bash
curl -s 'http://localhost:8080/orchestrator/orders/status?orderId=123'
```
2. PAID → FULFILLED
```bash
curl -s 'http://localhost:8080/orchestrator/orders/status?orderId=123'
```
3. FULFILLED (terminal)
```bash
curl -s 'http://localhost:8080/orchestrator/orders/status?orderId=123'
```

### Dynamic Response with templating and custom transformer
```bash
curl -s -H 'X-Scenario: A' 'http://localhost:8080/orchestrator/orders/abc-123/dynamic?foo=bar'
```

### Payments downstream
- Success
```bash
curl -s -X POST 'http://localhost:8080/payments/charge' -H 'Content-Type: application/json' -d '{"amount":100}'
```
- Declined when paymentResult=declined
```bash
curl -s -X POST 'http://localhost:8080/payments/charge?paymentResult=declined' -d '{}'
```
- Fault (EMPTY_RESPONSE) when paymentResult=fault
```bash
curl -v -X POST 'http://localhost:8080/payments/charge?paymentResult=fault' -d '{}'
```

### Shipping delay (3s)
```bash
time curl -s -X POST 'http://localhost:8080/shipping/ship' -d '{}'
```

### Echo request
```bash
curl -s 'http://localhost:8080/examples/echo?x=1' -H 'X-Test: abc' -d 'hello'
```

### Fault injection
```bash
curl -v 'http://localhost:8080/examples/fault?fault=true'
```

### Templated random user
```bash
curl -s 'http://localhost:8080/examples/random-user'
```

## Extensions
- DynamicResponseTransformer injects nowIso, uuid, echoes method/path, supports body swap via X-Scenario.
- CorrelationIdRequestFilter enforces/propagates X-Correlation-Id and logs structured JSON.

## Config
- config/application.yaml (base), application-dev.yaml, application-qa.yaml
- Override via env: MOCK_PORT, UPSTREAM_PROXY_BASE

## Recording and Export
- scripts/record-from-upstream.sh sets UPSTREAM_PROXY_BASE and runs server
- scripts/export-recordings.sh [dir] copies mappings and __files

## CI
- GitHub Actions builds Maven JAR and Docker image

## License
MIT


