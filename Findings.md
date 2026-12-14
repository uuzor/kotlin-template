# Crypin (`kotlin-seeker`) — Project Analysis Findings (Re-verified)

> Re-verification of the initial project analysis, checked claim-by-claim against the
> code on disk. Date: 2026-12-14. Commit analysed: `e1f537a` (`feat: add core app
> features and UI components`, HEAD of `main`).

## What the project is

A native Android Solana/crypto markets app ("Crypin" — self-custody Solana markets +
a "Guard & Alpha" intelligence hub) built by heavily extending Solana Mobile's
**Kotlin Compose Minimal template** (Seeker Connect). The Crypin product layer was
added in a single commit (`e1f537a`, +14,129 lines, 70 files) on top of the 3-commit
template history. Branding is half-migrated: the app displays as Crypin, but the
codebase is still `com.kotlin_template` / `kotlin-template`.

**Scale:** single Gradle module (`:app`), 25 main Kotlin files totalling 13,015 lines,
~236 lines of unit tests (13 `@Test` methods), 4 git commits total, clean working tree.

## Correction: navigation exists — but it is hand-rolled, not the Jetpack Navigation library

The initial analysis stated "no Navigation component," which was misleading. Two
separate, verified facts:

**Custom navigation — present and pervasive:**

- `model/CryptoModels.kt:3-20` — `AppScreen` enum (SPLASH, ONBOARDING_WELCOME,
  ONBOARDING_ALERTS, MAIN, TOKEN_DETAILS, INTELLIGENCE_HUB, TRADE_WIZARD, QR_SCANNER)
  and `MainTab` enum (DASHBOARD, MARKETS, SWAP, PORTFOLIO, WALLET)
- `MainActivity.kt:271-532` — `CrypinRoot` dispatches on `state.currentScreen` via
  `Crossfade` + `when`, and renders `FloatingCrypinNavBar`
  (`ui/components/CrypinComponents.kt:330`) for tab switching
- `MainViewModel.kt:74-75, 240-269, 331-538` — navigation state (`currentScreen`,
  single-slot `returnScreenAfterSubflow`) and transitions (`openTokenDetails`,
  `openIntelligenceHub`, `openTradeWizard`, `openQrScanner`, `closeSubScreen`,
  `selectTab`)
- `BackHandler` in `MainActivity` (×2), `TokenDetailsScreen.kt:116`,
  `IntelligenceHubScreen.kt:112`, `TradeWizardScreen.kt:162`,
  `QrScannerAndReceiveModals.kt:89`

**Jetpack Navigation Compose library — absent:**

- Zero matches for `NavHost`, `NavController`, `rememberNavController`, `navigate(`,
  or `androidx.navigation` anywhere in `app/`
- No navigation dependency declared in `gradle/libs.versions.toml` or
  `app/build.gradle.kts`

Accurate statement: *the app implements its own enum/state-machine navigation
(BackHandler + Crossfade + bottom nav bar) instead of using the Navigation Compose
library.* The recommendation is therefore "consider migrating the custom navigation
to Jetpack Navigation Compose," not that navigation is missing.

## Stack (verified)

| Layer | Choice |
|---|---|
| Language / build | Kotlin 2.4.10, AGP 9.3.2, Java 17, Gradle version catalog + configuration cache (`gradle/libs.versions.toml:3,13`) |
| UI | Jetpack Compose (BOM 2026.08.00), Material 3, custom dark/light theme (bundled Plus Jakarta Sans + JetBrains Mono), Coil for token images (`SubcomposeAsyncImage`, `CrypinComponents.kt:148`) |
| SDK levels | minSdk 26, compile/targetSdk 37 (`app/build.gradle.kts:9-14`) |
| Wallet | Solana Mobile **Seeker Connect 0.2.0** (real MWA path via `MwaSeekerLink`) + a fully in-app **Fake Wallet** implementing the same `SeekerLink` interface |
| Data | OkHttp + manual `org.json` parsing against `https://tail-brief-api.fly.dev`; no Retrofit/serialization library (zero matches for Retrofit/kotlinx.serialization/Moshi/Gson) |
| Device features | CameraX + MLKit barcode (QR scan), ZXing (QR generation), Glance home-screen widget, BiometricPrompt, TextToSpeech + speech recognizer, local notifications, clipboard inspection |
| Misc | `multimult` Base58; secrets-gradle-plugin configured but vestigial (zero `BuildConfig` references in `app/src/main`) |

