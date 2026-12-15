# Crypin — Pocket-First Solana Wallet, Market Safety & Yield Companion

> **Built for the Solana Mobile × CoinGecko "Long Tail" Hackathon**  
> Native Android (Kotlin · Jetpack Compose · Material 3 · Seeker Connect / Mobile Wallet Adapter)

---

## 1. The One-Line Pitch

**Crypin** turns live CoinGecko long-tail token, liquidity, security, and RWA data into a pocket-native Solana wallet—combining **pre-swap safety checks**, **tokenized stocks**, **Kamino Earn analytics**, **Camera QR & NFC tap-to-pay**, **background push alerts**, and an **Android home-screen widget** behind Mobile Wallet Adapter signing.

---

## 2. Why It Only Makes Sense on a Phone

Desktop dashboards require opening tabs, copying mint addresses, and praying a pool isn't illiquid or mint-editable. Crypin puts those checks where real-world Solana activity happens:

- **Live on your home screen:** Glance at portfolio value, 24h move, and armed alerts without opening the app.
- **At the point of payment:** Point your camera at a Solana Pay QR code or tap an NFC tag to jump straight into a verified Send & Sign flow.
- **Always watching in the background:** Android `WorkManager` evaluates watchlist price thresholds, holder concentration spikes, and RWA stock divergence spreads, firing actionable system notifications even when the app is closed.
- **True mobile custody:** Connects and signs directly via **Seeker Connect / Mobile Wallet Adapter (MWA)** (Phantom, Solflare, Seeker Seed Vault), with an interactive built-in Test Wallet for instant emulator/APK evaluation.

---

## 3. Core Product Features

### Clean, Clear Mobile-First UI
- Built 100% natively in **Kotlin + Jetpack Compose + Material 3** with edge-to-edge system bars, adaptive spacing, and high-contrast typography.
- **Real Wallet Onboarding:** Dark radial-glow welcome flow wired straight to **Seeker Connect (MWA)** with live wallet availability detection (`CERTIFIED` / `OTHER` / `NONE`), built-in Test Wallet support for devices without an MWA app, and clear inline status states.
- **Focused Wallet Hub:** Unified balance card (portfolio value + 24h change + PnL), live Solana asset list, Tokenized Stocks drawer, Earn, Activity History timeline sheets, and instant Send / Receive / Swap actions.

### Android Home-Screen Portfolio Widget (`CrypinGlanceWidget`)
- Built with **Jetpack Glance (`androidx.glance`)** and backed by shared live wallet state (`CrypinWidgetStore`).
- Displays live **Portfolio USD Value**, **24h percentage/dollar change**, top tracked asset price/spread, and armed alert summary directly on the Android launcher.
- Includes one-tap home-screen widget pinning from Settings and instant refresh / deep-link sync.

### Camera Scan-to-Pay & NFC Tap-to-Pay
- **Scan-to-Pay (`CameraX` + `ML Kit`):** Point the camera at any Solana address or `solana:` Pay URI QR code to parse recipient, token mint, and amount directly into the streamlined Quick-Pay Send & Review flow—or inspect a token's CoinGecko security profile first.
- **NFC Tap-to-Pay (`CrypinNfcPayHelper`):** Native Android NFC NDEF Reader Mode captures merchant or peer Solana Pay tags on tap and routes straight into confirmation and MWA wallet signing.

### Pre-Trade Swap Token Safety Check
- Before signing any swap, Crypin checks the output token and pool against CoinGecko onchain intelligence via our secure backend proxy (zero API keys shipped in the APK):
  - **Pool Liquidity & Trade Impact %:** Calculates trade size relative to available pool liquidity.
  - **Contract Authorities:** Flags active **Mint Authority** or **Freeze Authority** risks.
  - **Holder Concentration:** Surfaces top-10 holder concentration percentages.
- Summarizes risk into an inline verdict—**`OK`** (<1% impact, no mint/freeze risk), **`Caution`** (1–5% impact or >50% top-10 concentration), or **`High Risk`** (>5% impact or active mint/freeze authority)—with tap-through access to the full Token Safety breakdown.

### Real Coin & Tokenized Stock (RWA) Data Powered by CoinGecko
- **Long-Tail Solana Token Intelligence:** Live prices, 24h change, multi-timeframe OHLCV charts (`1D` / `7D` / `30D`), top holders, and top DEX pool liquidity/volume routed through our backend CoinGecko wrapper (`tail-brief-api.vercel.app`) with clear `"Data by CoinGecko API"` attribution on market screens.
- **Tokenized Stocks in Your Pocket:** Browse Solana-based tokenized equities & RWAs alongside your crypto holdings, displaying live token price, **Spread % vs. reference stock price** (clearly labeled discount vs. premium), and pool liquidity before you trade.

