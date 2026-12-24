# Architecture Decision Record 0003: Zero-cost prototype backend

- **Status:** Selected for a local MVP proof-of-concept only; production suitability is not approved.
- **Date:** 2026-12-24

## Context

SANKETRA needs authenticated accounts, private groups, server-authorized SOS ingestion, notifications, chat and later media/calls. The owner requires zero mandatory development spend and no paid API/subscription without explicit approval. A free tier is not equivalent to an emergency-service availability guarantee.

## Decision

Build the first backend proof-of-concept around:

- **Firebase Authentication (Spark/no-cost features):** identity provider only. Prefer email/password and supported OAuth sign-in; do not use phone/SMS authentication for the no-cost baseline.
- **Firebase Cloud Messaging:** push transport. Notifications carry only an opaque event ID and minimal non-sensitive metadata; clients fetch incident details after authentication.
- **Cloudflare Workers:** API and authorization layer. All membership, role, invitation, event and message authorization must execute server-side.
- **Cloudflare D1:** relational persistence for users, devices, groups, memberships, invitations, incidents, acknowledgements and message metadata.
- **Cloudflare Durable Objects:** evaluate for WebSocket/realtime fan-out only after the basic authenticated API and D1 authorization tests pass.
- **Cloudflare R2:** evaluate for private media only in a later phase, with short-lived authorized access and explicit storage/egress quotas.

Do not use Firebase Cloud Functions in this zero-cost baseline because Functions require the Blaze billing plan for deployment/use. FCM and most Firebase Authentication options are listed as no-cost.

## Current published free-tier constraints checked 2026-12-24

- Cloudflare Workers Free: 100,000 requests/day and 10 ms CPU time per invocation.
- Cloudflare D1 Free: 5 million rows read/day, 100,000 rows written/day, and 5 GB total account storage; a Free database is limited to 500 MB. Exceeding enforced daily read/write limits causes queries to fail until reset.
- Supabase Free remains a valid alternative for a quick prototype (500 MB database, 1 GB file storage, 2 million realtime messages/month, 500,000 Edge Function invocations), but free projects can pause after one week of inactivity. This pause behaviour is undesirable for the primary emergency path.
- Cloudflare Realtime TURN currently advertises a 1,000 GB monthly free allowance before usage pricing; relay use beyond the allowance is not assumed free. Calls are not part of the first backend MVP.

Official references:
- [Cloudflare Workers pricing](https://developers.cloudflare.com/workers/platform/pricing/)
- [Cloudflare Workers limits](https://developers.cloudflare.com/workers/platform/limits/)
- [Cloudflare D1 pricing](https://developers.cloudflare.com/d1/platform/pricing/)
- [Cloudflare D1 limits](https://developers.cloudflare.com/d1/platform/limits/)
- [Firebase pricing plans](https://firebase.google.com/docs/projects/billing/firebase-pricing-plans)
- [Supabase pricing](https://supabase.com/pricing)
- [Cloudflare TURN FAQ](https://developers.cloudflare.com/realtime/turn/faq/)

## Security and safety gates

- Verify Firebase ID tokens server-side; never trust a client-supplied user ID or group ID without membership authorization.
- Keep service-account credentials and provider secrets in Worker secrets, never in the APK, repository or web bundle.
- Use D1 foreign keys/unique constraints, prepared statements, input validation, rate limits, idempotency keys and server timestamps.
- Push payloads must not include precise coordinates, message bodies, invitation secrets or other sensitive data.
- SOS is persisted locally before network submission; offline queue is distinct from accepted/delivered/acknowledged states.
- Precise location is incident-scoped, consent-gated, access-controlled and time-limited. Define retention/deletion before remote location is enabled.
- Do not claim end-to-end encryption for chat/media until a mature audited protocol is integrated and independently reviewed.
- Test cross-group access denial, revoked members, expired/replayed invitations, duplicate SOS events, forged identities, rate limits, token expiry/revocation, and notification recipient isolation.

## Consequences and limits

- This architecture can be developed and exercised within free-tier quotas, but free plans have hard limits and no emergency-grade SLA. Quota exhaustion, provider outage, account suspension or configuration mistakes can stop remote delivery.
- The backend is for a controlled prototype and multi-device demonstration only. It must not be represented as guaranteed emergency communication or used as the sole means of seeking help.
- No paid plan, billing account, custom domain, TURN overage, SMS or paid media service may be activated without explicit owner approval.
- Keep Android domain/repository interfaces provider-neutral so a later migration is possible.

## Implementation sequence

1. Define versioned API and D1 schema.
2. Build local Worker + D1 migrations and automated tests.
3. Add Firebase ID-token verification and test expired/invalid tokens.
4. Implement groups, roles, invitations and membership limits (2–20) with negative authorization tests.
5. Implement idempotent SOS ingestion and recipient acknowledgements.
6. Integrate FCM after server-side authorization tests pass.
7. Add text messaging with a durable outbox and explicit encryption decision.
8. Evaluate media and WebRTC separately; no silent scope expansion or paid service activation.
