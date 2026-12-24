# SANKETRA backend (local MVP)

This is a prototype API, not an emergency-grade service. It uses Cloudflare Workers + D1 for the API/database and Firebase Authentication ID tokens for identity verification. No service-account private key is stored in this repository.

## Local setup

1. Install Node.js 22 or later.
2. Run npm install.
3. Create a Firebase project and enable a no-cost sign-in method. Copy its project ID into wrangler.jsonc (or override FIREBASE_PROJECT_ID in local vars).
4. Run npm run db:migrate:local.
5. Run npm run dev.

The local API health endpoint is GET /health. Protected routes require a real Firebase ID token in Authorization: Bearer token.

## Implemented API foundation

- GET /health
- POST /v1/groups — create a private group, with a hard 2–20 member configuration bound.
- GET /v1/groups — list groups for the authenticated member.
- POST /v1/groups/:groupId/invitations — owner/admin can mint a single-use, 24-hour invite token. Only the SHA-256 hash is stored; the raw token is returned once.
- POST /v1/invitations/redeem — atomically redeems a valid invite, enforces the group member cap and prevents reuse.
- POST /v1/invitations/:invitationId/revoke — owner/admin revokes an invitation.
- POST /v1/sos — authenticated group member submits an SOS; unique (group_id,event_id) prevents duplicate incidents. Location is optional and requires explicit consent.
- GET /v1/sos/:eventId — group members only.
- POST /v1/sos/:eventId/acknowledgements — group members can acknowledge an incident.

## Not implemented yet

Account/device lifecycle, notification fan-out/FCM, durable Android outbox and API client, chat, media, WebRTC calls, web/PWA dashboard, production observability, retention/deletion workflows and security/load review.

## Security and safety

- Firebase ID tokens are verified server-side against Google's published signing keys, issuer and audience.
- All event/group reads are scoped by server-side membership checks.
- Invite secrets are random and stored as hashes.
- SOS ingestion is idempotent within a group.
- Location fields are rejected unless consent is explicit.
- API acceptance means only that the backend stored the event. It does not mean any push notification was sent or acknowledged.
- Free-tier quotas and outages can interrupt remote delivery. Never rely on this prototype as the only emergency channel.
