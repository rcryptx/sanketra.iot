import { Hono } from "hono";
import { jwtVerify, createRemoteJWKSet } from "jose";
import { z } from "zod";

type Env = { DB: D1Database; FIREBASE_PROJECT_ID: string };
type Variables = { userId: string };
const app = new Hono<{ Bindings: Env; Variables: Variables }>();
const firebaseJwks = createRemoteJWKSet(
  new URL("https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com")
);

export const groupInput = z.object({
  name: z.string().trim().min(2).max(60),
  maxMembers: z.number().int().min(2).max(20).default(20)
});
export const sosInput = z.object({
  groupId: z.string().uuid(),
  eventId: z.string().uuid(),
  deviceId: z.string().min(3).max(128),
  source: z.enum(["manual_button", "gesture", "custom_pattern", "phone_app"]),
  deviceCreatedAtMs: z.number().int().positive(),
  locationConsent: z.boolean().default(false),
  location: z.object({
    latitude: z.number().min(-90).max(90),
    longitude: z.number().min(-180).max(180),
    accuracyM: z.number().min(0).max(10000),
    capturedAtMs: z.number().int().positive()
  }).optional()
}).superRefine((value, ctx) => {
  if (value.location && !value.locationConsent) {
    ctx.addIssue({ code: "custom", path: ["locationConsent"], message: "Location requires explicit consent." });
  }
  if (value.location && value.location.capturedAtMs > Date.now() + 60_000) {
    ctx.addIssue({ code: "custom", path: ["location", "capturedAtMs"], message: "Location timestamp is in the future." });
  }
});

function jsonError(c: any, status: number, code: string, message: string) {
  return c.json({ error: { code, message } }, status);
}

app.get("/health", (c) => c.json({ service: "sanketra-api", status: "ok", apiVersion: 1 }));

app.use("/v1/*", async (c, next) => {
  const authorization = c.req.header("Authorization") ?? "";
  const match = /^Bearer\s+([^\s]+)$/i.exec(authorization);
  if (!match) return jsonError(c, 401, "AUTH_REQUIRED", "A Firebase ID token is required.");
  if (!c.env.FIREBASE_PROJECT_ID || c.env.FIREBASE_PROJECT_ID.startsWith("replace-")) {
    return jsonError(c, 503, "AUTH_NOT_CONFIGURED", "Firebase project verification is not configured.");
  }
  try {
    const issuer = "https://securetoken.google.com/" + c.env.FIREBASE_PROJECT_ID;
    const verified = await jwtVerify(match[1], firebaseJwks, {
      issuer,
      audience: c.env.FIREBASE_PROJECT_ID
    });
    const subject = verified.payload.sub;
    if (typeof subject !== "string" || subject.length < 1) {
      return jsonError(c, 401, "INVALID_TOKEN", "Token subject is missing.");
    }
    c.set("userId", subject);
    await next();
  } catch {
    return jsonError(c, 401, "INVALID_TOKEN", "Firebase ID token is invalid or expired.");
  }
});

app.post("/v1/groups", async (c) => {
  const parsed = groupInput.safeParse(await c.req.json().catch(() => null));
  if (!parsed.success) return jsonError(c, 400, "INVALID_GROUP", "Group name or member limit is invalid.");
  const userId = c.get("userId");
  const id = crypto.randomUUID();
  try {
    await c.env.DB.batch([
      c.env.DB.prepare("INSERT INTO users(firebase_uid) VALUES (?) ON CONFLICT(firebase_uid) DO NOTHING").bind(userId),
      c.env.DB.prepare("INSERT INTO groups(id, name, owner_uid, max_members) VALUES (?, ?, ?, ?)")
        .bind(id, parsed.data.name, userId, parsed.data.maxMembers),
      c.env.DB.prepare("INSERT INTO group_members(group_id, firebase_uid, role) VALUES (?, ?, 'owner')")
        .bind(id, userId)
    ]);
    return c.json({ group: { id, name: parsed.data.name, role: "owner", maxMembers: parsed.data.maxMembers } }, 201);
  } catch {
    return jsonError(c, 500, "GROUP_CREATE_FAILED", "The group could not be created.");
  }
});

app.get("/v1/groups", async (c) => {
  const query = "SELECT g.id, g.name, g.max_members AS maxMembers, gm.role, " +
    "(SELECT COUNT(*) FROM group_members x WHERE x.group_id = g.id) AS memberCount " +
    "FROM groups g JOIN group_members gm ON gm.group_id = g.id " +
    "WHERE gm.firebase_uid = ? ORDER BY g.created_at DESC";
  const rows = await c.env.DB.prepare(query).bind(c.get("userId")).all();
  return c.json({ groups: rows.results });
});

