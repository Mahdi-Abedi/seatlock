# ADR-006: Payment mock as the failure-injection point

- **Status:** Accepted
- **Date:** 2026-12-11
- **Deciders:** Mahdi Abedi

## Context

Real payment gateways are slow, unreliable, and sometimes return
duplicate success callbacks. To exercise the saga, outbox, and
idempotency machinery in the rest of the system, we need a controllable
source of failures.

## Decision

`payment-service` is intentionally a mock with an explicit
`simulatedOutcome` field (SUCCESS | FAILURE) in the charge request.
It also enforces an idempotency key with a unique constraint, and
returns HTTP 200 on replay (instead of 201).

## Consequences

- (+) Deterministic tests for failure paths (no flaky external gateway).
- (+) Behaviour matches a real gateway for the properties we care about
  (idempotency, eventual callback in Day 11).
- (−) `simulatedOutcome` is not a real API contract; it must never leak
  to production. Documented in the README.
- (−) Timeout simulation is not modeled here; it will be exercised via
  Resilience4j in the caller (Day 12).

## Follow-ups

- Day 11: callback from payment to booking on SUCCEEDED.
- Day 12: circuit breaker + timeout on the booking → payment call.