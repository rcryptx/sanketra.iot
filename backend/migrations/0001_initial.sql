CREATE TABLE users (
  firebase_uid TEXT PRIMARY KEY,
  created_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%fZ', 'now'))
);
CREATE TABLE groups (
  id TEXT PRIMARY KEY,
  name TEXT NOT NULL CHECK (length(name) BETWEEN 2 AND 60),
  owner_uid TEXT NOT NULL REFERENCES users(firebase_uid),
  max_members INTEGER NOT NULL DEFAULT 20 CHECK (max_members BETWEEN 2 AND 20),
  created_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%fZ', 'now'))
);
CREATE TABLE group_members (
  group_id TEXT NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
  firebase_uid TEXT NOT NULL REFERENCES users(firebase_uid) ON DELETE CASCADE,
  role TEXT NOT NULL CHECK (role IN ('owner', 'admin', 'member')),
  joined_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%fZ', 'now')),
  PRIMARY KEY (group_id, firebase_uid)
);
CREATE TABLE invitations (
  id TEXT PRIMARY KEY,
  group_id TEXT NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
  token_hash TEXT NOT NULL UNIQUE,
  created_by TEXT NOT NULL REFERENCES users(firebase_uid),
  role TEXT NOT NULL DEFAULT 'member' CHECK (role = 'member'),
  expires_at TEXT NOT NULL,
  max_uses INTEGER NOT NULL DEFAULT 1 CHECK (max_uses BETWEEN 1 AND 20),
  uses INTEGER NOT NULL DEFAULT 0 CHECK (uses >= 0),
  revoked_at TEXT
);
CREATE TABLE sos_events (
  id TEXT PRIMARY KEY,
  group_id TEXT NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
  event_id TEXT NOT NULL,
  actor_uid TEXT NOT NULL REFERENCES users(firebase_uid),
  device_id TEXT NOT NULL,
  source TEXT NOT NULL CHECK (source IN ('manual_button', 'gesture', 'custom_pattern', 'phone_app')),
  device_created_at_ms INTEGER NOT NULL CHECK (device_created_at_ms > 0),
  received_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%fZ', 'now')),
  latitude REAL,
  longitude REAL,
  location_accuracy_m REAL,
  location_captured_at_ms INTEGER,
  status TEXT NOT NULL DEFAULT 'accepted' CHECK (status IN ('accepted', 'resolved', 'cancelled')),
  UNIQUE (group_id, event_id),
  CHECK (
    (latitude IS NULL AND longitude IS NULL AND location_accuracy_m IS NULL AND location_captured_at_ms IS NULL)
    OR
    (latitude BETWEEN -90 AND 90 AND longitude BETWEEN -180 AND 180
      AND location_accuracy_m BETWEEN 0 AND 10000 AND location_captured_at_ms > 0)
  )
);
CREATE TABLE sos_acknowledgements (
  event_id TEXT NOT NULL REFERENCES sos_events(id) ON DELETE CASCADE,
  firebase_uid TEXT NOT NULL REFERENCES users(firebase_uid) ON DELETE CASCADE,
  acknowledged_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%fZ', 'now')),
  PRIMARY KEY (event_id, firebase_uid)
);
CREATE INDEX idx_group_members_user ON group_members(firebase_uid);
CREATE INDEX idx_sos_events_group_received ON sos_events(group_id, received_at DESC);
CREATE INDEX idx_invitations_group ON invitations(group_id);
