# SANKETRA Android â€” Communication Platform Design Revision

**Date:** 2026-12-23
**Status:** Proposed product revision. Feature direction captured from the product owner; technical architecture and delivery phases require approval before implementation. This document does not claim any new feature is implemented.

## 1. Product direction

SANKETRA expands from a wearable SOS companion into a trusted-circle communication and safety platform. It combines private messaging, media sharing, ephemeral photo/video messages, stories/status, VoIP audio/video calls, Bluetooth wearable connectivity, and emergency coordination. Emergency activation must remain independent of chat, media, and call availability.

Initial scale target: private circles of 2â€“20 members. Public discovery and public feeds are out of scope for the first release.

## 2. Product modules

### Home and emergency
- Manual SOS and future wearable SOS remain the highest-priority actions.
- Readiness status for account, circle, permissions, network, location and wearable.
- Active incident screen, incident-scoped location, member acknowledgements and quick group-call action.
- SOS event must be recorded locally even if chat, backend, or calls are unavailable.
- Never claim an alert was delivered until server confirmation.

### Chats and messaging
- One-to-one conversations and trusted-circle group chats.
- Text, emoji, reactions, reply, forward with attribution, edit/delete state, pin, search, unread counts and read receipts.
- Typing indicators and online status are optional privacy-controlled features.
- Voice notes, photos, videos, documents and other allow-listed attachments.
- Upload progress, retry/cancel, download controls, media gallery and storage management.
- Mute, archive, block/report, leave group, admin/member roles, invite links/codes and anti-spam rate limits.
- Offline message composition and durable outbox with pending/sent/failed states.

### Ephemeral media and stories
- Camera capture and Android Photo Picker gallery selection.
- Photo/video preview, caption and audience selection.
- View-once and view-twice photo/video modes, enforced by server-side access grants/counters.
- Optional 24-hour circle-only story/status posts with photo, video or text.
- Short-lived media URLs, private storage, no public media bucket, server expiry and cleanup jobs.
- Suppress lock-screen previews and app-switcher snapshots for protected ephemeral-media screens.
- Screenshot deterrence is best-effort only. Android protections cannot prevent external-camera capture, modified devices or every recording method. Never advertise screenshot-proof media.
- Ephemeral media is not an appropriate sole channel for emergency-critical instructions or evidence.

### Calls
- One-to-one VoIP audio calls.
- Group VoIP audio calls within a circle.
- One-to-one video calls and group video calls.
- Incoming call notification, accept/reject, missed-call history, join/leave, mute, speaker, camera toggle, front/back camera, participant roster, connection quality and reconnect handling.
- WebRTC proposed for real-time media. A signaling service is required; STUN assists connectivity and TURN relay is required for restrictive networks.
- TURN relay bandwidth, signaling, FCM and media infrastructure can incur cost. No unlimited-free calling promise.
- Group topology (SFU vs mesh), participant cap and provider/self-hosting choice must be benchmarked before implementation.
- Bluetooth headset may be selected as phone audio route. BLE wearable is for control/events, not long-distance VoIP transport.
- Bluetooth-only offline voice is a separate experimental capability, not a substitute for internet calling.
- Call recording is excluded by default.

### Circles and profiles
- Create/join private circle, initially 2â€“20 members.
- Member roles, admin controls, invite expiry/rotation, remove/leave, block/report and membership audit.
- Minimal profile: display name, optional avatar and optional bio.
- Privacy settings for presence, last seen and read receipts.
- Default audience for chat/media/story/location is the authorized circle or direct recipient, never public.

### Devices and Bluetooth
- BLE scan/connect to ESP32-C3 wearable, authenticated device association, GATT notifications and reconnect state.
- Device status, battery where supported, firmware version and trigger configuration.
- BLE nearby discovery is not long-range networking. Do not imply that Bluetooth can reach distant group members.
- Production wearable events require device authentication, sequence/replay protection and secure provisioning.

## 3. Suggested app navigation

Proposed navigation after usability testing:
- Home: SOS, readiness, active incident, quick actions.
- Chats: direct/group chat list and conversations.
- Calls: call history, incoming/outgoing state and call actions.
- Circles: members, invites, group settings and stories.
- Devices: wearable pairing and device state.
- Profile/Settings: account, privacy, permissions, storage, activity, help.

Avoid overcrowding the bottom bar. Activity/history and settings may be secondary destinations.

## 4. Permissions policy

Do not request every permission blindly at first launch. Explain the feature during onboarding and request the permission when the user invokes it.

- Notifications: alerts and incoming-call notifications; request where Android requires runtime consent.
- Microphone: voice/video calls and voice-note recording only.
- Camera: photo/video capture and video calls only.
- Photos/media: prefer Android Photo Picker; avoid broad library access unless strictly required.
- Nearby devices/Bluetooth: wearable pairing and nearby-device functions only.
- Location: SOS/incident location only; background location is a separate opt-in only after a validated need.
- Contacts: optional invite/contact discovery only; invite code/link must remain available without contacts.
- Do not assume call-log, SMS, overlay, accessibility-service or unrelated privileged permissions.
- Permission denial must not crash the app. Show the feature as unavailable and explain how to enable it later.
- Provide a permission and privacy dashboard.

## 5. Proposed technical architecture (not yet approved)

### Android client
- Kotlin + Jetpack Compose + MVVM/StateFlow.
- Feature/data/domain boundaries; retain a single app module until scale justifies splitting.
- Room for durable local messages/outbox/incident cache; DataStore for preferences.
- Android Keystore-backed protection for secrets/tokens.
- Repository interfaces for auth, chat, media, calls, circles, SOS and BLE so providers can be replaced.
- WorkManager for durable deferred uploads/sync; foreground execution for user-visible active calls and incident actions.

