# SANKETRA Android App — Product and Technical Design

**Date:** 2026-12-23
**Status:** Proposed for review; no new product features implemented from this design yet.

## Intent

Build SANKETRA into a complete Android personal-safety companion for users of the low-cost wearable prototype. The app must make emergency activation fast and understandable, connect a wearable, coordinate a trusted circle of 2–20 app users, share incident location with authorized members, and preserve a truthful local activity record. The product must remain useful and honest when permissions, GPS, Bluetooth, mobile data, or the backend are unavailable.

The Android app and public website are separate products. The website remains informational/documentation and APK download only. Authentication, groups, device control, SOS, and location coordination belong to the Android app and its backend.

## Current baseline

The Android repository is `rcryptx/sanketra.iot`, package `com.sanketra.app`, on branch `feat/android-phase2-manual-sos-location`. It currently contains Kotlin 2.1.10, Jetpack Compose, Material 3, MVVM/StateFlow, Navigation Compose, a five-second local SOS countdown, on-demand phone location capture, and app-private local emergency history. Previously verified baseline: debug build, 7/7 JVM unit tests, 2/2 on-device instrumentation tests on Redmi, and lint success. Current Room persistence migration and Qodo remediation work must be verified separately before updating release status. The repository state is tracked in Git; preserve unrelated user changes and avoid destructive resets.

The current app is a prototype. Countdown completion records locally only; it does not contact anyone. The current location feature is on-demand phone location, not independent wearable GPS. No real BLE, account, circle, backend, or remote notification integration is implemented yet.

## Product goals

1. A user can complete onboarding and understand the app's real capabilities and limitations.
2. A user can create or join one or more trusted circles, each with 2–20 members and a secure invite code.
3. A user can pair and manage an ESP32-C3 wearable over BLE, see connection/battery/status where supported, and configure supported trigger settings.
4. A manual or wearable SOS starts a five-second cancellation window, then creates one incident with a reliable, idempotent event record.
5. With permission and a usable fix, the phone supplies incident coordinates. During an active incident, location updates are shared only with authorized circle members and only for the incident's active period.
6. Circle members receive push alerts and can open the incident, view the last reported location/time/accuracy, and acknowledge their response.
7. The app keeps local history and a pending outbox so temporary network loss does not silently discard an incident. It clearly distinguishes queued, sent, acknowledged, failed, and stale-location states.
8. Users can review permissions, active sharing, circle membership, device access, and account/data deletion controls.
9. All claims in UI, README, website, and demos match implemented behavior. No simulated success, fake live location, or placeholder backend is presented as real.

## Non-goals for the initial production path

- The app is not an emergency-services dispatch service and does not guarantee delivery or rescue.
- No independent GPS hardware is assumed in the first wearable revision; the phone is the location source.
- No always-on microphone, call recording, contact scraping, overlay permission, Wi-Fi scanning, or continuous background location by default.
- No paid maps, paid APIs, or mandatory subscriptions. Prefer open standards and free tiers; disclose quotas and provider limitations.
- No automatic SMS/call fallback without a separate explicit product and consent decision.
- No public web dashboard that exposes incident locations.

## Design principles and UX

- Premium, minimal, dark-first interface with a complete light theme; restrained surfaces, clear typography, accessible contrast, and purposeful icons.
- SOS action is the strongest visual priority on Home, with explicit countdown, cancel action, and unmistakable status.
- Avoid ornamental glassmorphism, clutter, fake graphs, and decorative controls. Every control must perform its named action or be visibly marked unavailable/planned.
- Bottom navigation: Home, Circle, Activity, Devices, Profile. Deep links from notifications open the relevant incident.
- First-run flow: product/safety explanation -> account setup/sign-in -> create/join circle -> optional wearable pairing -> contextual permission requests -> readiness review.
- Ask permissions at point of use with an explanation. Request notification permission for alerts, nearby-device permissions for BLE, and foreground location when needed for SOS. Background location requires a demonstrated use case and a separate opt-in. Do not request contacts, microphone, overlay, or unrelated permissions for the MVP.
- Support large text, screen readers, reduced motion, touch targets, loading/empty/error/offline states, and Redmi/HyperOS battery/permission guidance.

## Functional scope

### Home and readiness
- Readiness indicators: account, circle membership, notification permission, location permission/provider, wearable connection, and network status.
- One primary SOS entry point; no false "protected" or "ready" claim if required capabilities are missing.
- Clear last device sync and last known location timestamps.

### Account and profile
- Email/password or email-link authentication initially; verified sessions and sign-out.
- Minimal profile fields (display name and optional avatar). No unnecessary personal data collection.
- Session refresh, account recovery, device/session review, account deletion, and data export/deletion path.

### Trusted circles
- Create or join with a cryptographically random, short-lived, single-use invitation code; code must not grant access by itself after expiry/use.
- 2–20 members per circle; creator/admin and member roles; leave/remove member; rotate invite code; member consent and visibility.
- Enforce authorization server-side with database row-level security and server-side validation. Never rely on hidden UI controls for access control.

