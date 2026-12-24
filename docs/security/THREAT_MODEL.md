# SANKETRA Threat Model (Working Baseline)

**Status:** Initial design baseline; not a completed security audit or certification.
**Scope:** Android client, future trusted-circle backend, future media/call services, and ESP32-C3 BLE wearable. The current APK only supports local manual SOS, on-demand phone location, and local event history.

## Security and safety objectives

1. Preserve SOS intent locally even when the network is unavailable.
2. Never tell a user that an alert was delivered until an authenticated server acknowledgement confirms it.
3. Restrict incident location to explicitly authorized circle members for the incident lifetime.
4. Prevent unauthorized circle membership, message/media access, device pairing, and incident acknowledgement.
5. Minimize collection, retention, and exposure of personal data.
6. Fail safely: permission denial, offline state, backend outage, low battery, or wearable disconnection must be visible and must not create false success states.

## Assets

- SOS event, event identifier, timestamp, cancellation state, and delivery state.
- Precise location and location-capture timestamp/accuracy.
- Account credentials, session tokens, circle membership and roles.
- Messages, attachments, voice notes, call signaling and ephemeral-media grants.
- BLE device identity, pairing material, firmware version, sensor events and device status.
- Push tokens and minimal notification metadata.

## Trust boundaries

- Android app process and app-private storage.
- Android OS permission and location-provider boundary.
- Internet transport and untrusted networks.
- Backend authentication, authorization, database and object storage.
- Push provider and notification surface.
- BLE radio between phone and wearable.
- Physical wearable and its firmware/debug interfaces.

## Threats and required controls

| Threat | Impact | Required controls / verification |
|---|---|---|
| Forged or replayed SOS event | False emergency or suppressed real event | Unique event IDs, authenticated device association, monotonic counter/nonce, replay window, server idempotency; test duplicate and stale packets |
| Unauthorized circle join | Exposure of location and private content | High-entropy single-use invites, expiry, role checks, server-side membership cap (2–20), revocation; negative authorization tests |
| IDOR on incidents/messages/media | Private data disclosure | Enforce object-level authorization on every server request; test cross-user and cross-circle access |
| Location over-sharing | Physical safety/privacy harm | Just-in-time permission, incident-scoped sharing, least-privilege audience, explicit stop/expiry, no location in general logs or push payloads |
| False delivery claim | User assumes help has been notified | Distinct local/queued/sent/acknowledged/failed states; only server acknowledgement permits delivered status |
| Offline loss or duplicate sends | Missed or repeated alerts | Durable local outbox, idempotency key, bounded retry/backoff, visible queued state, restart/reconnect tests |
| Token or secret extraction | Account takeover/backend compromise | No service-role keys or long-lived secrets in APK; short-lived tokens, Android Keystore-backed protection where appropriate, rotation and revocation |
| BLE spoofing / MITM | Fake wearable events or unauthorized control | Authenticated bonding/association, challenge-response, encrypted link, per-device identity, secure provisioning, replay protection |
| Malicious media or oversized upload | Code execution, storage abuse, service cost | MIME/content validation server-side, size/duration limits, private object storage, signed short-lived URLs, malware scanning where available, quotas |
| Ephemeral-media bypass | Retained/re-shared content despite expiry promise | Server-side view grants/counters and expiry; screenshot prevention described as best effort only; no screenshot-proof claim |
| Push notification leakage | Sensitive details visible on lock screen/provider | Generic push text; fetch authorized details after app opens; avoid location/message body in push payload |
| Denial of service / spam | Circle disruption or SOS channel exhaustion | Per-account/device rate limits, invite throttling, report/block controls, abuse monitoring and safe fallback |
| Lost/stolen phone | Exposure of local records/session | App-private storage, minimal local retention, OS backup disabled unless reviewed, session revocation, device lock assumptions documented |
| Compromised firmware/debug port | Device impersonation or altered behavior | Production debug lock, signed firmware/update strategy, secure provisioning, version checks and physical tamper assumptions |

## Data handling rules

- Collect location only after an explicit user action or a clearly explained active incident flow.
- Do not request contacts, microphone, camera, nearby-device or notification permissions at first launch without a feature context.
- No blanket SMS, call-log, overlay or accessibility permissions.
- Keep precise location out of analytics, crash reports, ordinary logs and notification payloads.
- Define retention and deletion behavior before enabling cloud storage; deletion must cover database rows, object storage and derived copies within documented limits.
- Do not claim end-to-end encryption until an established audited protocol, key lifecycle, device changes, recovery and multi-device behavior are implemented and reviewed.

## Current implementation reality

The current APK has no account system, backend, remote delivery, circle, chat, media, calling or BLE pairing. Its SOS countdown writes a local event only. This threat model describes controls required before those future capabilities are released; it does not assert that they already exist.

## Release gates

- Threat-to-test traceability exists for each implemented network/BLE feature.
- Authorization tests prove denied access across users and circles.
- Offline/restart/retry tests prove local SOS durability and idempotency.
- Location audience, expiry and deletion are tested.
- Secrets scan and dependency review are clean or have documented accepted exceptions.
- OWASP MASVS controls are mapped to evidence; no certification claim is made without an independent assessment.
- High/critical findings are fixed and retested before production release.
