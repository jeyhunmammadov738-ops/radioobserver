# Radio Observer

A local-first, receive-only Android app that shows the Wi-Fi access points and Bluetooth Low
Energy (BLE) advertisements your phone can already hear. It collects no telemetry, has no
account, no backend and no network code. Everything stays on the device unless you
explicitly export a file.

- Package: `com.hjinlabs.radioobserver` (min SDK 29, target SDK 35)
- UI languages: English (default) and Turkish. The app follows the system language.
- License: see [LICENSE](LICENSE). Attribution: see [NOTICE.md](NOTICE.md).

## Architecture

| Module | Purpose |
| --- | --- |
| `:core:radio` | Pure Kotlin/JVM, no `android.*` imports. Domain models, BLE advertisement parser, manufacturer and device-family classifier, Wi-Fi access-point classifier, RSSI signal categories, observation store, history, analysis groups, filters, CSV/JSON export. Covered by device-free unit tests. |
| `:app` | Jetpack Compose UI and thin Android adapters (BLE scanner, Wi-Fi scan-result reader, permission gateway, app-private file storage, Storage Access Framework export). |

Design rules that the code and tests enforce:

- **Zero telemetry.** The app declares no `INTERNET` permission and has no upload path.
- **Memory first.** Live observations live in memory and are erased when the session ends.
- **Opt-in history.** Saving observations to local History is off by default. When on, it
  writes to an app-private file on the device. Wi-Fi network names have a separate,
  default-off switch. Raw BSSID/MAC values are never stored.
- **Foreground, time-limited sessions.** Observation starts only on user action, stops when
  you leave the screen and stops by itself at the session limit.
- **Explicit export only.** Reports (CSV or JSON) are written through the Android system file
  picker (Storage Access Framework) to a location you choose.

## Features

- Bluetooth observation and passive Wi-Fi observation, with Fresh / Stale freshness labels.
- Live List, Radar and Timeline views. The radar is a schematic of coarse signal categories,
  not a map.
- Advanced filters, a temporary text search and user-managed saved filter presets.
- Session favorites and in-app session alerts (foreground only, no stored identity).
- Optional local History with retention control, per-record labels and notes, and delete
  controls.
- Analysis groups of saved History records with local statistics and two-group comparison.
- A classification catalog: built-in read-only family-hint rules plus your own categorical
  rules.
- CSV and JSON report export with sensitive fields excluded by default.
- English and Turkish localization (`values/strings.xml` and `values-tr/strings.xml`).

## Technical scope and limitations

- **Receive-only and passive.** The app reads BLE advertisements and the Wi-Fi scan results
  Android already holds. It never starts Wi-Fi scans, connects to devices, sends frames or
  uses monitor mode.
- **Infrastructure access points only.** Client devices (phones, laptops) are not visible
  through Android's standard Wi-Fi APIs, and the app does not claim to see them.
- **Manufacturer guardrails.** Bluetooth SIG company IDs (for example Apple `0x004C`,
  Samsung `0x0075`) indicate ecosystem membership only. They do not prove an AirTag or
  SmartTag, a specific model, or that anyone is being followed. Wi-Fi vendor hints are
  limited to the OUI supplied for a BSSID. Type labels are "possible family" hints and are
  marked unverified.
- **Randomized addresses.** Random BLE addresses and locally administered Wi-Fi BSSIDs are
  detected and flagged. They are never treated as a stable device identity, and no
  manufacturer is inferred from a locally administered address.
- **No distance or direction.** RSSI is mapped to coarse categories (Immediate, Near, Far,
  No signal info). These are radio hints, not distances. The radar center is not a location.
- **Empty is not absence.** An empty list never proves that no radios are nearby.
- **Counts are records, not devices.** Two records may come from one physical device.
- **Permissions.** Android requires precise location for Wi-Fi scan results and BLE scanning
  on supported versions. The app does not read or display your geographic location.
- **Not verified on every device.** Behavior depends on the Android version, OEM throttling
  and hardware support. The app reports these cases (for example throttled scans) instead of
  hiding them.

## For judges: try it

### Option 1: install the pre-built APK

1. Open the repository's **Releases** page on GitHub.
2. Download the newest `radio-observer-*-debug.apk`. Pushes to `main` update the rolling
   pre-release named `latest`. Version tags (`v*`) create a normal release.
3. Copy the file to an Android 10 or newer phone (API 29+) and open it. Allow "Install
   unknown apps" for your browser or file manager when Android asks. Or use adb:
   ```
   adb install -r radio-observer-*-debug.apk
   ```
4. Open **Radio Observer**, go to **Observe**, tap **Start Bluetooth observation** and grant
   the requested permissions. Then open **Observations** to see the live feed.

The APK is a debug build signed with the standard Android debug key. It is meant for
evaluation, not for store distribution.

### Option 2: run the tests and build locally

Requirements: JDK 17 and the Android SDK (platform 35). Set `ANDROID_HOME` or create a
`local.properties` file containing `sdk.dir=/path/to/Android/sdk`.

```
git clone https://github.com/jeyhunmammadov738-ops/radioobserver.git
cd radioobserver
./gradlew :core:radio:test        # device-free JVM tests for the core module
./gradlew test                    # all unit tests (core and app)
./gradlew assembleDebug           # builds the installable debug APK
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Automated releases

`.github/workflows/release.yml` runs `./gradlew :core:radio:test`, `./gradlew test` and
`./gradlew assembleDebug` on:

- every push to `main`, which refreshes the `latest` pre-release with the new APK;
- every pushed tag matching `v*` (for example `v0.2.0`), which creates a GitHub Release with
  the APK attached;
- pull requests to `main` (build and test only, nothing is published).

The APK is also kept as a workflow artifact on every run.

## Hackathon disclosure (Kiroween 2026)

**Pre-existing prototype foundation.** Radio Observer existed before this submission. The
git history from 2026-10-18 onward contains the earlier work: the pure-JVM parsers and
classifiers, the BLE and Wi-Fi observation adapters, session lifecycle and permission flow,
the four-tab Compose UI, optional local History, filters, favorites, alerts, analysis groups,
the classification catalog, SAF-based CSV/JSON export, and the existing unit tests (about
480 `@Test` methods across both modules). Per-phase notes are in [docs/](docs/),
[roadmap.md](roadmap.md) and [PHASE1_AUDIT_REPORT.md](PHASE1_AUDIT_REPORT.md).

**Added for the Kiroween 2026 submission** (branch `kiroween-2026-submission`):

- English as the default UI language, with the previous Turkish copy preserved in
  `app/src/main/res/values-tr/strings.xml`. User-facing text that was hard-coded in Kotlin
  (history age wording, the debug diagnostics panel, design-system sample text) now comes
  from string and plural resources.
- This README, rewritten for reviewers.
- The GitHub Actions workflow that tests, builds and publishes the APK.

Nothing in this repository is claimed as a security or surveillance-detection tool. Read the
limitations above before drawing conclusions from any observation.

## More documentation

- [docs/](docs/): per-phase design notes, privacy policy and permission matrix
- [roadmap.md](roadmap.md)
- [.kiro/spec.md](.kiro/spec.md)