## Architecture (verified)

Flat, pragmatic, no DI framework (zero matches for dagger/hilt/koin) and no Jetpack
Navigation library — navigation is the custom state machine described above:

- **`MainActivity.kt`** (597 lines) — single `FragmentActivity`, edge-to-edge, hosts the
  `AppScreen` state machine, handles all inbound intents (deep links `solana://` /
  `crypin://`, share-sheet `ACTION_SEND`, notification taps), voice-assistant wiring,
  clipboard check on every `ON_RESUME`.
- **`MainViewModel.kt`** (1,138 lines) — god-object: one `WalletUiState` `StateFlow`
  holding navigation, markets pagination/search, both wallet clients, trades, safety
  checks, RWA/smart-money refresh, widget sync, and CSV export. Per-concern `Job`s are
  cancelled correctly.
- **`model/`** — `CryptoModels.kt` (screen/tab enums + DTOs) and `MarketRepository.kt`
  (hardcoded 19-token Solana catalog, `MarketRepository.kt:29-47`; seeded
  holdings/watchlist; seeded RWA/smart-money/receipts; sinusoidal fallback chart
  generator at `:311`).
- **`data/TailBriefApiService.kt`** (957 lines) — backend client: markets page, search
  (incl. direct mint resolution), token details, exit-quote
  (`/token/{mint}/exit-quote`), token security (`/token/{mint}/security`), user/device
  session (`POST /users`, `/devices`), watchlist/alert CRUD, wallet tracking
  (`POST /wallets`, `/wallets/{id}/refresh`), widget snapshot (`/widget`). Concurrency
  capped with `Semaphore(4)`; API key + device token in plain `SharedPreferences`.
- **`data/TechnicalAnalyzer.kt`** — pure, testable RSI(14)/SMA7/20/EMA12/26/MACD/
  momentum/volatility → buy/sell signals.
- **`wallet/FakeWallet.kt`** — deterministic accounts (SHA-256 of static seeds,
  `:88-91,188-191`), prompt-driven authorize/sign/sign-and-send, SIWS payload building;
  signatures are SHA-512 digests (`:180-186`), **not** Ed25519.
- **`system/`** — `SolanaAddressParser` (Base58, Solana Pay URIs, Solscan/Birdeye URLs,
  EVM wrong-network detection), share/CSV export via FileProvider, QR bitmap generation,
  notifications, biometrics, voice assistant (keyword-matching TTS summaries).
- **`ui/screens/`** — Dashboard, Markets, Token Details (1,505 lines:
  Overview/Holdings/Orders/Technicals + custom Canvas charts), Intelligence Hub
  (Holder Guard, Exit Planner, RWA Spreads, Smart Money, Safety Check), Trade Wizard
  (4-step Buy/Sell/Swap), QR Scanner/Receive, Swap/Portfolio/Wallet tabs
  (`SecondaryTabs.kt`, 1,354 lines), Splash/Onboarding.

## Feature inventory (verified)

Onboarding (2 steps, notification-permission prompt, persisted completion) → 5-tab main
app (Dashboard, Markets, Swap, Portfolio, Wallet) with `PullToRefreshBox`, pagination,
and debounced search (350 ms); token details with timeframes (4H–ALL) and line/candle
Canvas charts; "Guard & Alpha" hub with token safety audits (mint/freeze authority,
top-10 holders, GT score, liquidity pools with derived slippage/exit-time estimates),
holder-guard settings that POST real alerts to the backend, RWA divergence monitoring,
and smart-money signals; trade wizard with biometric gating for flagged tokens; QR scan
→ automatic safety check; clipboard banner for copied mints/EVM addresses; voice Q&A
("What's SOL doing?"); Glance widget showing portfolio value, SOL spot, largest-position
exit cost and top RWA spread, with pin-request and manual refresh; CSV receipt export
(quote-escaped) via FileProvider.

## Real vs. simulated (verified)

A polished **demo/prototype with a real data backend**, not yet a trading app:

