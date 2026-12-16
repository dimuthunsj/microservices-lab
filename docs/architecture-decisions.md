# Architecture decisions

## Day 1 decisions

| Decision | Reason | Alternatives considered |
|---|---|---|
| Maven multi-module repository | One place to learn and build all services while preserving module boundaries | Separate repositories would add setup overhead at this stage |
| One Spring Boot app per module | Keeps each service independently executable and deployable | A single application with packages would not demonstrate service boundaries |
| Spring Boot 3.5.16 and Spring Cloud 2025.0.3 | Compatible release train pairing for this Java 21 baseline | Spring Boot 3.4 is an older release line |
| Spring Cloud Gateway for the edge | Established Spring integration for routing | Hand-written routing in a business service would mix responsibilities |
| REST for immediate service responses | Suitable for synchronous reservation and payment decisions | Kafka request/reply adds complexity where immediate coordination is needed |
| Kafka for order events | Supports asynchronous notification and future consumers | Direct notification REST calls couple order completion to delivery |
| Database per business service | Preserves ownership and allows independent schema evolution | Shared database/schema increases coupling |
| One local PostgreSQL server, separate databases | Lowers local setup cost while retaining logical ownership | One database server/container per service adds unnecessary Day 1 infrastructure |
| Compose service-name networking; no Eureka | Compose DNS is sufficient for a fixed local topology | Service registry is useful for dynamic environments but premature here |
| Order Service coordinates initially | Makes the early workflow easy to trace; Saga learning follows later | Choreography would distribute workflow decisions before fundamentals are in place |
| No shared business module | Avoids coupling service models and ownership through shared domain code | Shared domain libraries can impose coordinated versioning and deployment |

## Revisit later

Revisit workflow coordination, persistence boundaries, outbox pattern, idempotency, authentication, observability, resilience policies, and production deployment after the basic flow is implemented and measured.