app.post("/v1/groups/:groupId/invitations", async (c) => {
  const groupId = c.req.param("groupId");
  const userId = c.get("userId");
  const membership = await c.env.DB.prepare(
    "SELECT role FROM group_members WHERE group_id = ? AND firebase_uid = ?"
  ).bind(groupId, userId).first<{ role: string }>();
  if (!membership || !["owner", "admin"].includes(membership.role)) {
    return jsonError(c, 404, "GROUP_NOT_FOUND", "Group not found or invitation permission denied.");
  }
  const group = await c.env.DB.prepare(
    "SELECT g.max_members, (SELECT COUNT(*) FROM group_members gm WHERE gm.group_id = g.id) AS member_count " +
    "FROM groups g WHERE g.id = ?"
  ).bind(groupId).first<{ max_members: number; member_count: number }>();
  if (!group) return jsonError(c, 404, "GROUP_NOT_FOUND", "Group not found.");
  if (group.member_count >= group.max_members) {
    return jsonError(c, 409, "GROUP_FULL", "The group has reached its member limit.");
  }

  const rawToken = [...crypto.getRandomValues(new Uint8Array(32))]
    .map((byte) => byte.toString(16).padStart(2, "0")).join("");
  const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(rawToken));
  const tokenHash = [...new Uint8Array(digest)].map((byte) => byte.toString(16).padStart(2, "0")).join("");
  const invitationId = crypto.randomUUID();
  const expiresAt = new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString();
  await c.env.DB.prepare(
    "INSERT INTO invitations(id, group_id, token_hash, created_by, expires_at) VALUES (?, ?, ?, ?, ?)"
  ).bind(invitationId, groupId, tokenHash, userId, expiresAt).run();
  return c.json({ invitation: { id: invitationId, token: rawToken, expiresAt, maxUses: 1 } }, 201);
});

app.post("/v1/invitations/redeem", async (c) => {
  const body = await c.req.json().catch(() => null) as { token?: unknown } | null;
  if (!body || typeof body.token !== "string" || !/^[a-f0-9]{64}$/.test(body.token)) {
    return jsonError(c, 400, "INVALID_INVITATION", "Invitation token is invalid.");
  }
  const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(body.token));
  const tokenHash = [...new Uint8Array(digest)].map((byte) => byte.toString(16).padStart(2, "0")).join("");
  const userId = c.get("userId");
  const invitation = await c.env.DB.prepare(
    "SELECT i.id, i.group_id, i.role, i.expires_at, i.uses, i.max_uses, i.revoked_at, g.max_members " +
    "FROM invitations i JOIN groups g ON g.id = i.group_id WHERE i.token_hash = ?"
  ).bind(tokenHash).first<{
    id: string; group_id: string; role: string; expires_at: string;
    uses: number; max_uses: number; revoked_at: string | null; max_members: number;
  }>();
  if (!invitation || invitation.revoked_at || invitation.uses >= invitation.max_uses ||
      Date.parse(invitation.expires_at) <= Date.now()) {
    return jsonError(c, 404, "INVITATION_NOT_FOUND", "Invitation is invalid, expired or already used.");
  }

  const alreadyMember = await c.env.DB.prepare(
    "SELECT 1 FROM group_members WHERE group_id = ? AND firebase_uid = ?"
  ).bind(invitation.group_id, userId).first();
  if (alreadyMember) {
    return c.json({ groupId: invitation.group_id, status: "already_member" }, 200);
  }

  const joinedAt = new Date().toISOString();
  const results = await c.env.DB.batch([
    c.env.DB.prepare("INSERT INTO users(firebase_uid) VALUES (?) ON CONFLICT(firebase_uid) DO NOTHING")
      .bind(userId),
    c.env.DB.prepare(
      "INSERT INTO group_members(group_id, firebase_uid, role, joined_at) " +
      "SELECT i.group_id, ?, i.role, ? FROM invitations i JOIN groups g ON g.id = i.group_id " +
      "WHERE i.token_hash = ? AND i.revoked_at IS NULL AND i.uses < i.max_uses " +
      "AND i.expires_at > ? " +
      "AND (SELECT COUNT(*) FROM group_members gm WHERE gm.group_id = i.group_id) < g.max_members " +
      "ON CONFLICT(group_id, firebase_uid) DO NOTHING"
    ).bind(userId, joinedAt, tokenHash, joinedAt),
    c.env.DB.prepare(
      "UPDATE invitations SET uses = uses + 1 WHERE token_hash = ? AND revoked_at IS NULL " +
      "AND uses < max_uses AND expires_at > ? " +
      "AND EXISTS (SELECT 1 FROM group_members gm WHERE gm.group_id = invitations.group_id " +
      "AND gm.firebase_uid = ? AND gm.joined_at = ?)"
    ).bind(tokenHash, joinedAt, userId, joinedAt)
  ]);
  if (results[1].meta.changes !== 1) {
    return jsonError(c, 409, "INVITATION_UNAVAILABLE", "Invitation is no longer valid or the group is full.");
  }
  return c.json({ groupId: invitation.group_id, status: "joined" }, 201);
});