| Area | Status |
|---|---|
| Prices, security scores, liquidity | **Backend-first, with seeded fallbacks** — live from Tail Brief backend when reachable (`TailBriefApiService.kt:784-868`); silently substitutes seed prices and derived multipliers (e.g. market cap ≈ liquidity × 12) on failure. Backend re-verified live on 2026-12-14 (`/token/<SOL mint>/security` and `/token/<SOL mint>/exit-quote` return live JSON). |
| Watchlist / alert creation | **Real POSTs** to backend (`addToBackendWatchlist`, `createBackendAlert`) |
| Wallet connect / sign-in / sign-message | **Delegates to a real MWA wallet** via Seeker Connect `MwaSeekerLink` in MWA mode (not exercised on hardware during this review); simulated in Fake Wallet mode |
| Wallet tracking after connect | **Partially broken** — `syncTrackedWallet` is POSTed (server-side tracking registers), but its result is discarded (`MainViewModel.kt:849`), so backend holdings/receipts never hydrate the UI. `fetchBackendWatchlist`/`fetchBackendAlerts` (`TailBriefApiService.kt:418,501`) are defined but never called. |
| Swaps & trades | **Simulated** — `executeWizardTrade`/`executeSwap` sign a literal string payload (`"SWAP:SOL->USDC:1.5"`, `MainViewModel.kt:907,1039`), mutate in-memory holdings, and fabricate PnL (realized PnL on sells is a hardcoded 6.2%, `:957`, unrealized PnL derived from 24h change) and signatures. No DEX transaction is built or submitted; against a real MWA wallet the payload is not a valid Solana transaction. Liquidity pools are derived estimates (`buildDerivedPools`, `TailBriefApiService.kt:720-768`). |
| Charts | **Synthetic** — sine-wave series anchored to the live price; every `chartData`/`ohlcData` assignment traces to `generateFallbackSeriesMap` (`TailBriefApiService.kt:831-835,865-866`; `MarketRepository.kt:311-365`) |
| 24h change, supply, market cap/volume when missing | **Seeded/derived** — 24h change is `existing ?: seedChangePct` (`TailBriefApiService.kt:840,850`), never fetched from the backend |
| RWA spreads | **Effectively static seeds** — the RWA `coinGeckoId`s (`backed-apple`, etc.) are not in the catalog, so the mint lookup returns null and items pass through unchanged (`TailBriefApiService.kt:682-696`) |
| Smart-money signals | **Synthesized** — template signals remapped onto the top price movers (`TailBriefApiService.kt:702-718`) |

## Strengths (verified)

- Pure logic (analyzer, parser, fake wallet, pool estimator) is cleanly separated and
  unit-tested; graceful degradation to seeded data keeps the UI alive offline.
- Dual wallet adapter (Fake for emulator/device testing, MWA auto-selected when a real
  wallet exists) follows the Seeker dev pattern.
- Deep-link/share/notification routing into Safety Check and Trade Wizard is coherent
  end-to-end (manifest intent-filters → `handleIncomingIntent` → ViewModel).
- Custom navigation is complete: tab bar, sub-screen return handling, `BackHandler`
  everywhere, `Crossfade` transitions.
- Theme persistence (System/Dark/Light), edge-to-edge handling, pull-to-refresh,
  CSV export, widget pin flow, bundled fonts.

## Risks & blockers to production (verified)

1. **Identity/signing:** `applicationId`/namespace still template names
   (`com.kotlin_template`); `DappIdentity` uses placeholder `https://yourdapp.com`
   (`MainViewModel.kt:150-153`); chain is `solana:devnet` (`:152,866`) while market data
   is mainnet; release build has **no signing config** (`app/build.gradle.kts:34-41`);
   `debug.keystore`, `.env`, and `README.md` are absent from disk (verified
   `Test-Path` = False); `proguard-rules.pro` is the untouched template. (Store
   acceptance itself was not checked — these are the concrete repo-visible blockers.)
2. **Security:** `BiometricAuthHelper` fails *open* — when biometrics cannot be used it
   calls `onSuccess()` anyway (`NotificationAndBiometricHelpers.kt:188-192`), defeating
   the flagged-exit gate; `android:allowBackup="true"` (`AndroidManifest.xml:21`) despite
   stored API keys/wallet state; Fake Wallet is enabled by default when no MWA wallet is
   detected; Tail Brief API key/device token stored in plain `SharedPreferences`;
   clipboard is auto-inspected on every `ON_RESUME` (local-only, but worth noting).
3. **Simulated trading core:** swaps/trades sign arbitrary string bytes and update only
   in-memory balances, with fabricated PnL/receipts (see table above).
