# Scope & Non-Goals

## Services
| Service     | Responsibility                              | Datastore  |
|-------------|---------------------------------------------|------------|
| catalog     | events & seats (read)                       | PostgreSQL |
| booking     | reservations, saga, outbox, expiry          | PostgreSQL |
| payment     | mock charge, callbacks, idempotency         | PostgreSQL |

## Technology decisions

- Java 25 (LTS), Spring Boot 4.2.x
- Maven (multi-module monorepo)
- PostgreSQL (database-per-service)
- Redis (seat lock with TTL — optimization, not source of truth)
- Kafka (KRaft mode) for inter-service events
- Flyway for schema migrations
- Testcontainers for integration tests
- Resilience4j for circuit breaking and retries

## Non-goals
- No UI.
- No Kubernetes.
- No more than three services — every extra service must justify itself.

## Definition of Done

- [ ] Concurrent reservation test passes in CI (exactly one winner).
- [ ] Duplicate payment callback yields exactly one confirmed booking.
- [ ] With payment service down, booking converges to a consistent state once payment returns.
- [ ] Each architectural decision has an ADR.
- [ ] README explains the *why*, not only the *what*.
- [ ] Git history is incremental and meaningful.