### Earn Pool Data & Yield Simulator
- **Live Kamino USDC Main Market Telemetry:** Combines real Kamino reserve metrics (supply APY, TVL, utilization, borrow/lend health) with **CoinGecko pool OHLCV charts & liquidity analytics**.
- **Deposit, Withdraw & Yield Simulator Sheet:** Interactive preview modal with numeric Deposit/Withdraw amount entry as the primary action tab and an **Earn Yield Simulator** tab (`Estimated, not guaranteed`) calculating projected earnings by deposit size and duration.

### Background Alerts & Biometric Spend Guard
- **Price, Liquidity & Divergence Alerts:** Synced watchlists and alert rules evaluated locally via `WorkManager` (`CrypinAlertWorker`) to trigger native Android notifications.
- **Biometric Spend Guard:** Configurable USD threshold protection (`BiometricPrompt`) and high-risk swap warnings before signing sensitive transactions.

---

## 4. Technical Architecture & CoinGecko Integration

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| **UI & Navigation** | Kotlin, Jetpack Compose, Material 3 | Clean wallet home, token/stock detail, swap, earn, history, and onboarding flows |
| **Wallet & Signing** | Seeker Connect (`MwaSeekerLink`) + Fake Wallet Controller | Real Solana Mobile Wallet Adapter connect/sign-in/sign-tx + testable emulator flow |
| **Market & Security Data** | Tail Brief Backend Proxy → CoinGecko API | Prices, OHLCV, pool liquidity/volume, mint/freeze flags, top-10 holders, RWA spreads |
| **DeFi Yield** | Kamino Reserve Metrics + CoinGecko Pool OHLCV | Live Kamino USDC APY, pool charts, TVL, and yield simulation |
| **Phone Hardware** | CameraX + ML Kit, Android NFC (`Ndef`), `BiometricPrompt` | QR Scan-to-Pay, NFC Tap-to-Pay, and biometric transaction Spend Guard |
| **Ambient Android** | Jetpack Glance + `WorkManager` + `NotificationManager` | Live home-screen portfolio widget and background alert notifications |

*Security Note: Zero CoinGecko API keys exist anywhere in the Android client (`app/src`). Every CoinGecko call is proxied securely through the backend API.*

---

## 5. 3-Minute Judge Demo Flow

1. **Launch & Connect Wallet (`0:00 – 0:35`):** Open Crypin to the dark Solana onboarding screen. Tap **Connect Solana Wallet** to trigger Seeker Connect / MWA (or **Connect Test Wallet** on an emulator) and enter the wallet dashboard.
2. **Home-Screen Widget & Live Coins/Stocks (`0:35 – 1:15`):** Show the live portfolio card, tap into a Solana coin or tokenized stock (RWA) to inspect live CoinGecko OHLCV charts and the stock's **Reference Spread %**, and highlight the live **Crypin Glance Widget** on the Android home screen.
3. **Pre-Swap Safety Check (`1:15 – 1:50`):** Open **Swap**, enter an amount, and point out the live **Pool Liquidity, Trade Impact %, Mint/Freeze & Holder Safety Verdict** before approving via wallet signing.
4. **Earn Pool Telemetry & Yield Simulator (`1:50 – 2:25`):** Open **Earn**, inspect the **Kamino USDC** pool detail with live CoinGecko pool chart metrics, open the action sheet to enter a deposit amount, and switch to the **Simulate** tab for projected APY yield.
5. **Phone-Native Scan & NFC Tap-to-Pay (`2:25 – 3:00`):** From the home header, tap **Scan** or **NFC** to parse a Solana Pay payload straight into Quick-Pay Send & Review, demonstrating a mobile-only hardware payment experience end to end.

---

## 6. Hackathon Judging Alignment

- **Usefulness:** Solves everyday mobile Solana friction—checking pool safety, monitoring RWA spreads, earning USDC yield, and paying in person without desktop tools.
- **CoinGecko Data at Work:** CoinGecko powers core decisions across the entire app: pre-swap safety verdicts, OHLCV charts, holder risk, RWA spreads, Kamino pool liquidity charts, background alerts, and widget metrics.
- **Execution & Solana Integration:** Full end-to-end Android APK with working Seeker Connect / Mobile Wallet Adapter flows, live backend market data, NFC/Camera hardware integration, and Glance home widget.
- **Made for Seeker & Phones:** Camera QR, NFC Tap-to-Pay, biometric Spend Guard, background WorkManager alerts, and a home-screen widget built specifically for Solana Mobile users.
