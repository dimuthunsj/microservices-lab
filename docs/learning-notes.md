# Learning notes

Use this document to record findings as implementation progresses. Keep observations concrete and add a short interview explanation for each topic.

## Day log

### Day 1 — skeleton and boundaries

- **What I implemented:**
- **What I learned:**
- **Trade-offs / open questions:**
- **Interview explanation (60–90 seconds):**

## Topic notes

### Service boundaries and ownership

- **Finding:**
- **Example from this project:**
- **Interview explanation:**

### Synchronous REST communication

- **Finding:**
- **Failure modes:**
- **Interview explanation:**

### Kafka events and delivery semantics

- **Finding:**
- **Failure modes:**
- **Interview explanation:**

### Database per service

- **Finding:**
- **Trade-offs:**
- **Interview explanation:**

### Saga and compensation (future stage)

- **Finding:**
- **Interview explanation:**

## Questions to revisit

- How will order state remain consistent when a downstream call or event publication fails?
- Where should retries stop, and how will duplicate requests or messages be handled?
- Which consistency guarantees should each workflow step provide?

## Day 2 — Order-to-Inventory REST communication

- **RestClient:** Order Service calls Inventory synchronously through a configured `RestClient`. The `InventoryClient` adapter owns the HTTP request and translates downstream failures. Base URL and connection/response timeouts are configuration values.
- **DTOs:** request and response records define the Order API contract; a small Inventory response DTO models the fields needed by Order Service. Services do not share business classes.
- **Validation and error handling:** request constraints reject nonpositive product IDs and quantities with `400`. Unknown products return `404`; zero stock or insufficient quantity returns `409`; connection, timeout, and downstream server errors return `503`. A centralized controller advice returns a stable message body without exposing stack traces.
- **Service-to-service trade-off:** the client waits for Inventory, so latency and availability are coupled for order creation. Timeouts bound waiting but do not make the call asynchronous.
- **Current consistency limit:** this stage only reads availability. Two concurrent requests can both pass the check because stock is not reserved or deducted.
- **Interview explanation:** “The Order API validates the command, calls Inventory synchronously through a RestClient adapter, checks availability and quantity, then returns an accepted order response. We bound the remote call with timeouts and translate downstream errors into a stable 503 response. Stock is not reserved, so this is not yet safe against concurrent overselling.”