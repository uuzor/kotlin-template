<p align="center">
  <img src="og-image.png" alt="Crypin — Pocket-First Solana Wallet, Market Safety &amp; Yield Companion" width="100%">
</p>

<h1 align="center">Crypin</h1>

<p align="center">
  <strong>Pocket-First Solana Wallet, Market Safety &amp; Yield Companion</strong><br>
  Pre-swap token safety checks · Tokenized stocks · Kamino Earn analytics · Camera QR &amp; NFC tap-to-pay · Background alerts · Home-screen widget
</p>

<p align="center">
  Built for the <strong>Solana Mobile × CoinGecko “Long Tail” Hackathon</strong><br>
  Native Android — Kotlin · Jetpack Compose · Material 3 · Seeker Connect / Mobile Wallet Adapter
</p>

<p align="center">
  <a href="https://github.com/uuzor/kotlin-template/actions/workflows/build-apk.yml"><img alt="Build APK workflow" src="https://github.com/uuzor/kotlin-template/actions/workflows/build-apk.yml/badge.svg"></a>
  <a href="https://github.com/uuzor/kotlin-template/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/uuzor/kotlin-template?label=latest%20release"></a>
  <img alt="Android API 26+" src="https://img.shields.io/badge/Android-API%2026%2B-brightgreen?logo=android">
</p>

---

## 📥 Download & install the APK

### 👉 [**Download Crypin — latest release (APK)**](https://github.com/uuzor/kotlin-template/releases/latest/download/crypin-release.apk)

