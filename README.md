# Crypin

[![Build APK](https://github.com/uuzor/kotlin-template/actions/workflows/build-apk.yml/badge.svg)](https://github.com/uuzor/kotlin-template/actions/workflows/build-apk.yml)

**Crypin** is a pocket-first Solana wallet, market-safety and yield companion for Android — pre-swap token safety checks, tokenized stocks (RWAs), Kamino Earn analytics, Camera QR & NFC tap-to-pay, background alerts and a home-screen portfolio widget, signed via Seeker Connect / Mobile Wallet Adapter. See [pitch.md](pitch.md) for the full product pitch.

## 📥 Download & install (APK)

### 👉 [Download the latest Crypin APK](https://github.com/uuzor/kotlin-template/releases/latest/download/crypin-release.apk)

Requires Android 8.0 (API 26) or newer.

1. Open the link above on your phone (or download it on a computer and transfer it over).
2. Open the downloaded `crypin-release.apk`. If Android blocks the install, allow it:
   **Settings → Apps → Special app access → Install unknown apps** → allow your browser/files app, then try again.
3. Tap **Install**, then open Crypin and connect a wallet — or use the built-in **Test Wallet** if no Mobile Wallet Adapter wallet (e.g. Phantom/Solflare/Seeker Seed Vault) is installed.

From a computer instead: `adb install crypin-release.apk`

All releases are on the [Releases page](https://github.com/uuzor/kotlin-template/releases/latest); every release carries both `crypin-<version>-release.apk` and the stable-named `crypin-release.apk` linked above, so the download link never changes between versions.

> **Signing note:** if no release keystore is configured in CI secrets (see [Releasing](#releasing)), release APKs are signed with an ephemeral CI debug key, so each new version looks like an update from a different signer — uninstall the previous Crypin build before installing a newer one. With release secrets configured, the signature is stable and in-place upgrades work.

## Features

- **Wallet onboarding & signing** — Seeker Connect / Mobile Wallet Adapter connect, sign-in (SIWS), sign-message and sign-transaction flows, plus a built-in Fake/Test Wallet for devices and emulators without an MWA wallet.
- **Live markets & token safety** — CoinGecko long-tail Solana prices, OHLCV charts, DEX pool liquidity/volume, mint/freeze authority flags and top-10 holder concentration (proxied through the Tail Brief backend — no API keys ship in the APK), summarised into an OK / Caution / High Risk pre-swap verdict.
- **Tokenized stocks (RWAs)** — Solana tokenized equities with live price and spread vs. the reference stock price.
- **Earn** — Kamino USDC main-market telemetry (APY, TVL, utilisation), pool charts and a deposit/withdraw yield simulator.
- **Scan & tap to pay** — CameraX + ML Kit QR scanning and NFC NDEF tap-to-pay for Solana Pay URIs, routed straight into the Send & Sign flow.
- **Phone-native extras** — Jetpack Glance home-screen portfolio widget, WorkManager background price/liquidity alerts, and a biometric spend guard.

## Tech stack

| Layer | Technology |
| :--- | :--- |
| UI | Kotlin, Jetpack Compose, Material 3 |
| Wallet | Seeker Connect (`com.solanamobile:seeker-connect`) / Mobile Wallet Adapter |
| Data | Tail Brief backend proxy → CoinGecko API; Kamino reserve metrics |
| Hardware | CameraX + ML Kit, NFC (`Ndef`), `BiometricPrompt` |
| Ambient | Jetpack Glance widget, WorkManager, notifications |

Build configuration: Gradle 9.7.1 wrapper, Android Gradle Plugin 9.3.2, Kotlin 2.4.10, `compileSdk`/`targetSdk` 37, `minSdk` 26, JDK 21 toolchain (`gradle/gradle-daemon-jvm.properties`).

## Build from source

Prerequisites: **JDK 21** and the **Android SDK (platform 37)** — Android Studio, or `sdkmanager "platforms;android-37"` plus `ANDROID_HOME` pointing at your SDK.

```bash
cp .env.example app/.env   # placeholder config for the secrets Gradle plugin

./gradlew testDebugUnitTest            # unit tests
./gradlew assembleDebug                # signed (debug key) APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease              # APK: app/build/outputs/apk/release/app-release.apk
```

CLI users need a debug keystore at the repo root first (Android Studio creates one automatically); CI generates it for you:

```bash
keytool -genkeypair -v -keystore debug.keystore -storepass android \
  -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 \
  -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
```

`assembleRelease` is unsigned unless signing is configured — either set the `RELEASE_KEYSTORE_PATH` / `RELEASE_KEYSTORE_PASSWORD` / `RELEASE_KEY_ALIAS` / `RELEASE_KEY_PASSWORD` environment variables (see `app/build.gradle.kts`), or drop a `release.keystore` in the repo root (never commit it; `*.keystore` is gitignored). Version overrides: `-PversionCode=<int> -PversionName=<x.y.z>`.

## Releasing

Releases are built by [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml):

- **Push to `main`, pull request, or manual _Actions → Build APK → Run workflow_:** runs the unit tests, builds a signed release APK and uploads it as a workflow artifact (run page → **Artifacts**).
- **Push a version tag — the supported way to publish:**

  ```bash
  git tag v1.2.0
  git push origin v1.2.0
  ```

  The workflow tests and builds the APK with `versionName` taken from the tag (`1.2.0`) and `versionCode` from the run number, verifies its signature with `apksigner`, then creates a **GitHub Release** for the tag with `crypin-1.2.0-release.apk` and `crypin-release.apk` attached — the stable filename is what the download link at the top of this README uses.

### Optional: stable release signing

By default the workflow signs with an ephemeral debug key generated on the runner, so signatures change between releases (see the signing note above). For a stable, upgrade-friendly signature, create a release keystore once and add these four **Settings → Secrets and variables → Actions** secrets:

| Secret | Value |
| :--- | :--- |
| `ANDROID_KEYSTORE_BASE64` | `base64 -w 0 release.keystore` |
| `ANDROID_KEYSTORE_PASSWORD` | keystore password |
| `ANDROID_KEY_ALIAS` | key alias (e.g. `crypin`) |
| `ANDROID_KEY_PASSWORD` | key password |

```bash
keytool -genkeypair -v -keystore release.keystore -alias crypin \
  -keyalg RSA -keysize 2048 -validity 10000
```

Keep the keystore and passwords backed up — losing them means future updates cannot be installed over existing installs.

## Project layout

```
app/src/main/java/com/kotlin_template/
├── MainActivity.kt / MainViewModel.kt   # entry point & app state
├── data/                                # market/wallet data (CoinGecko proxy, Kamino)
├── model/                               # domain models
├── system/                              # NFC, scanner, alerts (WorkManager), biometric helpers
├── ui/                                  # Jetpack Compose screens & design system
├── wallet/                              # Seeker Connect / MWA + Fake Wallet controllers
└── widget/                              # Glance home-screen widget
app/src/test/                            # JVM unit tests (wallet, planner, technicals)
```

Design and audit notes live in [UI_AUDIT.md](UI_AUDIT.md) and [Findings.md](Findings.md).

---
Market data by CoinGecko API, served via the Tail Brief backend proxy.
