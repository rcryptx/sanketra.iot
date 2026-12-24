# SANKETRA

**SANKETRA** (*Sanket + Netra*) is a wearable-based personal safety and emergency alert system designed to pair a low-cost hardware wearable with a native Android companion application.

> **Safety disclaimer:** This is an early Phase 2 Android prototype. It supports a local manual SOS countdown, on-demand phone location capture, and on-device event history only. It does not pair with wearable hardware or send alerts to trusted contacts or emergency services. Do not rely on this prototype for personal safety or emergency response.

## Current Android prototype

- Kotlin 2.1.10, Jetpack Compose, Material 3, MVVM, StateFlow, and Navigation Compose.
- Manual SOS trigger with a five-second cancellation countdown.
- A completed countdown creates a durable local history event only. It does not send a message, make a call, or contact anyone. Leaving the SOS screen or backgrounding the app cancels the prototype countdown so its cancellation control remains available.
- Phone location is requested only after the user taps the location control and grants Android runtime permission.
- Location requests use Android LocationManager, a 20-second timeout, and explicit permission/provider/failure states. A fix is accepted only when its provider measurement time is no more than two minutes old and reported accuracy is 100 m or better. Measurement time and accuracy are retained with the local event. Disabling the selected provider during a request returns a provider-disabled state immediately.
- Local event history uses Room (SQLite) and retains at most 50 events, newest first. A one-time migration imports existing SharedPreferences events; malformed individual entries are skipped, while an unreadable legacy document is backed up and migration fails closed instead of silently overwriting history. Event writes complete in a database transaction before the UI reports the local event as recorded.
- No background location tracking, backend, paid API, wearable pairing, or remote alert delivery is implemented.

## Prototype hardware target

| Component | Intended role | Current status |
| --- | --- | --- |
| ESP32-C3 | Microcontroller with BLE capability | Planned |
| MPU6050 | 6-axis motion sensor | Planned |
| Manual SOS button | Physical trigger | Planned |
| Buzzer | Local audible feedback | Planned |
| LED | Local visual feedback | Planned |

Firmware and physical BLE communication are not included in this Android repository.

## Development status

**Current phase:** Phase 2 - Manual SOS, phone location, Room-backed local history, and code-review remediation.

| Capability | Status | Notes |
| --- | --- | --- |
| Android application foundation | Implemented | Kotlin, Compose, MVVM, Navigation Compose |
| Manual SOS countdown | Implemented | Five seconds; cancellation prevents event creation |
| On-demand phone location | Implemented | Runtime permission, provider checks, 20-second timeout |
| Local SOS history | Implemented | Room/SQLite; maximum 50 events; legacy SharedPreferences migration |
| Unit tests | Passed (7/7) | Countdown rules, location freshness, and history policy |
| Android instrumentation tests | Passed (4/4) | Redmi 17 5G: Room persistence with metadata, nullable coordinates, 50-event cap, legacy migration, malformed-row recovery, and corrupt-source backup |
| ESP32 firmware and gesture detection | Planned | Not implemented |
| BLE wearable connectivity | Planned | Not implemented |
| Backend and trusted groups | Planned | Not implemented |
| Remote SOS alert delivery | Planned | Not implemented |
| Emergency-service integration | Planned | Not implemented |

## Code review remediation

- Qodo findings from PR #1 (9 findings) and PR #2 (1 finding) were reviewed together. Fixes cover durable Room transactions, legacy-history recovery, permission recovery through app settings, countdown cancellation when the screen stops, location timestamp/accuracy validation, preservation and stale-state display of prior fixes, provider-disable handling, and scalable Home button heights.
- The original Android product-design spec encoding and stale working-tree note were repaired.
- CodeRabbit did not run an automatic code review on either PR; its bot says the repository has fewer than 10 stars and offers a manual trigger. No CodeRabbit findings were generated at the time of this update.
- Latest verification: debug build, 7/7 JVM unit tests, Android test APK build, 4/4 connected Redmi 17 5G instrumentation tests, and lint with 0 errors.

## Build requirements

- JDK 17
- Android SDK Platform 35 and Build Tools 35.x
- Android SDK Platform-Tools (`adb`)
- Gradle Wrapper 8.11.1 (included)

## Build and test (Windows PowerShell)

```powershell
# Build the debug APK and Android test APK; run local unit tests
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest

# Run instrumented tests on an authorized Android device
.\gradlew.bat :app:connectedDebugAndroidTest
```

Debug APK:

```text
app\build\outputs\apk\debug\app-debug.apk
```

## Install on Android

1. Enable Developer Options and USB Debugging.
2. Connect the phone and authorize the computer.
3. On Xiaomi/Redmi devices, allow app installation over USB in Developer Options if the device blocks ADB installation.
4. Install and launch:

```powershell
adb devices
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## Technical limitations and safety

- This build is a local demonstration, not a production emergency-response system.
- Countdown completion records a local event only. No alert is sent to another person.
- Location is captured on demand, not continuously. It depends on Android permissions and an enabled location provider. A fix is attached only if its actual measurement time is no more than two minutes old and its reported accuracy is 100 m or better. A failed refresh preserves the previous fix; stale fixes are visibly marked and are not attached to an SOS event.
- Location acquisition, GPS accuracy, and physical-device acceptance must be confirmed on the actual handset.
- The previous SharedPreferences implementation had two instrumentation tests pass on Redmi 17 5G. The current Room migration passed all four instrumentation tests on the connected Redmi 17 5G. These tests do not automate the full manual SOS/GPS UI flow.
- Debug signing is used. Release signing, security review, backend controls, and end-to-end wearable testing are future work.
