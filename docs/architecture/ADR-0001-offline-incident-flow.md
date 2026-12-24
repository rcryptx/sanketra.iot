# Architecture Decision Record 0001: Safety-first offline incident flow

- **Status:** Accepted design constraint
- **Date:** 2026-12-24

## Context
SANKETRA must remain useful when the phone has no network and must not imply that an alert reached another person when it did not.

## Decision
Persist an incident locally first. Give every incident a stable unique identifier. Network delivery, when implemented, uses a durable outbox and idempotent server acceptance. The UI distinguishes local-only, queued, submitted, acknowledged and failed states. Only an authenticated server acknowledgement may be shown as delivered.

## Consequences
- Local SOS recording cannot depend on chat, calls, backend availability or wearable connectivity.
- Retries must not create duplicate incidents or notifications.
- A queued event is not a delivered alert.
- Background retry behavior must comply with Android background execution limits and be tested across process death/reboot.
- The current app implements only local event recording; outbox and remote acknowledgement remain future work.
