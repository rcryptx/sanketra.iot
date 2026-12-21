# SANKETRA

**SANKETRA** (*Sanket + Netra*) is a wearable-based personal safety and emergency alert system designed to pair a low-cost hardware wearable with a native Android companion application.

> **Safety Disclaimer:** This repository currently contains an early **Phase 1 Android application foundation** only. It does **not** detect distress, pair with wearable hardware, read phone GPS coordinates, store trusted contacts, or send SOS alerts to anyone or any emergency service. **Do not rely on this build for personal safety or emergency response.**

---

## Problem Statement & Objectives

During an acute safety incident, unlocking a smartphone and navigating multiple menus to call for help can be slow or impossible. Even when mobile data is unavailable, immediate local feedback (audible and visual) can deter escalation and confirm that a trigger was registered.

Project objectives:
1. Build a dedicated wearable prototype capable of immediate, **internet-independent** local feedback (buzzer and LED) triggered manually or via calibrated motion rules.
2. Provide a clean, maintainable native Android companion app (built in Kotlin and Jetpack Compose) to serve as the future interface for device status, location sharing, and alert workflows.
3. Keep the architecture transparent, modular, and free of unnecessary dependencies or paid APIs during early prototyping.

---

## Current Prototype Hardware Architecture

The first planned hardware prototype consists of:

| Component | Role |
| --- | --- |
| **ESP32-C3** | Primary microcontroller (with BLE capability for future phone pairing) |
| **MPU6050** | 6-axis accelerometer/gyroscope for a **calibrated deterministic rule-based** gesture detection approach |
| **Manual SOS Button** | Physical push-button trigger for direct activation |
| **Buzzer** | Local audible alert feedback (**does not depend on internet connectivity**) |
| **LED** | Local visual status/alert feedback (**does not depend on internet connectivity**) |

> **Note:** Firmware source code and physical BLE communication with the Android app are not yet included in this repository.

---

## Android Application Architecture

The Android app (`com.sanketra.app`) follows a beginner-friendly, modular **MVVM** layout:

- **Language:** Kotlin (`2.1.10`)
- **UI Toolkit:** Jetpack Compose (`compose-bom:2025.02.00`) + Material 3 (dark mode default)
- **Architecture:** MVVM (`UiState` data classes + `ViewModel` + `StateFlow` collected with `collectAsStateWithLifecycle`)
- **Navigation:** Navigation Compose (`2.8.8`) with explicit routes (`Home` → `PrototypeStatus`)
- **Build System:** Gradle Kotlin DSL (`8.11.1`) + Version Catalog (`gradle/libs.versions.toml`), AGP `8.9.1`
- **SDK Targets:** `minSdk = 26` (Android 8.0), `targetSdk = 35`, `compileSdk = 35`
- **Persistence (planned, not added yet):** Room and DataStore will be added only in later phases when real schemas and preferences exist.

---

## Current Development Status

**Current Stage:** `Phase 1 — Project Foundation` (verified debug build)

### Implemented vs. Planned Features

| Capability | Status | Notes |
| --- | --- | --- |
| Native Android Gradle Kotlin DSL project (`com.sanketra.app`) | **Implemented** | Builds cleanly with Gradle Wrapper `8.11.1` |
| Material 3 theme (dark mode default) | **Implemented** | Deep slate surfaces, teal primary accent, amber status notices |
| MVVM structure & `MainActivity` / `SanketraApplication` | **Implemented** | Read-only `HomeViewModel` and `PrototypeStatusViewModel` |
| Basic Navigation Compose foundation | **Implemented** | `Home` screen and `Hardware & Roadmap` screen |
| Truthful prototype status UI | **Implemented** | Explicitly marks unbuilt features as planned |
| ESP32-C3 / MPU6050 firmware & rule-based gesture detection | **Planned** | Hardware prototype target; not in this repo yet |
| BLE wearable connectivity | **Planned** | Not implemented |
| Phone GPS location reading | **Planned** | Not implemented |
| Room local storage & DataStore preferences | **Planned** | Dependencies intentionally omitted in Phase 1 |
| Backend services & user authentication | **Planned** | Not implemented |
| Trusted groups & remote SOS alert delivery | **Planned** | Not implemented |
| Emergency-service integration | **Planned** | Not implemented |