### Backend and media
- Evaluate Supabase Auth + PostgreSQL + Row Level Security + Realtime + private Storage + Edge Functions as the first backend candidate.
- All authorization and membership checks must be server-side. RLS is required for every user-facing table.
- Candidate data domains: profiles, circles, circle_members, invitations, conversations, conversation_members, messages, receipts, reactions, attachments, ephemeral_grants, ephemeral_views, stories, story_views, call_sessions, call_participants, incidents, incident_locations, acknowledgements, device_bindings, push_tokens, blocks, reports and audit_events.
- FCM for Android push, dispatched by trusted backend functions. Push payloads must contain minimal data.
- Private attachments use short-lived signed access grants; never expose private media buckets publicly.
- No service-role keys, FCM server credentials or permanent TURN secrets in the APK.

### Calling infrastructure
- WebRTC client with backend-authorized signaling and short-lived ICE/TURN credentials.
- Compare hosted SFU options and self-hosted SFU/TURN before committing. Test actual cost, group size, NAT traversal, Android background behavior and network transitions.
- Calls must fail visibly when media is not flowing; a connected signaling session is not proof of a working call.
- Do not claim that all group sizes or networks are supported until measured.

### Encryption and privacy
- TLS in transit and provider encryption at rest.
- Evaluate a mature, audited E2EE protocol/library before making E2EE claims. Do not design custom cryptography.
- E2EE affects multi-device sync, backups, search, group membership changes and abuse reporting; these decisions must be explicit.
- Do not claim E2EE unless key lifecycle, membership changes, attachments, backups and independent security review support it.
- Location sharing remains separate from ordinary chat and is incident-scoped.

## 6. Safety, abuse and reliability requirements
- Emergency SOS creation must not depend on messaging, calls, camera, microphone or push services.
- Local incident persistence precedes network upload. Use idempotency keys and a durable outbox.
- A queued SOS is not a notified circle; push delivery is best-effort.
- Server-side authorization for every conversation, attachment, call participant, circle member and incident.
- Rate limits, invite abuse protection, block/report, upload type/size validation and moderation workflow.
- Retention/deletion rules for messages, media, stories, call metadata, reports and location must be defined before release.
- Ephemeral view limits must be server-enforced so reinstalling or clearing app data cannot reset the count.
- Keep sensitive coordinates, tokens and private message contents out of logs and push payloads.
- Map release controls to OWASP MASVS; document tested controls, not a false certification claim.

## 7. Delivery roadmap 0â€“100

1. **0â€“10 Product contract:** confirm scope, journeys, privacy defaults, data model, media retention, group-call topology, threat model and cost model.
2. **10â€“20 App shell and design system:** Home, Chats, Calls, Circles, Devices, Profile/Settings, dark/light theme and accessibility.
3. **20â€“30 Identity and circles:** auth, profiles, invitations, 2â€“20 member enforcement and server-side roles.
4. **30â€“40 Text chat:** direct/group conversations, message persistence, receipts, offline outbox and push.
5. **40â€“50 Media:** photos, videos, documents, voice notes, picker/camera flows, upload/download and storage controls.
6. **50â€“60 Ephemeral media and stories:** view-once/view-twice, expiry, access grants, cleanup, privacy disclosures and report flows.
7. **60â€“70 VoIP audio:** signaling, 1:1 WebRTC, incoming-call UX, STUN/TURN, network/battery testing.
8. **70â€“80 Video and group calling:** 1:1 video, group audio/video, participant controls, topology and reconnect/quality tests.
9. **80â€“90 Wearable and emergency integration:** BLE GATT, wearable SOS, incident location, quick-call and group alert workflows.
10. **90â€“100 Security and release:** MASVS evidence, abuse tests, media retention verification, call load tests, accessibility, device matrix, privacy docs and release runbook.

## 8. Cost and release guardrails
- Open-source client technology does not make production calling, TURN relay, media storage, bandwidth, push and moderation unlimited or free.
- Estimate monthly cost using active users, group size, call minutes, relay percentage, media upload volume, retention and egress.
- Begin with explicit call participant and upload limits.
- Provider free-tier quotas and data residency/retention terms must be reviewed.
- No paid API or mandatory subscription is assumed without explicit product-owner approval.

## 9. Acceptance criteria
- SOS records locally even when all communication services are unavailable.
- Direct and group messages are authorized, deduplicated and recover after offline periods.
- Users outside a conversation cannot retrieve its attachments.
- View-once/twice limits and expiry are enforced server-side.
- Incoming and outgoing calls authenticate participants and show real media connection state.
- Group call capacity is measured on real devices and variable networks.
- Bluetooth wearable events are authenticated and replay-resistant.
- Location is visible only to authorized incident members and stops when the incident is resolved/expired.
- Every feature has loading, empty, error, offline and permission-denied states.
- UI and marketing never present planned, simulated or best-effort capabilities as guaranteed live features.

## 10. Decisions required before implementation
- Approve initial backend candidate (Supabase or another option).
- Approve call infrastructure strategy after cost/scale comparison (hosted SFU vs self-hosted).
- Decide E2EE scope and trade-offs; until then, do not promise E2EE.
- Confirm whether stories/status are included in first release or later release.
- Confirm initial group call participant cap and media upload limits.
- Confirm whether Bluetooth-only offline voice is an experimental later phase.
