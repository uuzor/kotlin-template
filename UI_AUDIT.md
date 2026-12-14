# Step 1 — UI Audit (short)

Method: source scan of every screen (magic dp/sp, fixed heights, wrap-prone text,
icon centering, overlaps) + the reported screenshot bugs. Counts below are
regex hits in `ui/` sources.

## Cross-cutting

- No spacing/dimen scale: paddings/heights/sizes are literal dp per call site
  (e.g. `padding(22.dp)`, `spacedBy(18.dp)`, `size(48.dp)` mixed with 42/38/34/19…).
  Files with most literals: `TokenDetailsScreen` (23 padding), `SecondaryTabs` (21),
  `IntelligenceIntelTabs` (14).
- Typography oversized for phones: `displayLarge` 40sp, `headlineLarge` 30sp
  (`ui/theme/Type.kt:24-38`); screens copy() it to 36sp etc. No font-scale cap.
- Prices use `SplitDecimalPrice` (`CrypinComponents.kt:280-309`) — a plain `Text`
  with **no maxLines/softWrap guard**, so long values wrap mid-number
  ("$1,47 / 3.9 / 3"). No autosize anywhere.
- Icons are a mix of: custom Canvas drawings (`NavTabIcon`, `SearchIcon`,
  `FilterSlidersIcon`), emoji/text glyphs ("⏰", "★/☆", "←", "☀/☾", "🛡", "∿/🕯"),
  and `Icons.Rounded` at ad-hoc sizes (14–22dp) in ad-hoc containers (36–48dp) —
  hence off-center/sharp-looking glyphs.
- Bottom nav: height driven by 48dp tab boxes + 8dp vertical padding + 12dp outer
  padding over `navigationBarsPadding()` — taller than 56dp and overlaps scrolled
  content whose bottom padding is a hardcoded guess (112dp on Home/Markets,
  124dp on Token Detail).
- Content width capped at 560dp per item in most lists (not 600dp, not centered
  as one measure — repeated `fillMaxWidth().widthIn(max = 560.dp)` boxes).

## Home (`DashboardScreen.kt`)

- Header: wallet-address chip (lines 220-260) crowds the row; theme toggle is an
  emoji text glyph ("☀"/"☾", 17sp) — off-center/sharp; avatar is text "FW"/"SC";
  no Mic or Profile icon (voice ask unreachable from here).
- Portfolio card: `SplitDecimalPrice` at displayLarge (40sp) wraps; the 24h line
  is hardcoded fake text ("↗ +$214.67 (+1.74%)", line 396); quick actions are text
  glyphs (+, ⇄, ↓, 🛡) in 48dp circles, 4 across including Guard (to be removed).
- Holdings "peek" cards (lines 439-548): deliberately staggered widths
  (0.92 / 0.84 fill fractions, bottom-only rounded corners, token-tinted borders)
  — reads as overlapping/staggered cards on a real phone; only 2 holdings shown,
  no change % on the right, prices can wrap.
- Markets preview: title at titleLarge (20sp) with 12dp gaps; filter chips
  centered in a LazyRow; then full `TokenMarketRow`s (42dp badges, 14dp padding).

## Markets (`MarketsScreen.kt`)

- Header oversized: title at headlineLarge (30sp) + live-count subtitle stacked
  below it; **four** header icons (Shield, Scan, Search, Mic) at 48dp touch /
  38dp visual / 19dp glyph (`MarketsHeaderActionIcon`, lines 512-549).
- 16dp vertical rhythm everywhere (`spacedBy(16.dp)` + item gaps) — too loose
  between header and chips.
- `VerifyMarketsBanner` is a large gradient card with a 72dp shield illustration
  (lines 607-701) pushing markets down.
- List heading repeats filter name at titleLarge (20sp) + a subtitle line under
  every filter state.
- Watchlist feature cards are fixed-width (172dp) with titleLarge (20sp) prices.
- Enum in `when` blocks at lines 119-124 / 293-298 / 376-381 will need a new
  branch when the RWA filter is added.

## Token Detail (`TokenDetailsScreen.kt`)

- Top bar: back is a "←" text glyph; right side is Share icon + "⏰" emoji +
  "★/☆" text glyphs, each in 48dp circles, cramped with no token identity in the
  bar itself (lines 148-258). Alert button only toggles a local boolean — not
  wired to the backend alert endpoints.
- Price at displayLarge.copy(36sp) via `SplitDecimalPrice` (no wrap guard);
  timeframe chips + line/candle emoji toggle ("∿"/"🕯") share one SpaceBetween
  row — overflows/squeezes at 320dp.
- Chart: fixed `height(220.dp)` (line 655) and fixed-height empty state (line 440).
- Safety card is already collapsed by default (`safetyExpanded=false`, line 856) —
  keep, restyle.
- Bottom Buy/Sell bar (lines 554-614): total height ≈ 52dp buttons + 14dp×2
  padding + nav inset, while the LazyColumn reserves a hardcoded 124dp — mismatch
  is why the bar overlaps the safety text beneath it.

## Other screens

- `SecondaryTabs.kt` (Swap/Portfolio/Wallet, 1,354 lines): most literal paddings
  (21 hits); 48dp+ content bottom padding assumptions; wallet tab mixes custom
  Canvas icons (`Widgets`) with text glyphs.
- `TradeWizardScreen.kt`: 11 literal icon sizes; glyphs at 16dp; no haptics.
- `QrScannerAndReceiveModals.kt`: 3 fixed heights; header icons ad-hoc.
- `IntelligenceHubScreen.kt` / `IntelligenceIntelTabs.kt`: 16dp inline icons;
  safety/accordion rows fine but unscaled.
- No `@Preview` at any size on any screen; no shimmer skeletons (spinners only);
  empty states are plain text in most lists.

## Contrast (WCAG AA, normal text ≥ 4.5:1) — measured

Failing pairs: `textTertiary` dark #5D6763 = 3.35:1 on bg (2.95:1 on card);
`textTertiary` light #8E9994 = 2.76:1; light gain #0E9F57 = 3.22:1; light loss
#D93F3F = 4.16:1; light primary #10B96B = 2.41:1 on light bg (white on it 2.57:1).
Passing: dark secondary 6.51:1, light secondary 5.21:1, dark gain 8.71:1,
dark loss 5.59:1, dark accent 11.79:1. Fixes in Step 9.