### SOS and incidents
- Manual trigger and wearable trigger share one domain workflow and one idempotency key per incident.
- Five-second cancellation window, configurable only after safety testing; accidental cancellation creates no active incident.
- Create local event immediately; capture available location; submit to backend when online; retry with bounded backoff and an outbox.
- Incident state machine: `countdown -> queued -> active -> resolved/cancelled` with delivery/acknowledgement metadata kept separately.
- Never label an incident delivered until the backend confirms it; never label a location live unless its timestamp and freshness meet policy.
- Members can acknowledge, mark themselves as responding, and see incident updates. Resolution/closure is auditable.

### Location and maps
- Phone is the GPS source for the first prototype. Record latitude, longitude, accuracy, captured-at time, and source.
- Share only during an active incident with the incident's circle. Show recipients, sharing status, last update, and stop-sharing/resolve controls.
- Use foreground location for user-visible incident tracking. Request background location only if a later tested use case truly requires it and platform policy permits it.
- Prefer OpenStreetMap-compatible/free mapping or an external map intent. Respect tile/provider terms; do not embed a paid API key in the APK.
- When no fresh fix exists, show the last known fix as stale with its timestamp or show unavailable; never fabricate coordinates.

### Wearable and BLE
- Target hardware: ESP32-C3 + MPU6050 + physical SOS button + buzzer + LED.
- Define and version a GATT contract before firmware integration: device identity/capabilities, battery/status, trigger event, configuration, acknowledgement, and firmware version.
- Android BLE central: scan, select, pair/bond as appropriate, connect, discover services, subscribe to notifications, send configuration, acknowledge events, reconnect safely, and show disconnect state.
- Use Android 12+ nearby-device permissions only when pairing/connecting. Evaluate Companion Device Manager where compatible.
- Require encrypted BLE link and authenticated device association before trusting trigger events. A production design needs per-device credentials/provisioning, replay protection, firmware update strategy, and secure boot/flash protections; the classroom prototype must not claim those production guarantees unless implemented and tested.
- Phone remains the location source; BLE range and internet reach are different and must never be presented as one coverage promise.

### Notifications and circle response
- FCM push is sent by a trusted backend function, never directly from the APK with server credentials.
- Push payload contains minimal incident identifiers and safe display text; fetch authorized details after opening.
- Handle Android 13+ notification runtime permission and channel settings. Show in-app incident inbox as the durable source of truth.
- Delivery is best-effort and depends on Google Play services, network, device power management, and user settings. Do not promise guaranteed emergency delivery.

### Activity, settings, help
- Activity list/detail with local and server status, timestamp, location freshness/accuracy, acknowledgements, and resolution.
- Settings: theme, notification preferences, permission health, privacy/sharing controls, connected devices, account, export/delete.
- Help: pairing/setup instructions, troubleshooting for GPS/Bluetooth/notifications/HyperOS, support contact, safety disclaimer.

## Technical architecture

### Android
- Keep native Android: Kotlin 2.1.x, Jetpack Compose, Material 3, single Activity, ViewModels, StateFlow, coroutines, lifecycle-aware state collection.
- Keep a single Gradle app module initially to avoid premature modularization; organize by feature and data/domain boundaries. Split modules only when build/team scale justifies it.
- Suggested packages: `core/designsystem`, `core/network`, `core/database`, `core/security`, `feature/onboarding`, `feature/auth`, `feature/home`, `feature/sos`, `feature/circle`, `feature/device`, `feature/activity`, `feature/profile`, and `data` repositories.
- Room for durable local events/outbox; DataStore for non-sensitive preferences. Use Android Keystore-backed protection for local secrets/tokens as appropriate; never store service-role keys in APK.
- Ktor/OkHttp HTTP client for backend APIs; WebSocket/realtime adapter behind an interface. WorkManager for durable deferred sync, not as a substitute for immediate foreground SOS handling.
- Android BLE APIs for GATT; isolate BLE protocol from UI and test with fake GATT/repository implementations.

### Backend and push
- Separate backend project/repository from the informational website and Android app.
- Proposed hosted backend: Supabase Auth + PostgreSQL + Row Level Security + Realtime + Edge Functions, using a stable HTTP/API adapter from Android rather than coupling the app to a currently Public Alpha Kotlin SDK.
- FCM for Android push. Edge Function/server validates incident and membership, then sends FCM using server-only credentials.
- Tables: profiles, circles, circle_members, invite_codes, devices, device_bindings, incidents, incident_locations, incident_acknowledgements, push_tokens, audit_events.
- Server checks: verified user, circle membership, role, invite expiry/one-time use, max 20 members, incident state transition, idempotency, rate limits, and per-user device token ownership.
- Use RLS for every user-facing table; Edge Functions use narrowly scoped server credentials and explicit authorization checks.
- Free-tier quotas and provider availability must be documented; do not claim zero-cost unlimited hosting.

### Hardware contract
- Define GATT service/characteristic UUIDs, payload schema, event IDs, sequence numbers, acknowledgement rules, reconnect behavior, battery semantics, and firmware compatibility before end-to-end pairing.
- Firmware and Android must share versioned protocol documentation and test vectors. No guessed UUIDs or simulated hardware status in production UI.

