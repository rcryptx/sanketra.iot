# SANKETRA Android Design System

## Product reading
A personal safety and trusted-circle communication app for people who may be stressed, moving, interrupted, offline, or using the app one-handed. Android-first, built with Kotlin and Jetpack Compose Material 3.

## Product thesis
The first screen must make emergency readiness and the manual SOS action immediately clear. The app must never imply that an alert reached another person unless the backend confirms delivery.

## Product principles
1. **Safety before engagement.** SOS remains independent from chat, media, and calls.
2. **Truthful states.** Implemented, local-only, queued, delivered, failed, and planned are distinct states.
3. **Privacy by default.** Circle-scoped sharing; location is incident-scoped and requested only when needed.
4. **Recoverable by design.** Local SOS persistence first; network work uses a durable outbox and explicit retry state.
5. **Low-cost and replaceable infrastructure.** Prefer free/open-source components, but never promise unlimited free calling, relay, storage, or push.
6. **Android-native behavior.** Material 3 controls, system back, edge-to-edge insets, TalkBack labels, and adaptive navigation.

## Voice
- Precise
- Calm
- Human

Use short, direct copy. In emergency, permission, privacy, or failure states, avoid jokes, exclamation marks, hype, and vague reassurance.

## Navigation direction
Future target destinations (not all implemented):
- Home: emergency readiness, SOS, active incident.
- Chats: direct and trusted-circle conversations.
- Calls: audio/video call history and active calls.
- Circles: membership, invitations, privacy, stories.
- Devices: wearable pairing, status, firmware and trigger configuration.
- Profile/Settings: account, privacy, permissions, storage and help.

For compact Android windows use a labeled Material navigation bar when these destinations become available. For medium/expanded windows use an adaptive navigation rail. Do not expose a destination as functional until its underlying flow exists. Existing prototype navigation remains authoritative until each destination is implemented.

## Home screen
- One job: show the current safety prototype state and offer the manual SOS demonstration.
- Signature: a clear emergency-readiness panel with a single high-priority SOS action.
- State copy must explicitly say local-only and must not imply remote delivery.
- Keep prototype details secondary.

## Color roles
Use the existing SANKETRA dark slate and teal palette as the static brand scheme. Red/error is reserved for emergency/destructive meaning; amber is reserved for warnings/planned states.

| Role | Dark | Light |
|---|---|---|
| Background | #0B0F14 | #F6F8FA |
| Surface | #111820 | #FFFFFF |
| Primary | #2DD4BF | #0F766E |
| On primary | #042622 | #FFFFFF |
| Secondary | #7FA6C9 | #496B89 |
| Warning | #F59E0B | #8A4B00 |
| Main text | #E6EDF5 | #111820 |
| Supporting text | #9AAABB | #4A5A6A |

Use Material color roles rather than raw colors in components. Validate contrast on real rendered screens in both themes before release.

## Shape, spacing and type
- 4dp spacing base; common gaps 8, 12, 16, 24, 32dp.
- Controls and cards use a restrained 12–16dp radius; pills only for status labels.
- Use Material 3 type roles and scalable sp.
- Minimum interactive target: 48x48dp; keep at least 8dp between adjacent targets.
- Avoid nested cards, decorative gradients, pulsing indicators, and repeated entrance animations.

## Interaction and accessibility
- Preserve Android system back and predictive back.
- Every icon-only action has a meaningful content description.
- Status is expressed with text and icon, never color alone.
- Support TalkBack, font scaling, display scaling, gesture and three-button navigation.
- Ask permissions only when the user invokes the related feature and explain the benefit first.
- Every data region must define loading, empty, error, and populated states.
- Respect system animation preferences; motion is short and functional.

## Safety state language
- **Local only:** stored on this device; no one else has been notified.
- **Queued:** waiting to send; not delivered.
- **Delivered:** only after backend/server confirmation.
- **Failed:** not delivered; offer a retry or alternate action.
- **Planned:** not implemented in this build.

## Adaptive behavior
Design compact width first. At medium and expanded widths, constrain content width and use a navigation rail or multi-pane layout only when the destinations are implemented. Do not stretch phone content across a tablet window.

## Verification checklist
- [ ] 320dp compact width and common Android phone widths.
- [ ] Largest system font and display size.
- [ ] Light and dark themes.
- [ ] TalkBack labels, traversal order and focus.
- [ ] 48dp targets and 8dp spacing.
- [ ] Gesture and three-button navigation.
- [ ] Permission denied, location off, timeout and retry states.
- [ ] Offline and interrupted SOS behavior.
- [ ] Actual screenshots inspected on a physical device.
- [ ] No planned capability is represented as live.
