# ADR-001: Three services, not a monolith

- **Status:** Accepted
- **Date:** 2026-12-08
- **Deciders:** Mahdi Abedi

## Context

The goal of SeatLock is to demonstrate correctness in a distributed
setting: saga, transactional outbox, and idempotent consumers. At the
same time, the project must stay small enough to finish and to explain
in an interview.

## Decision

Split the system into exactly three services:

1. **catalog** — owns events and seats.
2. **booking** — owns reservations, the saga, and the outbox.
3. **payment** — owns charges, callbacks, and idempotency keys.

Notification handling and any read models stay as **internal modules of
booking**, not separate services.

## Alternatives considered

- **Modular monolith.** Simpler, but would not exercise distributed
  correctness (saga, outbox) in a realistic way.
- **Five or more services.** More “microservice-looking”, but adds
  operational cost and interview surface without teaching anything new.

## Consequences

- (+) Clear service boundaries with distinct data ownership.
- (+) Booking can be reasoned about and tested in isolation.
- (+) Real distributed problems appear naturally (no distributed
  transaction).
- (−) More operational overhead than a monolith.
- (−) Requires saga + outbox + idempotency to stay correct.

## Follow-ups

- ADR-002: database-per-service (PostgreSQL for all three).
- ADR-003: Redis lock as optimization, PostgreSQL unique constraint as
  the source of truth.