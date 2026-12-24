import { describe, expect, it } from "vitest";
import { app } from "../src/index";

const env = {
  FIREBASE_PROJECT_ID: "replace-with-firebase-project-id",
  DB: {} as D1Database
};

describe("SANKETRA API foundation", () => {
  it("returns health status without authentication", async () => {
    const response = await app.request("/health", {}, env);
    expect(response.status).toBe(200);
    await expect(response.json()).resolves.toMatchObject({
      service: "sanketra-api",
      status: "ok",
      apiVersion: 1
    });
  });

  it("rejects protected routes without a bearer token", async () => {
    const response = await app.request("/v1/groups", {}, env);
    expect(response.status).toBe(401);
    await expect(response.json()).resolves.toMatchObject({
      error: { code: "AUTH_REQUIRED" }
    });
  });

  it("does not accept an unconfigured Firebase project", async () => {
    const response = await app.request("/v1/groups", {
      headers: { Authorization: "Bearer header.payload.signature" }
    }, env);
    expect(response.status).toBe(503);
    await expect(response.json()).resolves.toMatchObject({
      error: { code: "AUTH_NOT_CONFIGURED" }
    });
  });
});


import { groupInput, sosInput } from "../src/index";

describe("API payload validation", () => {
  it("enforces the trusted-circle size between 2 and 20", () => {
    expect(groupInput.safeParse({ name: "Family", maxMembers: 2 }).success).toBe(true);
    expect(groupInput.safeParse({ name: "Family", maxMembers: 20 }).success).toBe(true);
    expect(groupInput.safeParse({ name: "Family", maxMembers: 1 }).success).toBe(false);
    expect(groupInput.safeParse({ name: "Family", maxMembers: 21 }).success).toBe(false);
  });

  it("rejects precise location unless explicit consent is true", () => {
    const payload = {
      groupId: "123e4567-e89b-12d3-a456-426614174000",
      eventId: "123e4567-e89b-12d3-a456-426614174001",
      deviceId: "phone-001",
      source: "phone_app",
      deviceCreatedAtMs: Date.now() - 1000,
      location: {
        latitude: 28.4744,
        longitude: 77.504,
        accuracyM: 25,
        capturedAtMs: Date.now() - 1000
      }
    };
    expect(sosInput.safeParse(payload).success).toBe(false);
    expect(sosInput.safeParse({ ...payload, locationConsent: true }).success).toBe(true);
  });

  it("rejects out-of-range coordinates and unknown event sources", () => {
    const base = {
      groupId: "123e4567-e89b-12d3-a456-426614174000",
      eventId: "123e4567-e89b-12d3-a456-426614174001",
      deviceId: "wearable-001",
      source: "gesture",
      deviceCreatedAtMs: 1798123456789
    };
    expect(sosInput.safeParse({ ...base, locationConsent: true, location: {
      latitude: 120, longitude: 77, accuracyM: 10, capturedAtMs: 1798123456789
    }}).success).toBe(false);
    expect(sosInput.safeParse({ ...base, source: "unknown" }).success).toBe(false);
  });
});
