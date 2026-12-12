# ADR-007: Payment notifies Booking via synchronous HTTP callback

- **Status:** Accepted
- **Date:** 2026-12-12
- **Deciders:** Mahdi Abedi

## Context

After a charge completes, the booking must learn the outcome to move
out of `PENDING_PAYMENT`. Options: synchronous callback (payment →
booking), booking pulling payment status, or async events (Kafka).

## Decision

Payment sends a synchronous HTTP callback to booking after each new
charge (confirm on SUCCESS, cancel on FAILURE). Callback is fired
**after** the payment transaction commits (never inside it).

Booking endpoints are idempotent: re-delivered callbacks return 200.

## Known gap (accepted for now)

If the callback fails (booking down, network), the payment stays
SUCCEEDED but the booking remains PENDING_PAYMENT until the expiry job
fires. This produces a "paid but expired" inconsistency that must be
reconciled manually or by the future Outbox-based flow.

## Follow-ups

- Day 12: add Resilience4j (timeout, retry, circuit breaker) around the
  callback so transient failures are absorbed.
- Day 14: replace the fire-and-forget callback with the transactional
  outbox pattern and Kafka, eliminating the gap.
- Webhook signature: real-world callbacks must be signed. Deferred.