app.post("/v1/invitations/:invitationId/revoke", async (c) => {
  const invitationId = c.req.param("invitationId");
  const userId = c.get("userId");
  const invitation = await c.env.DB.prepare(
    "SELECT i.group_id FROM invitations i JOIN group_members gm ON gm.group_id = i.group_id " +
    "WHERE i.id = ? AND gm.firebase_uid = ? AND gm.role IN ('owner', 'admin')"
  ).bind(invitationId, userId).first<{ group_id: string }>();
  if (!invitation) return jsonError(c, 404, "INVITATION_NOT_FOUND", "Invitation not found.");
  await c.env.DB.prepare(
    "UPDATE invitations SET revoked_at = strftime('%Y-%m-%dT%H:%M:%fZ', 'now') WHERE id = ? AND revoked_at IS NULL"
  ).bind(invitationId).run();
  return c.json({ invitationId, status: "revoked" });
});

app.post("/v1/sos", async (c) => {
  const parsed = sosInput.safeParse(await c.req.json().catch(() => null));
  if (!parsed.success) return jsonError(c, 400, "INVALID_SOS", "SOS event payload is invalid or location consent is missing.");
  const data = parsed.data;
  const userId = c.get("userId");
  const member = await c.env.DB.prepare(
    "SELECT 1 FROM group_members WHERE group_id = ? AND firebase_uid = ?"
  ).bind(data.groupId, userId).first();
  if (!member) return jsonError(c, 404, "GROUP_NOT_FOUND", "Group not found.");

  const id = crypto.randomUUID();
  const location = data.location;
  const insert = "INSERT INTO sos_events(id, group_id, event_id, actor_uid, device_id, source, device_created_at_ms, " +
    "latitude, longitude, location_accuracy_m, location_captured_at_ms) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
    "ON CONFLICT(group_id, event_id) DO NOTHING";
  const result = await c.env.DB.prepare(insert).bind(
    id, data.groupId, data.eventId, userId, data.deviceId, data.source, data.deviceCreatedAtMs,
    location?.latitude ?? null, location?.longitude ?? null, location?.accuracyM ?? null,
    location?.capturedAtMs ?? null
  ).run();

  if (result.meta.changes === 0) {
    const existing = await c.env.DB.prepare(
      "SELECT id, status, received_at AS receivedAt FROM sos_events WHERE group_id = ? AND event_id = ?"
    ).bind(data.groupId, data.eventId).first();
    return c.json({ event: existing, duplicate: true }, 200);
  }
  return c.json({ event: { id, eventId: data.eventId, status: "accepted" }, duplicate: false }, 201);
});

app.post("/v1/sos/:eventId/acknowledgements", async (c) => {
  const eventId = c.req.param("eventId");
  const userId = c.get("userId");
  const event = await c.env.DB.prepare(
    "SELECT e.id FROM sos_events e JOIN group_members gm ON gm.group_id = e.group_id " +
    "WHERE e.id = ? AND gm.firebase_uid = ?"
  ).bind(eventId, userId).first<{ id: string }>();
  if (!event) return jsonError(c, 404, "EVENT_NOT_FOUND", "Event not found.");
  await c.env.DB.prepare(
    "INSERT INTO sos_acknowledgements(event_id, firebase_uid) VALUES (?, ?) " +
    "ON CONFLICT(event_id, firebase_uid) DO NOTHING"
  ).bind(eventId, userId).run();
  return c.json({ acknowledgement: { eventId, status: "acknowledged" } }, 201);
});

app.get("/v1/sos/:eventId", async (c) => {
  const eventId = c.req.param("eventId");
  const query = "SELECT e.id, e.event_id AS eventId, e.source, e.device_created_at_ms AS deviceCreatedAtMs, " +
    "e.received_at AS receivedAt, e.latitude, e.longitude, e.location_accuracy_m AS locationAccuracyM, " +
    "e.location_captured_at_ms AS locationCapturedAtMs, e.status " +
    "FROM sos_events e JOIN group_members gm ON gm.group_id = e.group_id " +
    "WHERE e.id = ? AND gm.firebase_uid = ?";
  const row = await c.env.DB.prepare(query).bind(eventId, c.get("userId")).first();
  if (!row) return jsonError(c, 404, "EVENT_NOT_FOUND", "Event not found.");
  return c.json({ event: row });
});

app.notFound((c) => jsonError(c, 404, "NOT_FOUND", "Route not found."));
app.onError((_error, c) => jsonError(c, 500, "INTERNAL_ERROR", "Unexpected server error."));

export default app;
export { app };
