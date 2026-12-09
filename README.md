# seatlock

[![CI](https://github.com/Mahdi-Abedi/seatlock/actions/workflows/ci.yml/badge.svg)](https://github.com/Mahdi-Abedi/seatlock/actions/workflows/ci.yml)

A distributed ticket-booking system demonstrating correct handling of  concurrency, idempotency, and failure in a microservices architecture.

> Status: 🚧 In development (see `docs/` for design)

## Why this project exists

Most e-commerce tutorials stop at CRUD. SeatLock goes further: it demonstrates how to build a booking system that stays correct under concurrency, network failure, and duplicate events — the three things that break real-world systems.

> Design docs: see [`docs/`](docs/) — problem statement, scope, and ADRs.