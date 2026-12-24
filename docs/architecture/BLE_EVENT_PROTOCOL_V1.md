# SANKETRA BLE event protocol v1

**Status:** Android codec implemented and unit-tested. Firmware encoder, authenticated BLE transport, pairing, and hardware-in-loop tests are not yet implemented.

## GATT contract

| Item | UUID | Purpose |
|---|---|---|
| Primary service | 7b6a0001-8f2d-4a7e-9c31-5a6b7c8d9000 | SANKETRA wearable service |
| SOS event characteristic | 7b6a0002-8f2d-4a7e-9c31-5a6b7c8d9000 | Wearable-to-phone SOS indication |
| Device info characteristic | 7b6a0003-8f2d-4a7e-9c31-5a6b7c8d9000 | Firmware/device metadata (future) |
| Control characteristic | 7b6a0004-8f2d-4a7e-9c31-5a6b7c8d9000 | ACK/configuration (future; authenticated writes only) |

UUIDs are reserved for the SANKETRA v1 interface. Firmware and Android must use exactly these values.

## SOS frame v1

Fixed length: **30 bytes**, network/big-endian order.

| Offset | Length | Field | Rule |
|---:|---:|---|---|
| 0 | 2 | Magic | ASCII SK |
| 2 | 1 | Version | 1 |
| 3 | 1 | Source | 1 button, 2 gesture, 3 custom pattern |
| 4 | 1 | Flags | Reserved bit field; v1 receivers preserve but do not interpret |
| 5 | 1 | Reserved | Must be zero |
| 6 | 16 | Event ID | UUID, most-significant then least-significant 64-bit words |
| 22 | 8 | Device timestamp | UTC epoch milliseconds, positive signed 64-bit integer |

The Android implementation is WearableSosPacket. It rejects unknown versions/sources, wrong lengths, invalid marker, non-zero reserved byte, and non-positive timestamps.

## Required receiver behaviour

1. Accept a packet only from a paired/authenticated device after the BLE security policy is implemented.
2. Validate exact frame length and schema version.
3. Deduplicate by (device_id, event_id); never create a second incident for a retransmission.
4. Persist the local incident before reporting it as received by phone.
5. Send an ACK only after durable local persistence.
6. If the phone is offline, retain the incident in the durable outbox; do not claim remote delivery.
7. Never trust wearable wall-clock time as the server receipt time. Preserve both device time and phone/server receipt times.
8. Treat location as optional and obtain it from the phone only under explicit user permission.

## Security gates

- BLE pairing/bonding and encrypted characteristic permissions must be selected and tested before real wearable SOS is accepted.
- Device identity must be bound to the authenticated account; an advertised name or UUID is not proof of identity.
- Add replay protection using event IDs and bounded event-age policy; retain deduplication state across process restarts.
- Do not add secrets or backend credentials to firmware or APK.
- No range, coded-PHY, delivery, or emergency-response guarantee is implied by this contract.
