<p align="center"><img src="docs/icon.png" width="128" alt="RingConn Sleep icon: a sleeping ring under a crescent moon"></p>

# RingConn Sleep 💍💤

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-purple.svg?style=flat&logo=kotlin)](https://kotlinlang.org)
[![Android](https://img.shields.io/badge/Android-API%2028%2B-green.svg?style=flat&logo=android)](https://developer.android.com)
[![Jetpack Compose](https://img.shields.io/badge/Compose-Material%203%20Expressive-blue.svg?style=flat&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Health Connect](https://img.shields.io/badge/Health%20Connect-1.1.0--alpha11-teal.svg?style=flat&logo=googlefit)](https://developer.android.com/guide/health-and-fitness/health-connect)

**RingConn Sleep v2.0** is a standalone, local-first, privacy-focused Android sleep tracker, smart alarm, and biometric recovery suite built directly for the **RingConn Gen 2** smart ring over Bluetooth Low Energy (BLE).

It decodes all biometric telemetry completely on-device without cloud accounts or third-party bridges, detects light-sleep wake windows for gentle Smart Alarms, diagnoses sleep debt and circadian weak points, broadcasts live Heart Rate to Peloton/Zwift fitness equipment, and exports staged sleep & vitals directly to **Google Health Connect**.

---

## 🌟 Key Features

- **🔒 100% Local-First & Private**: Direct BLE GATT connection to your RingConn ring. No cloud accounts, no vendor servers, and no telemetry tracking.
- **⚡ On-Device Cryptographic Authentication**: Implements national SM3 (GB/T 32905) challenge-response authentication (`RingAuth`) to pair and unlock the ring offline.
- **⏰ Ring-Driven Smart Alarms**:
  - **Light-Sleep Smart Wake Window**: Polls RingConn sleep epochs and motion signals during your configurable pre-alarm window (`SmartWakeEvaluator`) to wake you gently in light sleep before your hard deadline.
  - **Flexible Scheduling**: Recurring weekdays/weekends, specific calendar dates, sleep-cycle target duration timers, and 20/45/90-minute Power Naps.
  - **Gentle Sunrise & Audio/Haptics**: Full-screen Material 3 Expressive ringing UI over lock screen (`AlarmRingingActivity`), gentle volume fade-in, customizable vibration patterns, DND-bypassing alarm channel, bedtime wind-down reminders, and snooze/skip-next controls.
- **🧠 Sleep Insights & Weak-Point Diagnostics**:
  - **5-Pillar Readiness Breakdown**: Evaluates *Sleep Duration*, *Schedule Consistency*, *Deep & REM Depth*, *Sleep Continuity*, and *Biometric Recovery* (`SleepInsightsEngine`) synced directly with your personal Goal targets.
  - **Prioritized Weak-Point Diagnostics**: Pinpoints sleep debt, circadian drift, weekend social jetlag, low deep/REM sleep, long sleep latency, fragmentation, elevated nocturnal HR, suppressed HRV, and SpO₂ dips with actionable tips.
  - **7-Day Sleep Debt & Circadian Consistency Charts**: Visualizes daily sleep surplus/deficit and weekday vs. weekend midpoint shifts.
- **📊 Hypnogram & Nocturnal Biometrics**:
  - Interactive Canvas-rendered **stepped hypnogram** (Awake, REM, Light, Deep) with a **tap-to-inspect scrubber** down to 2.5-minute epochs (Stage, HR, HRV RMSSD, SpO₂, Respiratory Rate, Motion).
  - Overnight Heart Rate dip curve, SpO₂ stability graph, and accurate non-awake sleep duration calculation.
  - **Sleep Detection Controls**: *Automatic* (overnight + naps), *Overnight only*, or *Manual* (**Start / Stop Sleep**) with *Relaxed*, *Balanced*, or *Strict* sensitivity and manual session editing/deletion.
- **🎯 Biometric Goals & Streaks**:
  - Configurable targets for Sleep Duration, Deep Sleep %, Resting HR floor, HRV Recovery, Daily Steps, Bedtime Consistency, and SpO₂ floor (`GoalEngine`) with streak tracking and milestone badges.
- **🫀 Local-First Google Health Connect Export**:
  - Exports `SleepSessionRecord` (staged Awake/Light/Deep/REM hypnograms), `HeartRateRecord`, `HeartRateVariabilityRmssdRecord`, `OxygenSaturationRecord`, `RespiratoryRateRecord`, `BodyTemperatureRecord`, and 15-minute `StepsRecord` buckets.
  - Includes Health Connect source diagnostics and one-tap **Rebuild sleep history**.
- **🚴 Peloton / BLE Heart Rate Broadcast**:
  - Acts as a standard Bluetooth LE Heart Rate Service (`0x180D`) peripheral (`HrBroadcastService` / `HrBroadcastManager`) to stream real-time RingConn BPM to Peloton, Zwift, and compatible gym equipment.
- **🎨 Material 3 Expressive UI**:
  - Spring-driven animations, organic `MaterialShapes`, wavy indicators, Light & Dark themes, prioritized RingConn BLE scanner, and real-time hex packet diagnostics.

---

## 🛠️ RingConn BLE Protocol Overview

RingConn Sleep communicates directly with the RingConn Gen 2 over custom BLE GATT characteristics:

### 1. GATT Architecture
- **Primary Data Service**: `8327ad99-2d87-4a22-a8ce-6dd7971c0437`
- **Notify Characteristic**: `8327ad97-2d87-4a22-a8ce-6dd7971c0437` (CCCD `0x2902`)
- **Write Characteristic**: `8327ad98-2d87-4a22-a8ce-6dd7971c0437` (`WRITE_TYPE_NO_RESPONSE`)

### 2. SM3 Challenge-Response Authentication
When notifications are enabled, host writes `01 00 00` and receives challenge frame `81 00 <challenge> <xor>`:
$$V = \text{MAC}[3] \oplus \text{MAC}[4] \oplus \text{MAC}[5]$$
$$\text{response} = \text{SM3}([V, \text{challenge}])[29..31]$$
Host responds with `01 01 <r0> <r1> <r2> 00` to unlock live and historical data streaming (`81 01 00 80`).

### 3. Descriptor Frames (`0x10` / `0x87`) & History Drain (`0x4C`)
- **Descriptors**: Battery %, charger/wear/sport state byte, 15-minute step counter, dual-channel skin temperature ($0.1^\circ\text{C}$), battery voltage (mV), and charging case status.
- **23-Byte History Epochs (`0x4C`)**: 150-second epochs across **Channel `0x00`** (Sleep) and **Channel `0x03`** (All-Day) containing HR (BPM), HRV RMSSD (ms), optical confidence, respiratory rate ($\times 8$), SpO₂ %, and five 30-second motion bins. Every page is persisted to Room before sending its destructive ACK (`0x4C` / `0x47` / `0x4D`).

---

## 🏗️ Architecture & Project Structure

```text
SleepAsRingConn/
├── app/
│   ├── src/main/java/com/randallengineering/sleepasringconn/
│   │   ├── MainActivity.kt                  # Compose root, navigation & runtime permissions
│   │   ├── SleepAsRingConnApp.kt            # Application init, alarm reschedule & HC sync setup
│   │   ├── alarm/
│   │   │   ├── AlarmRingingActivity.kt      # Lock-screen Material 3 Expressive ringing UI
│   │   │   ├── AlarmRingingService.kt       # Smart wake window monitor, audio fade & haptics
│   │   │   ├── AlarmScheduler.kt            # Exact/AlarmClock scheduling & snooze management
│   │   │   ├── AlarmTimeCalculator.kt       # DST-safe trigger, smart window & skip math
│   │   │   ├── AlarmReceiver.kt             # Alarm/window/snooze/dismiss broadcast handler
│   │   │   ├── BootRescheduleReceiver.kt    # Boot, timezone & app-update alarm restoration
│   │   │   └── SmartAlarmModels.kt          # SmartWakeEvaluator light-sleep wake logic
│   │   ├── analytics/
│   │   │   ├── SleepDetectionConfig.kt      # Sensitivity & detection mode presets
│   │   │   ├── SleepInsightsEngine.kt       # 5-pillar scoring, sleep debt, jetlag & weak points
│   │   │   └── SleepStagingEngine.kt        # Epoch hypnogram classifier & sleep scoring
│   │   ├── ble/
│   │   │   ├── BleConnectionManager.kt      # GATT lifecycle, supervisor, drains & live vitals
│   │   │   ├── GattTransport.kt             # Serialized GATT queue & bond management
│   │   │   └── HrBroadcastManager.kt        # BLE Heart Rate Service (0x180D) peripheral
│   │   ├── data/
│   │   │   ├── AppDatabase.kt               # Room database (v4), DAOs & migrations
│   │   │   ├── Entities.kt                  # Epochs, DeviceStatus, SleepSessions, SmartAlarms
│   │   │   ├── SleepDetectionPreferences.kt # Detection mode, sensitivity & manual session state
│   │   │   └── SleepSessionManager.kt       # Sleep session rebuilding, edits & deletion tracking
│   │   ├── goals/
│   │   │   ├── GoalEngine.kt                # 7-day goal compliance, streaks & milestone badges
│   │   │   ├── GoalModels.kt                # GoalType definitions & formatting
│   │   │   └── GoalPreferences.kt           # SharedPreferences target persistence
│   │   ├── healthconnect/
│   │   │   ├── HealthConnectManager.kt      # Staged sleep & biometric Health Connect writer
│   │   │   ├── HealthConnectExporter.kt     # Incremental export coordinator
│   │   │   └── HealthConnectSyncScheduler.kt# Periodic WorkManager sync
│   │   ├── protocol/
│   │   │   ├── SM3.kt, RingAuth.kt          # Offline SM3 challenge-response auth
│   │   │   ├── RingProtocol.kt              # Command builders & XOR checksums
│   │   │   ├── BulkRecord.kt                # 0x4C page & 23-byte epoch parser
│   │   │   ├── DeviceStatus.kt              # 0x10 / 0x87 descriptor parser
│   │   │   └── LiveSample.kt, LiveHrSettler.kt, SportRecord.kt, StepAccumulator.kt
│   │   ├── sensor/
│   │   │   └── MotionSensorManager.kt       # Fresh ring motion state & decay visualiser
│   │   ├── service/
│   │   │   ├── RingSyncService.kt           # Connected-device background sync service
│   │   │   └── HrBroadcastService.kt        # Peloton / fitness BLE HR broadcast service
│   │   ├── update/
│   │   │   └── AppUpdater.kt                # In-app GitHub Releases APK updater
│   │   └── ui/
│   │       ├── screens/                     # Sleep, Insights, Alarms, Ring Hub & Diagnostics
│   │       ├── components/                  # Material 3 Expressive UI components
│   │       └── theme/                       # Material 3 color, typography & shape tokens
│   └── src/test/java/com/randallengineering/sleepasringconn/
│       └── ...                              # Protocol, Staging, Insights & Smart Alarm tests
├── gradle/
│   └── libs.versions.toml
├── build.gradle.kts
└── settings.gradle.kts
```

---

## 📦 Getting Builds

- **Every pull request**: the *PR Build & Auto-merge* workflow runs unit tests, builds the APK, and comments on the PR with a download link.
- **Every merge to `main`**: the *Build & Release APK* workflow publishes a GitHub Release with the signed APK attached.
- **In-app updates**: *Ring Hub → App Updates* checks the latest GitHub Release, downloads the APK, verifies its package signature/ID, and hands it to the Android installer.
- **Consistent sideload signing**: All builds share `app/signing/sideload.keystore` with monotonically increasing `versionCode`, allowing seamless upgrades without losing local Room sleep history.

---

## 💻 Building from Source

### Prerequisites
- Android Studio Ladybug / Meerkat or newer
- JDK 17+
- Android SDK 35 (Android 15) with platform-tools / `adb`

### Build & Test
```bash
# Clone the repository
git clone https://github.com/Flexingg/SleepAsRingConn-.git
cd SleepAsRingConn-

# Run unit test suite
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Install via ADB to a connected device
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## 🤝 Acknowledgments

- Reverse-engineering research and insights from the [OpenCircuit](https://github.com/perezjuanj/OpenCircuit) project.
- Connection and sync patterns informed by [RingLink](https://github.com/zazaulola/ringlink) and [RingConn-Gen-2-Android](https://github.com/Arkabas/RingConn-Gen-2-Android) (serialized GATT writes, bonding, destructive-ACK handling, and 4-hour counter anchors).
- [Google Health Connect](https://developer.android.com/guide/health-and-fitness/health-connect) for on-device health data standardization.

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).
