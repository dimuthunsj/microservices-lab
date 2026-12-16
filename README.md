# UAE Microservices Interview Lab

A seven-day learning project for building a realistic e-commerce order management system with Java 21, Spring Boot, Spring Cloud Gateway, PostgreSQL, Kafka, and Docker Compose.

## Implemented so far

- **Inventory Service:** `GET /api/v1/inventory/{productId}` on port 8082 returns in-memory availability for products 101–103.
- **Order Service:** `POST /api/v1/orders` on port 8081 checks Inventory Service synchronously using Spring `RestClient` and accepts orders when the requested quantity is available.

Order data remains in memory. Orders do not reserve or deduct stock. Payment, Kafka, database persistence, and Saga behavior are not implemented.

## Prerequisites

- JDK 21
- Maven 3.9+
- Docker with Docker Compose

## Build

From the repository root:

```shell
mvn validate
mvn compile
mvn -pl order-service -am clean verify
```

Run the services in separate terminal windows from the project root:

```shell
mvn -pl inventory-service spring-boot:run
mvn -pl order-service spring-boot:run
```

The other application modules can be started by replacing the module name. Each module has its own main class and can be packaged with `mvn -pl <module> package`.

## Order API

Create an order with `POST http://localhost:8081/api/v1/orders` and JSON such as:

```json
{"productId":101,"quantity":2}
```

Set `INVENTORY_SERVICE_BASE_URL` to override the Inventory Service URL (default `http://localhost:8082`). Order Service uses a 1 second connection timeout and 2 second response timeout. Start Inventory Service before Order Service to exercise the complete request flow. This is an availability check only; inventory is not reserved or deducted. Example request:

```shell
curl -i -X POST http://localhost:8081/api/v1/orders -H "Content-Type: application/json" -d '{"productId":101,"quantity":2}'
```

## Local infrastructure

Set `POSTGRES_USER` and `POSTGRES_PASSWORD` in the environment, then run `docker compose -f infrastructure/docker-compose.yml up -d`. PostgreSQL databases are created for each business service. Kafka uses KRaft mode for a compact local setup. Infrastructure is not required to compile or start the application shells.

See [docs/architecture.md](docs/architecture.md), [docs/architecture-decisions.md](docs/architecture-decisions.md), and [docs/learning-notes.md](docs/learning-notes.md).