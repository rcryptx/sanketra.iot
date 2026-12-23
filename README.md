# SANKETRA

**SANKETRA** (*Sanket + Netra*) is a wearable-based personal safety and emergency alert system designed to pair a low-cost hardware wearable with a native Android companion application.

> **Safety disclaimer:** This is an early Phase 2 Android prototype. It supports a local manual SOS countdown, on-demand phone location capture, and on-device event history only. It does not pair with wearable hardware or send alerts to trusted contacts or emergency services. Do not rely on this prototype for personal safety or emergency response.

## Current Android prototype

- Kotlin 2.1.10, Jetpack Compose, Material 3, MVVM, StateFlow, and Navigation Compose.
- Manual SOS trigger with a five-second cancellation countdown.
- A completed countdown creates a local history event only. It does not send a message, make a call, or contact anyone.
- Phone location is requested only after the user taps the location control and grants Android runtime permission.
- Location requests use Android LocationManager, a 20-second timeout, and explicit permission/provider/failure states.
- Local event history uses app-private SharedPreferences and retains at most 50 events, newest first.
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

**Current phase:** Phase 2 - Manual SOS, phone location, and local history.

| Capability | Status | Notes |
| --- | --- | --- |
| Android application foundation | Implemented | Kotlin, Compose, MVVM, Navigation Compose |
| Manual SOS countdown | Implemented | Five seconds; cancellation prevents event creation |
| On-demand phone location | Implemented | Runtime permission, provider checks, 20-second timeout |
| Local SOS history | Implemented | App-private SharedPreferences; maximum 50 events |
| Unit tests | Passed (7/7) | Countdown rules, location freshness, and history policy |
| On-device instrumentation tests | Passed (2/2) | Redmi 17 5G: history persistence, nullable coordinates, and 50-event cap |
| ESP32 firmware and gesture detection | Planned | Not implemented |
| BLE wearable connectivity | Planned | Not implemented |
| Backend and trusted groups | Planned | Not implemented |
| Remote SOS alert delivery | Planned | Not implemented |
| Emergency-service integration | Planned | Not implemented |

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
- Location is captured on demand, not continuously. It depends on Android permissions and an enabled location provider. A captured fix is associated with an SOS event only if it is no more than two minutes old.
- Location acquisition, GPS accuracy, and physical-device acceptance must be confirmed on the actual handset.
- The two Android instrumentation tests passed on the connected Redmi 17 5G. They verify local history persistence and retention policy; they do not automate the app UI or verify the full manual SOS/GPS interaction flow.
- Debug signing is used. Release signing, security review, backend controls, and end-to-end wearable testing are future work.
