# Architecture Decision Record 0002: Backend selection is gated

- **Status:** Deferred pending a cost and security proof-of-concept
- **Date:** 2026-12-24

## Context
The product requires authentication, private circles, realtime messaging, private media storage, push delivery and future WebRTC signaling. A free-tier backend is desirable, but a provider can introduce quota, data-region, retention, vendor lock-in and paid relay/storage costs.

## Decision
Do not hardwire a backend SDK into the Android application until a short proof-of-concept compares at least one managed backend with a self-hostable option. Keep domain/repository interfaces provider-neutral. No paid service, paid API, or recurring subscription may be activated without explicit owner approval.

## Required proof-of-concept checks
- Server-side row/object authorization and negative access tests.
- Account deletion, data export and retention behavior.
- Realtime delivery and offline reconnect semantics.
- Private object storage and short-lived download authorization.
- Push integration and secret management.
- Data location, free-tier limits, pause/expiry behavior and realistic usage costs.
- WebRTC signaling and TURN/relay cost implications, separately from chat/backend pricing.

## Consequences
A backend is not considered selected merely because a provider offers a free tier. No production secrets belong in the APK. A documented cost ceiling and migration/export path are required before production data is stored.
