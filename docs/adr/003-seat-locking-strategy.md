# ADR-003: Seat locking — Redis as optimization, PostgreSQL as source of truth

- **Status:** Accepted
- **Date:** 2026-12-10
- **Deciders:** Mahdi Abedi

## Context

The core invariant of SeatLock is that a seat must never be sold twice.
We need a mechanism that is both fast (to absorb bursts of concurrent
requests) and reliable (to survive Redis loss, crashes, and split-brain).

## Decision

Use two layers:

1. **PostgreSQL partial unique index** on `(event_id, seat_id)` where
   `status IN ('PENDING_PAYMENT','CONFIRMED')` — the source of truth.
2. **Redis `SET NX EX`** lock with a TTL matching the booking hold — an
   optimization that rejects duplicates before they hit the database.

The reserve flow:

1. Try to acquire Redis lock `seat:{eventId}:{seatId}` with TTL 10m.
2. If lock fails → `409 Conflict` (fast path, no DB hit).
3. If lock succeeds → `INSERT` booking in PostgreSQL.
4. If `INSERT` violates the partial unique index → release Redis lock
   and return `409` (DB overruled Redis).
5. If `INSERT` succeeds → hold Redis lock until confirm or expire.

## Alternatives considered

- **Redis only.** Fast, but Redis loss or split-brain can allow a
  double sale. Not acceptable for the core invariant.
- **PostgreSQL only.** Reliable, but every concurrent request hits the
  DB. Acceptable for low traffic; not for bursts.

## Consequences

- (+) Correctness is guaranteed by the database, regardless of Redis
  state.
- (+) Under normal load, most duplicates are rejected without touching
  the DB.
- (−) Two systems to reason about; a failure in either needs handling.
- (−) The Redis lock is best-effort; it may be held while no booking
  exists (self-heals on TTL expiry).

## Follow-ups

- Idempotency enforcement on the reserve endpoint and on Kafka
  consumers (candidate for ADR-004).
- The expiry job must release Redis locks when a booking expires.