---

## Prerequisites & Environment Setup

This project can be built entirely from the command line without Android Studio:

- **JDK 17** (for example, Eclipse Temurin JDK 17 via `winget`: `EclipseAdoptium.Temurin.17.JDK`)
- **Android SDK Command-Line Tools**
- **Android SDK Platform 35** (`platforms/android-35`)
- **Android SDK Build-Tools 35.x** (`build-tools/35.0.0` / `35.0.1`)
- **Android SDK Platform-Tools** (`platform-tools`, provides `adb`)

### Environment Variables (Windows User Scope)

Set the following (adjust paths if your installation differs):
- `JAVA_HOME`: e.g., `C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot`
- `ANDROID_HOME`: e.g., `C:\Users\<username>\AppData\Local\Android\Sdk`
- Add `%JAVA_HOME%\bin`, `%ANDROID_HOME%\cmdline-tools\latest\bin`, and `%ANDROID_HOME%\platform-tools` to `PATH`.

Create a local, git-ignored `local.properties` file in the repository root (escaped backslashes on Windows):

```properties
sdk.dir=C:\\Users\\<username>\\AppData\\Local\\Android\\Sdk
```

---

## Build Instructions (Windows PowerShell)

From the repository root:

```powershell
# Verify Java and Gradle wrapper
java -version
.\gradlew.bat --version

# Build the debug APK
.\gradlew.bat assembleDebug
```

Generated debug APK output:

```
app\build\outputs\apk\debug\app-debug.apk
```

---

## Installing the Debug APK via `adb`

1. Enable **Developer Options** and **USB Debugging** on your Android device (Android 8.0 / API 26 or newer).
2. Connect the device via USB and confirm it is authorized:

```powershell
adb devices
```

3. Install (or reinstall) the debug APK:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

4. Launch **SANKETRA** from the app drawer.

---

## Repository Structure

```text
sanketra.iot/
├── .gitignore
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/sanketra/app/
        │   ├── SanketraApplication.kt
        │   ├── MainActivity.kt
        │   ├── data/
        │   │   └── README.md
        │   ├── model/
        │   │   └── PrototypeModels.kt
        │   ├── navigation/
        │   │   ├── SanketraRoute.kt
        │   │   └── SanketraNavHost.kt
        │   └── ui/
        │       ├── components/
        │       │   └── StatusCard.kt
        │       ├── theme/
        │       │   ├── Color.kt
        │       │   ├── Theme.kt
        │       │   └── Type.kt
        │       └── screens/
        │           ├── home/
        │           │   ├── HomeScreen.kt
        │           │   ├── HomeUiState.kt
        │           │   └── HomeViewModel.kt
        │           └── status/
        │               ├── PrototypeStatusScreen.kt
        │               ├── PrototypeStatusUiState.kt
        │               └── PrototypeStatusViewModel.kt
        └── res/
            ├── drawable/
            │   ├── ic_launcher_background.xml
            │   ├── ic_launcher_foreground.xml
            │   └── ic_sanketra_mark.xml
            ├── mipmap-anydpi-v26/
            │   ├── ic_launcher.xml
            │   └── ic_launcher_round.xml
            └── values/
                ├── strings.xml
                └── themes.xml
```

---

## Technical Limitations

- **No active safety functionality:** The current APK only displays static, honest project status and hardware roadmap screens.
- **No automated test suite yet:** Unit and UI tests will be added alongside real business logic in future phases.
- **Debug build only:** Release signing is not configured; no keystores or secrets are stored in this repository.
- **SDK XML warning on AGP `8.9.1`:** Pairing newer Android Command-Line Tools (`24.0`) with AGP `8.9.1` emits a non-blocking warning about SDK XML version 4 vs. 3 during Gradle builds.
