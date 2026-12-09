# ADR-005: Idempotency on the reserve endpoint

- **Status:** Accepted
- **Date:** 2026-12-10
- **Deciders:** Mahdi Abedi

## Context

Clients retry on network timeout or double-click. Without idempotency,
a retry could create a duplicate booking, or confuse the user with a
409 for what was actually a success.

## Decision

Require an `idempotencyKey` on every reserve request.

1. Unique index on `bookings.idempotency_key`.
2. Fast path: if a booking exists for the key, return it with HTTP 200.
3. On unique violation during insert, re-check by key; if found, return it.
4. New creations return HTTP 201.

## Consequences

- (+) Retries are safe and distinguishable from new creations (200 vs 201).
- (+) Works together with the seat lock (ADR-003): lock handles cross-key
  races; idempotency key handles same-key retries.
- (−) Client must generate the key (UUID recommended).
- (−) Reusing a key with different params returns the original result;
  this is a known limitation, documented for the API contract.