## Security and privacy gates

- Threat model covers account takeover, circle enumeration/invite abuse, unauthorized location access, malicious BLE device/spoofed trigger, replay, token theft, insecure local storage, push leakage, and denial-of-service/rate abuse.
- Map controls to OWASP MASVS: STORAGE, CRYPTO, AUTH, NETWORK, PLATFORM, CODE, RESILIENCE, PRIVACY.
- TLS for network traffic; short-lived access tokens with refresh/revocation; server-side authorization/RLS; no secrets in source/APK/logs; redact coordinates and tokens from logs/crash reports.
- Minimize collected data; explicit incident-scoped location sharing; retention and deletion rules; auditable circle membership changes.
- BLE encrypted bonding plus application-level device authentication and replay protection for production; test downgrade/disconnect/replay cases.
- Security review and negative tests are release blockers, not optional polish. OWASP does not issue official MASVS certifications; report tested controls, not a false certification claim.

## Reliability and offline behavior

- Local incident creation must not wait on network calls. Persist an outbox record and stable incident ID before attempting upload.
- Retry with bounded exponential backoff; deduplicate server-side by idempotency key; surface queued/failed status and last attempt.
- A queued incident is not a notified circle. A local buzzer/LED is not a remote alert. A stale coordinate is not live tracking.
- Reconcile state when connectivity returns. Preserve event timestamps and location capture timestamps; never replace old data with a later unrelated fix without labeling it.

## Delivery roadmap: 0 to 100

- **0–10: Foundation and product contract** — freeze UX flows, data model, API contract, GATT contract, threat model, CI checks, and design system.
- **10–20: Visual shell** — premium Home, bottom navigation, reusable components, dark/light themes, loading/empty/error states, accessibility.
- **20–30: Onboarding and identity** — onboarding, sign-in/recovery, profile, session handling, contextual permission education, readiness state.
- **30–40: Local emergency core** — robust SOS state machine, cancellation, local Room history/outbox, location freshness, process-death/restart tests.
- **40–50: Backend foundation and circles** — Supabase schema, RLS, invite lifecycle, 2–20-member constraints, create/join/leave/remove flows.
- **50–60: Incident sync and notifications** — incident API, idempotency, location updates, FCM registration/dispatch, in-app inbox, acknowledgements.
- **60–70: BLE foundation** — GATT protocol, scan/pair/connect, permissions, device identity, status/battery, reconnect and disconnect UI.
- **70–80: Wearable SOS and configuration** — physical button event, MPU6050 gesture event, event acknowledgement, sensitivity/configuration, firmware integration tests.
- **80–90: Live incident coordination** — incident-scoped location updates, map/open-map experience, responder state, resolve/cancel, offline reconciliation.
- **90–100: Security, QA, release** — MASVS evidence, abuse/negative tests, accessibility, Redmi/Android-version matrix, battery/network tests, signed release build, privacy docs, recovery/support runbook.

## Acceptance criteria

- No control is decorative or silently fake; all planned/unavailable features are labelled accurately.
- User can create/join a circle only within the 2–20 member limit and cannot read another circle's data.
- Manual and wearable SOS create exactly one incident per trigger; cancellation before expiry creates none.
- Offline trigger is durably queued and never falsely marked delivered; reconnection syncs it once.
- Only authorized circle members can read incident details and location; location sharing stops on resolution/expiry.
- BLE rejects unauthenticated or replayed device events and clearly reports disconnects.
- Notifications open the correct incident and do not expose sensitive coordinates to unauthorized recipients.
- Unit, repository, API/RLS, BLE protocol, instrumentation, UI/accessibility, and physical-device tests pass before release.
- Release notes and UI state exactly what is implemented, what is unavailable, and what is best-effort.

## Dependencies and user-owned setup

- A Supabase project and its public project URL/anon key (the anon key is not a secret, but RLS must be correct); service-role credentials remain server-side only.
- A Firebase project with Android app registration and FCM configuration; server credentials stored only in backend secrets.
- ESP32-C3 + MPU6050 firmware implementing the agreed GATT protocol for physical BLE integration.
- No production push or real multi-user backend can be honestly verified until the required cloud projects and test accounts exist.

## Research references

- Android app architecture: https://developer.android.com/topic/architecture
- Android architecture recommendations: https://developer.android.com/topic/architecture/recommendations
- Android BLE overview: https://developer.android.com/develop/connectivity/bluetooth/ble/ble-overview
- Android BLE permissions: https://developer.android.com/develop/connectivity/bluetooth/bt-permissions
- Android location permissions: https://developer.android.com/develop/sensors-and-location/location/permissions
- Android WorkManager: https://developer.android.com/develop/background-work/background-tasks/persistent
- Firebase Cloud Messaging: https://firebase.google.com/docs/cloud-messaging
- Supabase Kotlin client status: https://supabase.com/features/client-library-kotlin
- Supabase Android/Kotlin quickstart: https://supabase.com/docs/guides/getting-started/quickstarts/kotlin
- OWASP MASVS: https://mas.owasp.org/MASVS/