**Direct link:** `https://github.com/uuzor/kotlin-template/releases/latest/download/crypin-release.apk`
· **This release:** [v1.0.0](https://github.com/uuzor/kotlin-template/releases/tag/v1.0.0)
· **All releases:** [github.com/uuzor/kotlin-template/releases](https://github.com/uuzor/kotlin-template/releases)

Requires **Android 8.0 (API 26) or newer**.

1. Open the download link above on your phone (or download on a computer and transfer the file over).
2. Open `crypin-release.apk`. If Android blocks the install, allow it once:
   **Settings → Apps → Special app access → Install unknown apps** → allow your browser/files app, then tap **Install** again.
3. Open Crypin and tap **Connect Solana Wallet** (Seeker Connect / Mobile Wallet Adapter — Phantom, Solflare, Seeker Seed Vault…), or use the built-in **Test Wallet** if no MWA wallet is installed.

From a computer: `adb install crypin-release.apk`

Every GitHub Release attaches both a versioned APK (`crypin-<version>-release.apk`, e.g. `crypin-1.0.0-release.apk`) and the stable-named `crypin-release.apk`, so the download link above never changes between versions.

> **Signing note:** unless a release keystore is configured in CI secrets (see [Releasing](#-releasing)), release APKs are signed with an ephemeral CI debug key, so a new version looks like an update from a different signer — uninstall the previous Crypin build before installing a newer one. With release secrets configured the signature is stable and in-place upgrades work.

---

## The one-line pitch

> **Crypin** turns live CoinGecko long-tail token, liquidity, security, and RWA data into a pocket-native Solana wallet — combining **pre-swap safety checks**, **tokenized stocks**, **Kamino Earn analytics**, **Camera QR & NFC tap-to-pay**, **background push alerts**, and an **Android home-screen widget** behind Mobile Wallet Adapter signing.

### Why it only makes sense on a phone

Desktop dashboards require opening tabs, copying mint addresses, and hoping a pool isn't illiquid or mint-editable. Crypin puts those checks where real-world Solana activity happens:

- **Live on your home screen** — portfolio value, 24h move, and armed alerts from the Glance widget, without opening the app.
- **At the point of payment** — point the camera at a Solana Pay QR code or tap an NFC tag to jump straight into a verified Send & Sign flow.
- **Always watching in the background** — WorkManager evaluates watchlist thresholds, holder-concentration spikes, and RWA spread divergence, firing system notifications even when the app is closed.
- **True mobile custody** — connect and sign directly via **Seeker Connect / Mobile Wallet Adapter**, with an interactive built-in Test Wallet for instant emulator/APK evaluation.

---

## ✨ Features

### Wallet onboarding & signing
- Dark radial-glow welcome flow wired to **Seeker Connect (MWA)** with live wallet-availability detection (`CERTIFIED` / `OTHER` / `NONE`) and clear inline status states.
- **Built-in Test Wallet** (`FakeWalletController`) for devices/emulators without an MWA app — connect, sign-in (SIWS), sign-message and sign-transaction flows all work end to end.
- Focused Wallet Hub: unified balance card (portfolio value + 24h change + PnL), live Solana asset list, Tokenized Stocks drawer, Earn, Activity History timeline, and instant Send / Receive / Swap actions.

### Pre-trade swap token safety check
Before signing any swap, Crypin checks the output token and pool against CoinGecko on-chain intelligence via the backend proxy — **zero API keys ship in the APK**:

- **Pool liquidity & trade impact %** — trade size relative to available pool liquidity.
- **Contract authorities** — active Mint Authority / Freeze Authority flags.
- **Holder concentration** — top-10 holder percentages.

Summarised into an inline verdict, with tap-through to the full Token Safety breakdown:

| Verdict | Meaning |
| :--- | :--- |
| **OK** | < 1% trade impact, no mint/freeze risk |
| **Caution** | 1–5% impact, or > 50% top-10 holder concentration |
| **High Risk** | > 5% impact, or active mint/freeze authority |

### Live markets & tokenized stocks (RWA)
- **Long-tail Solana token intelligence** — live prices, 24h change, multi-timeframe OHLCV charts (1D / 7D / 30D), top holders, and top DEX pool liquidity/volume, routed through the Tail Brief backend CoinGecko wrapper, with “Data by CoinGecko API” attribution on market screens.
- **Tokenized stocks in your pocket** — Solana-based tokenized equities & RWAs alongside your crypto, showing live price, **spread % vs. the reference stock price** (labelled discount vs. premium), and pool liquidity before you trade.
- Watchlists, price/stock alerts, and a technicals summary (`TechnicalAnalyzer`).

### Earn — Kamino yield analytics
- Live **Kamino USDC main-market telemetry**: supply APY, TVL, utilisation and borrow/lend health, combined with CoinGecko pool OHLCV charts and liquidity analytics.
- **Deposit / Withdraw sheet** with amount entry, plus an **Earn Yield Simulator** tab (“Estimated, not guaranteed”) projecting earnings by deposit size and duration.

### Scan-to-pay & tap-to-pay
- **Camera QR (`QrScannerAndReceiveModals`, CameraX + ML Kit)** — scan any Solana address or `solana:` Pay URI to parse recipient, token mint and amount straight into the Quick-Pay Send & Review flow, or run a token safety check first.
- **NFC tap-to-pay (`CrypinNfcPayHelper`)** — NDEF Reader Mode captures merchant/peer Solana Pay tags on tap and routes into confirmation and MWA signing.

### Phone-native extras
- **Home-screen widget (`CrypinGlanceWidget` + `CrypinWidgetStore`)** — live portfolio USD value, 24h %/$ change, top tracked asset price/spread and armed-alert summary on the launcher, with one-tap pinning from Settings.
- **Background alerts (`CrypinAlertWorker`, WorkManager)** — price, liquidity and RWA-divergence rules evaluated locally, delivered as native notifications.
- **Biometric Spend Guard** — configurable USD threshold (`BiometricPrompt`) plus high-risk swap warnings before signing.
- **Voice market assistant (`VoiceMarketAssistant`)** — hear market summaries read aloud via text-to-speech.
- Deep links (`solana:` / `crypin:` schemes) and share-sheet intake for token addresses and Solscan/Birdeye links (`AndroidManifest.xml`).

---

## 🎬 3-minute demo flow

1. **Launch & connect wallet (0:00–0:35)** — open Crypin, tap **Connect Solana Wallet** for Seeker Connect / MWA (or **Connect Test Wallet** on an emulator) and land on the wallet dashboard.
2. **Widget & live coins/stocks (0:35–1:15)** — portfolio card, a coin or tokenized stock with live CoinGecko OHLCV and Reference Spread %, and the Glance widget on the home screen.
3. **Pre-swap safety check (1:15–1:50)** — in **Swap**, enter an amount and review Pool Liquidity, Trade Impact %, Mint/Freeze flags and the safety verdict before wallet signing.
4. **Earn telemetry & simulator (1:50–2:25)** — Kamino USDC pool detail with live charts, deposit amount entry, and the Simulate tab's projected APY yield.
5. **Scan & NFC tap-to-pay (2:25–3:00)** — from the home header, **Scan** or **NFC** parses a Solana Pay payload into Quick-Pay Send & Review — mobile-only hardware, end to end.

---

## 🏗️ Architecture

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| UI & navigation | Kotlin, Jetpack Compose, Material 3 (`ui/screens`, `ui/components`, `ui/theme`) | Wallet home, token/stock detail, swap wizard, earn, history, onboarding, alerts |
| Wallet & signing | Seeker Connect (`com.solanamobile:seeker-connect`) + `FakeWalletController` | Real MWA connect / sign-in / sign-tx, plus a testable emulator flow |
| Market & security data | `TailBriefApiService` → `tail-brief-api.vercel.app` → CoinGecko API | Prices, OHLCV, pool liquidity/volume, mint/freeze flags, top-10 holders, RWA spreads |
| DeFi yield | Kamino reserve metrics + CoinGecko pool OHLCV | Live Kamino USDC APY, pool charts, TVL, yield simulation |
| Phone hardware | CameraX + ML Kit, Android NFC (`Ndef`), `BiometricPrompt`, TextToSpeech | QR scan-to-pay, NFC tap-to-pay, biometric spend guard, voice summaries |
| Ambient Android | Jetpack Glance, WorkManager, NotificationManager | Home-screen portfolio widget and background alert notifications |

> **Security note:** zero CoinGecko API keys exist anywhere in the Android client (`app/src`). Every CoinGecko call is proxied through the Tail Brief backend.

### Tech stack & versions

| Component | Version |
| :--- | :--- |
| Gradle (wrapper) | 9.7.1 |
| Android Gradle Plugin | 9.3.2 |
| Kotlin / Compose compiler | 2.4.10 |
| compileSdk / targetSdk / minSdk | 37 / 37 / 26 |
| JDK (Gradle daemon toolchain) | 21 |
| Compose BOM | 2026.08.00 |
| Seeker Connect | 0.2.0 |
| CameraX / ML Kit barcode / Coil / OkHttp / ZXing | 1.5.0 / 17.3.0 / 2.7.0 / 4.12.0 / 3.5.3 |

Full dependency catalogue: [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

---

## 🔨 Build from source

**Prerequisites:** JDK 21 and the Android SDK with **platform 37** (Android Studio, or `sdkmanager "platforms;android-37"` with `ANDROID_HOME` set).

```bash
cp .env.example app/.env        # placeholder config for the secrets Gradle plugin

./gradlew testDebugUnitTest     # unit tests
./gradlew assembleDebug         # signed (debug key) APK → app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease       # release APK            → app/build/outputs/apk/release/app-release.apk
```

CLI builds need a debug keystore at the repo root first (Android Studio creates one automatically; CI generates one for you):

```bash
keytool -genkeypair -v -keystore debug.keystore -storepass android \
  -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 \
  -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
```

`assembleRelease` is unsigned unless signing is configured — set `RELEASE_KEYSTORE_PATH` (absolute path), `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD` in the environment (see `app/build.gradle.kts`), or drop a `release.keystore` in the repo root. Never commit a keystore (`*.keystore` is gitignored). Version overrides: `-PversionCode=<int> -PversionName=<x.y.z>`.

**Tests:** JVM unit tests live in `app/src/test/` (`FakeWalletTest`, `SolanaAndPlannerTest`, `TechnicalAnalyzerTest`, `ExampleUnitTest`) and run with `./gradlew testDebugUnitTest`.

---

## 🚀 Releasing

Releases are built by [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml):

| Trigger | Result |
| :--- | :--- |
| Push to `main`, pull request, manual *Actions → Build APK → Run workflow* | Unit tests + signed release APK uploaded as a workflow artifact (run page → **Artifacts**) |
| Push a version tag `v*` | Tests + signed APK (`versionName` from the tag, `versionCode` from the run number), signature verified with `apksigner`, then a **GitHub Release** with `crypin-<version>-release.apk` and `crypin-release.apk` attached — the stable filename behind the [download link](#-download--install-the-apk) at the top |

Cut a release:

```bash
git tag v1.2.0
git push origin v1.2.0
```

### Optional: stable release signing

By default the workflow signs with an ephemeral debug key generated on the runner, so signatures change between releases (see the signing note under Download). For a stable, upgrade-friendly signature, create a release keystore once and add these four **Settings → Secrets and variables → Actions** secrets:

| Secret | Value |
| :--- | :--- |
| `ANDROID_KEYSTORE_BASE64` | output of `base64 -w 0 release.keystore` |
| `ANDROID_KEYSTORE_PASSWORD` | keystore password |
| `ANDROID_KEY_ALIAS` | key alias (e.g. `crypin`) |
| `ANDROID_KEY_PASSWORD` | key password |

```bash
keytool -genkeypair -v -keystore release.keystore -alias crypin \
  -keyalg RSA -keysize 2048 -validity 10000
```

Back the keystore and passwords up somewhere safe — losing them means future updates can't be installed over existing installs.

---

## ❓ Hackathon Q&A

### What role does the CoinGecko API play in your project?

CoinGecko is Crypin's market- and security-data backbone — it powers the decisions the app exists to support, not just price display. All calls go through our Tail Brief backend proxy (`tail-brief-api.vercel.app`, client: `TailBriefApiService`), so no API key ever ships in the APK:

- **Live prices & charts** — long-tail Solana token prices, 24h change, and multi-timeframe OHLCV candles (1D / 7D / 30D) on token detail screens.
- **Pre-swap safety checks** — DEX pool liquidity/volume and trade-impact calculation, mint/freeze authority flags, and top-10 holder concentration feed the OK / Caution / High Risk verdict shown before signing a swap.
- **Tokenized stocks (RWAs)** — reference stock prices used to compute each Solana tokenized equity's spread % (discount/premium) and pool liquidity.
- **Earn analytics** — CoinGecko pool OHLCV and liquidity data for the Kamino USDC market, alongside Kamino reserve metrics (APY, TVL, utilisation).
- **Ambient surfaces** — watchlist/alert evaluation (price thresholds, holder-concentration spikes, RWA divergence) and the Glance home-screen widget are all driven by CoinGecko-sourced metrics.

### How does your app use Solana (Mobile Wallet Adapter / Seeker Connect)?

Crypin uses **Seeker Connect** (`com.solanamobile:seeker-connect` 0.2.0), Solana Mobile's Mobile Wallet Adapter stack:

- **Connect & authorization** — the app builds a `SeekerConnectConfig` with its dApp identity, checks wallet availability (`CERTIFIED` / `OTHER` / `NONE`, e.g. Phantom, Solflare, Seeker Seed Vault), and authorizes a session with the user's wallet.
- **Sign-in & signing** — SIWS sign-in payloads, message signing, and transaction sign-and-send for Send/Receive/Swap and Solana Pay transfers all happen inside the user's wallet via the `SeekerLink` / `SeekerWallet` API; Crypin itself never holds the user's keys or seed phrase.
- **Test Wallet fallback** — `FakeSeekerLink`/`FakeWalletController` implement the same `SeekerLink` interface in-app, so every wallet flow (connect → sign-in → sign tx) can be demoed and unit-tested (`FakeWalletTest`) on devices/emulators with no MWA wallet installed.
- **Solana Pay entry points** — `solana:` deep links, CameraX/ML Kit QR scans, and NFC NDEF taps parse a payment request and hand it into the same confirm-and-sign flow; signing still goes through MWA.

### Team members' X handles

| Member | GitHub | X (Twitter) |
| :--- | :--- | :--- |
| Project owner | [@uuzor](https://github.com/uuzor) | _TODO: add X handle_ |

<!-- TODO: replace the X cell above with the team's X (Twitter) handle(s), one row per member. -->

### Any feedback on building with the CoinGecko API?

**What worked well**

- **Breadth in one API.** Prices, OHLCV, DEX pools, holder distribution, contract-authority/security flags, and RWA reference prices all come from CoinGecko — the app's entire safety-check feature (liquidity, trade impact %, mint/freeze risk, top-10 concentration) maps directly onto it.
- **Long-tail coverage.** Obscure Solana tokens and tokenized stocks that most dashboards ignore are exactly what our users need checked; CoinGecko's on-chain data made that a first-class flow instead of a scrape-and-pray fallback.
- **Multi-timeframe OHLCV** (1D/7D/30D) dropped straight into native charts, token detail, and the Kamino pool view.

**What we had to design around**

- **No keys in a mobile client.** Shipping a CoinGecko API key inside an APK would expose it to extraction, so every call is proxied through our own backend (`tail-brief-api.vercel.app`), which also gives us a place to cache and shape responses. A documented, recommended pattern for “mobile app + API key” would help other builders.
- **Uneven long-tail data.** Thin/new pools may have sparse holders, liquidity, or OHLCV history. The app has to degrade gracefully — showing “—”/caution states and stale-data handling offline — rather than blank screens.
- **Rate-limit headroom matters at hackathon pace.** Demo builds, widget refreshes, and background alert workers all poll market data; clear quota/rate-limit headers and a hackathon/demo tier would make that planning much easier. More prominent deprecation notices for changing endpoints would also help.

**In one line:** CoinGecko's on-chain intelligence endpoints are what let a phone app answer “is this swap safe?” in seconds — clearer proxy/rate-limit guidance for mobile would make that pattern the default, not something every team reinvents.

### Anything else? (links & extra info)

- **📥 Installable APK (GitHub Release):** [latest release download](https://github.com/uuzor/kotlin-template/releases/latest/download/crypin-release.apk) · [v1.0.0 release page](https://github.com/uuzor/kotlin-template/releases/tag/v1.0.0) · [all releases](https://github.com/uuzor/kotlin-template/releases)
- **Product pitch & judging alignment:** [pitch.md](pitch.md) — one-line pitch, “why it only works on a phone”, and the [3-minute demo flow](#-3-minute-demo-flow)
- **Design & technical notes:** [UI_AUDIT.md](UI_AUDIT.md) · [Findings.md](Findings.md)
- **Backend data proxy:** [tail-brief-api.vercel.app](https://tail-brief-api.vercel.app) (CoinGecko calls are proxied here; no keys in the app)
- **CoinGecko API docs:** [docs.coingecko.com](https://docs.coingecko.com)
- **Solana Mobile / Seeker Connect docs:** [docs.solanamobile.com](https://docs.solanamobile.com)
- **Kamino:** [kamino.finance](https://kamino.finance)

---

## 📁 Project layout

```
app/src/main/java/com/kotlin_template/
├── MainActivity.kt · MainViewModel.kt   # entry point & app state
├── data/        TailBriefApiService.kt (CoinGecko proxy client) · TechnicalAnalyzer.kt
├── model/       CryptoModels.kt · MarketRepository.kt
├── wallet/      FakeWallet.kt (FakeWalletController) · FakeWalletDialog.kt
├── system/      CrypinAlertWorker.kt · CrypinNfcPayHelper.kt · CrypinSystemTools.kt
│                NotificationAndBiometricHelpers.kt · VoiceMarketAssistant.kt
├── widget/      CrypinGlanceWidget.kt (Glance widget + CrypinWidgetStore)
└── ui/
    ├── screens/ Dashboard · Markets · TokenDetails · TradeWizard (Swap/Earn)
    │            Alerts · IntelligenceHub · SplashAndOnboarding · QrScannerAndReceive
    ├── components/  design-system pieces, TokenGuardSheets, AlertRuleSheet, SpreadBadge
    └── theme/       Color · Type · Dimens/Spacing · Theme
app/src/test/                            JVM unit tests
gradle/libs.versions.toml                dependency catalogue
.github/workflows/build-apk.yml          CI: test → signed APK → GitHub Release
```

Further reading: [pitch.md](pitch.md) (full product pitch & hackathon alignment) · [UI_AUDIT.md](UI_AUDIT.md) · [Findings.md](Findings.md).

---

<p align="center">
  Market data by <strong>CoinGecko API</strong>, served via the Tail Brief backend proxy.<br>
  Crypin is a hackathon prototype — test-wallet flows are simulated, yield figures are estimates (“not guaranteed”), and nothing here is financial advice.
</p>