4. **No persistence of portfolio state:** holdings (`holdingsById`), watchlist, and
   receipts live only in memory; seeded defaults
   (`MarketRepository.defaultHoldingsById()`: BTC/ETH/SOL/USDC) reset on every launch.
   Only theme, onboarding flag, backend session keys, and widget snapshot are persisted.
   Back-stack depth is also limited to a single `returnScreenAfterSubflow` slot.
5. **Maintainability:** god ViewModel (1,138 lines) and oversized screens
   (`TokenDetailsScreen.kt` 1,505 lines, `SecondaryTabs.kt` 1,354 lines combining
   Swap+Portfolio+Wallet); duplicated trade-execution logic
   (`executeWizardTrade` vs `executeSwap`); duplicated fetch paths
   (`fetchBackendTokenDetailsAndChart` + `fetchChartForTimeframe` both re-fetch details);
   manual JSON parsing; `strings.xml` only partially used — 51 direct `Text("…")`
   literals in `ui/` (plus interpolated templates) against 100+ `stringResource` call
   sites and ~110 string entries; no README; `public/assets/aistudio/*` screenshots/webp
   shipped in-repo but unreferenced by app code (zero matches in `app/src`).
6. **Notifications are manual:** the three `post*Alert` helpers are called only from
   in-app UI buttons (`MainActivity.kt:446,469,486`). No WorkManager, FCM, or background
   trigger exists (zero matches), though device-token registration plumbing is present.

## Tests & build verification (verified)

13 unit tests — exactly 13 `@Test` methods: TechnicalAnalyzer ×2, FakeWallet ×4,
SolanaAndPlanner ×6, template ExampleUnitTest ×1 — plus the stock instrumented test.
No ViewModel/UI tests. Tests could **not** be executed during this review: no JDK is
installed on this machine (`JAVA_HOME` empty, `java` not on PATH, no JDK under
`Program Files\Java`, Android Studio JBR, or `~/.jdks`), so `./gradlew test` fails
before starting. The Tail Brief backend was reachable and returned live data.

> Note on upstream attribution: "CoinGecko/GeckoTerminal data served through the
> backend" is the code's own claim (`TailBriefApiService.kt:88-90,946`); the live
> security response includes CoinGecko image URLs and an attribution field, but the
> backend's sources were not independently audited.

## Claim-by-claim audit summary

**Confirmed:** scale (13,015 lines / 25 files); single module; template naming;
toolchain versions; no DI/Retrofit/serialization; 19-entry hardcoded catalog;
simulated trades (string payloads, fabricated PnL); synthetic charts; seeded 24h
change; static RWA items; synthesized smart-money signals; discarded
`syncTrackedWallet` result (UI hydration only — server-side tracking POST still fires);
unused `fetchBackendWatchlist`/`fetchBackendAlerts`; biometric fail-open;
`allowBackup="true"`; Fake Wallet deterministic seeds + SHA-512 signatures; limited
persistence (theme/onboarding/session/widget only); UI-only notification triggers;
placeholder identity/devnet/no release signing/empty ProGuard; absent
`debug.keystore`/`.env`/`README.md`; vestigial secrets plugin; unreferenced
`public/assets/aistudio/*`; exactly 13 unit tests; god-class line counts; live backend;
no JDK on this machine.

**Corrected:** navigation (custom enum state machine exists and is pervasive; only the
Jetpack Navigation Compose *library* is absent); hardcoded-string count (51 direct
literals, not "hundreds").

**Nuanced:** market prices are backend-first with seeded fallbacks rather than purely
live; "not publishable" is an inference from repo-visible blockers, not a verified
store policy; MWA flows delegate to a real wallet via the SDK but were not exercised
on hardware; CoinGecko upstream attribution is the backend/code's own claim.

## Recommended next steps (priority order)

1. Rebrand IDs (`applicationId`/namespace), real domain + Digital Asset Links, mainnet
   config, release signing.
2. Decide: build real swap transactions (e.g. Jupiter) or clearly label simulation mode
   and gate Fake Wallet behind a debug flag.
3. Wire `syncTrackedWallet` results into state; hydrate holdings/watchlist from backend;
   persist holdings/watchlist/receipts locally (DataStore/Room).
4. Fix biometric fail-open; tighten backup rules.
5. Split the ViewModel/screens; consider migrating the custom navigation to Jetpack
   Navigation Compose; add DI and a serialization/HTTP layer (Retrofit +
   kotlinx.serialization); move remaining literals to `strings.xml`; add a README.
6. Add ViewModel/UI tests and CI (requires a JDK-equipped environment).
