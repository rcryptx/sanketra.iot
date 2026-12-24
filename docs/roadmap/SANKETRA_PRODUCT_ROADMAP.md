# SANKETRA Product Roadmap

**Status:** Approved working direction. This document does not imply implementation.

## Product direction
SANKETRA is a safety-first private-circle communication platform with a wearable emergency trigger. Initial trusted circles target 2–20 members. Emergency activation and local incident persistence must remain independent of chat, calls, media and network availability.

## Delivery sequence

| Phase | Scope | Exit criteria |
|---|---|---|
| 0. Product contract | Journeys, privacy defaults, capability truth, data model, threat model, cost guardrails | Decisions documented; no unsupported claims |
| 1. App shell and design system | Home, navigation architecture, theme, reusable states, accessibility | Build/tests pass; compact layout inspected |
| 2. Identity and circles | Authentication, profiles, invite codes, roles and 2–20 cap | Server-side authorization and membership tests |
| 3. Text messaging | Direct/group chat, durable local outbox, receipts, retry and push | Offline recovery, deduplication and authorization verified |
| 4. Media | Photo/video/document/voice-note sharing, picker, upload/download and limits | Private storage and access control verified |
| 5. Ephemeral media and stories | View-once/twice grants, circle-only stories, expiry and reporting | Server-enforced view/expiry rules |
| 6. VoIP audio | 1:1 and group audio, signaling, STUN/TURN, incoming calls | Real media verified across networks/devices |
| 7. Video and group calls | 1:1/group video, controls, quality and reconnect | Measured capacity and tested network transitions |
| 8. Wearable and emergency integration | ESP32-C3 BLE, authenticated events, incident location, acknowledgements | Replay resistance and end-to-end SOS tests |
| 9. Security and release | OWASP MASVS evidence, abuse tests, privacy, retention, load/device testing | Release checklist and remediation closure |

## Non-negotiable architecture rules
- Local incident persistence precedes network upload.
- Use idempotency keys and a durable outbox for retryable network work.
- Queued is not delivered; delivery is claimed only after server confirmation.
- Membership, message, media, call and incident access is authorized server-side.
- No service-role secrets, permanent TURN credentials or backend secrets in the APK.
- Location sharing is incident-scoped and stops when the incident expires/resolves.
- No custom cryptography; do not claim end-to-end encryption until a mature audited protocol is integrated and reviewed.
- No paid API/subscription without explicit approval. Free-tier limits and relay/storage costs must be documented honestly.

## Current implementation baseline
The checked-in Android app remains a Phase 2 local prototype: manual SOS countdown, on-demand phone location and local history. BLE, backend, trusted-circle delivery, chat, media and calls are not implemented.
