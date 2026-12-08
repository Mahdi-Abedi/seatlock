# Problem Statement

## The domain

SeatLock is a ticket-booking system in which multiple users compete for
the same seat at the same time.

## The core invariant (the one rule that must never break)

A seat must never be sold twice — not under concurrent requests, not
when the network fails, and not when payment callbacks are retried.

## What makes this hard

1. **Concurrency.** N simultaneous requests may target the same seat.
   The system must allow exactly one to win.
2. **Time-bound holds.** A reserved seat is held for 10 minutes. If
   payment does not complete, the seat must be released automatically.
3. **Payment unreliability.** The payment service may be slow, down, or
   deliver the same success callback multiple times.
4. **Event delivery.** Without a reliable outbox, events may be lost or
   delivered more than once. Consumers must be idempotent.
5. **Distributed consistency.** Booking spans multiple services, so
   there is no single ACID transaction. We need a saga with
   compensating actions.

## Scope (in)
- Event + seat catalog (read).
- Reserve a seat (10-minute hold).
- Mock payment with success/failure/timeout.
- Confirm or expire a booking.
- Reliable event publication and idempotent consumption.

## Out of scope (explicitly not built)
- Real authentication (JWT stub only).
- Real payment gateway (a mock is enough).
- Frontend UI (Postman / `.http` files only).
- Kubernetes (Docker Compose is enough).