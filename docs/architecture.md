# System architecture

## Overview

The system is a set of independently executable Spring Boot applications. The API Gateway is the client-facing entry point. Order Service coordinates the initial synchronous order workflow. Inventory and Payment own their respective business capabilities and data. Notification consumes order events asynchronously.

```text
Client -> API Gateway -> Order Service --REST--> Inventory Service
                                    |--REST--> Payment Service
                                    |--Kafka events--> Notification Service
```

Service discovery is intentionally omitted initially. In Compose, services communicate by service name; local applications can use localhost configuration as integrations are added.

## Responsibilities

- **API Gateway:** central entry point, routing, and later cross-cutting edge concerns.
- **Order Service:** order creation and lifecycle; initially coordinates downstream calls.
- **Inventory Service:** stock and reservation lifecycle.
- **Payment Service:** simulated payment processing.
- **Notification Service:** consumes order-related events and simulates notification delivery.

## Communication

REST is used for synchronous requests where the caller needs an immediate result, including Order Service calls to Inventory and Payment. Kafka carries order-related events to interested consumers, beginning with Notification Service. Events reduce direct coupling for downstream reactions; delivery and duplicate handling will be designed in later stages.

## Data ownership

Each business service owns its data and schema. Local Compose provisions one PostgreSQL server with separate `orders_db`, `inventory_db`, and `payments_db` databases. No service reads or writes another service's database. Notification can begin without a database; its persistence needs will be decided when implemented.

## Example order workflow

1. A client sends an order request through the Gateway.
2. The Gateway routes it to Order Service.
3. Order Service checks product availability over REST. Inventory reservation is planned for a later stage.
4. Order Service requests payment processing over REST.
5. Order Service records the resulting lifecycle state and publishes an order event to Kafka.
6. Notification Service consumes the event and simulates a customer notification.

At Day 2, only the synchronous availability check and in-memory order acceptance are implemented. Payment, inventory reservation, event publication, and persistence remain future work.

## Planned failure scenarios

- Inventory is unavailable or the requested stock cannot be reserved.
- Payment is declined or the payment service times out.
- A downstream REST call fails after another step has succeeded.
- Kafka is unavailable, or event delivery is delayed or repeated.
- Notification processing fails and needs retry or dead-letter handling.
- The client retries order creation and duplicate requests need safe handling.

Saga orchestration, compensation, idempotency, retries, and outbox/event consistency are future implementation topics.

## Implemented Day 2 Order-to-Inventory call

For `POST /api/v1/orders`, Order Service validates positive product and quantity values, then calls Inventory Service `GET /api/v1/inventory/{productId}` through Spring `RestClient`. The URL comes from `clients.inventory.base-url`, overridable with `INVENTORY_SERVICE_BASE_URL`; connection and response timeouts are configured as 1 and 2 seconds. A known product with sufficient stock receives `201 Created` and `ACCEPTED`. Unknown products map to `404`, unavailable or insufficient stock to `409`, and downstream transport or server errors to `503`. This flow checks availability only: it does not reserve stock. Order IDs and data are process-local and in memory.