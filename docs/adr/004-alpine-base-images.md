# ADR-004: Alpine base images for infrastructure

- **Status:** Accepted
- **Date:** 2026-12-09
- **Deciders:** Mahdi Abedi

## Context

All infrastructure services in `docker-compose.yml` need a base image.
The main candidates for PostgreSQL and Redis are:

- `-alpine` variants (musl libc, minimal)
- `-bookworm` / `-bullseye` variants (glibc, full Debian)
- `-slim` variants (glibc, stripped Debian)

The choice affects image size, startup time, and compatibility with
native extensions.

## Decision

Use Alpine variants (`postgres:18-alpine`, `redis:8.10-alpine`) for all
infrastructure services in local development.

## Rationale

- **Size:** Alpine images are ~5–10x smaller (tens of MB vs. hundreds),
  which speeds up `docker compose pull` and CI.
- **Startup:** Faster container startup, useful when the compose stack
  is torn down and recreated many times per day.
- **No native extensions needed:** For local development we do not
  compile PostgreSQL extensions or use glibc-specific tooling. The
  official Alpine images are fully supported by upstream.
- **Consistency:** A single family of base images across the stack
  reduces cognitive load.

## Alternatives considered

- **`-bookworm` (glibc):** Larger but more compatible with native
  extensions. Not needed locally; may be revisited in production.
- **`-slim`:** Middle ground; still larger than Alpine without a
  concrete benefit for our use case.

## Consequences

- (+) Smaller images, faster pulls, faster CI.
- (+) Upstream-supported images for both Postgres and Redis.
- (−) musl libc instead of glibc; if we later add a Postgres extension
  that assumes glibc, we may need to switch to `-bookworm`.
- (−) Debugging inside Alpine containers requires `apk` instead of
  `apt`.

## Follow-ups

- Revisit this decision if we add a native Postgres extension.
- For Java service images (week 7), decide separately: `-alpine` with
  musl vs. `-slim` with glibc — JVM performance and `jlink` behavior
  differ between the two.