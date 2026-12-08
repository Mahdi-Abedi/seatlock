# ADR-002: Database per service

- **Status:** Accepted
- **Date:** 2026-12-09
- **Deciders:** Mahdi Abedi

## Context

Each service in SeatLock owns a distinct part of the domain. Sharing a
single database would couple them at the schema level and would let one
service read another service's tables directly, defeating the purpose of
the split.

## Decision

Each service has its own PostgreSQL instance and its own credentials.
No service connects to another service's database. Cross-service data is
exchanged only through REST or Kafka events.

## Consequences

- (+) Data ownership is enforced by infrastructure, not by convention.
- (+) Each service can evolve its schema independently (Flyway per service).
- (+) Integration tests can spin up only the DB the service needs.
- (−) Three databases to operate locally (acceptable with Compose).
- (−) Cross-service joins are impossible; must be modelled as events or
  API calls.

## Follow-ups

- ADR-003: Redis as an optimization, PostgreSQL unique constraint as the
  source of truth for seat locking.
- ADR-004- Alpine base images for infrastructure