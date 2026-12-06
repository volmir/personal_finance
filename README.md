# Personal Finance & FIRE Audit

[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](https://www.android.com/)
[![Min SDK](https://img.shields.io/badge/Min_SDK-24%2B_%28Android_7.0%29-blue.svg)](https://developer.android.com/about/versions/nougat)
[![Target SDK](https://img.shields.io/badge/Target_SDK-36-blue.svg)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2%2B-purple.svg)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack_Compose_M3-4285F4.svg)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](./LICENSE)
[![Offline](https://img.shields.io/badge/Network-No_Internet_Permission-brightgreen.svg)](https://developer.android.com/guide/topics/manifest/uses-permission-element)

---

## 📲 Installation

- Download the signed APK from [GitHub Releases](https://github.com/volmir/personal_finance/releases).
- Signing certificate SHA-256: `D6:7A:62:A2:33:C2:66:62:26:99:25:95:5C:65:34:64:82:0B:F1:21:E1:55:CA:82:73:59:C3:B9:9D:9B:66:09`. See [SIGNING_CERTIFICATE.txt](https://github.com/volmir/personal_finance/releases/latest/download/SIGNING_CERTIFICATE.txt) for certificate details. Each release also includes `SHA256SUMS.txt` for checking the downloaded APK.
- The app works offline and does not request the internet permission.

The published release is **[v1.0.2 / versionCode 3](https://github.com/volmir/personal_finance/releases/tag/v1.0.2)**, built from commit `293849bcb33355ef68df9da68e09892fe2262529`. Its checksum, signing certificate, version and release flags have been verified. See the dated [release verification report](./docs/release-readiness-1.0.2.md).

The working version is **1.0.3 / versionCode 4**, prepared for a future manual release. The final release build and the manual device check are pending. It is not published and has no release tag. See [release notes](./docs/release-notes-1.0.3.md) and [preparation and checks](./docs/release-prep-1.0.3.md).

---

## 📖 App Description

A complete description of the screens, fields, FIRE formulas, and model limitations is available in [APP_DESCRIPTION.md](./APP_DESCRIPTION.md).

**Personal Finance & FIRE Audit** is an open-source Android calculator for a monthly budget, assets, debts, and a possible path to financial independence and early retirement (FIRE).

Enter monthly totals and current asset and debt balances manually. The app calculates nine financial indicators, generates an explanatory assessment, and models retirement under adjustable assumptions and hypothetical scenarios.

### 🌟 Core Philosophy
- **Works offline:** The app manifest does not request `android.permission.INTERNET`; calculations and saved financial data stay on the device. There is no account sign-in or bank connection.
- **Local persistence:** User inputs and simulator state are stored locally. The initial form is prefilled with sample US-average values; these are examples, not personalized or region-specific defaults.
- **Transparent assumptions:** Metrics use explicit formulas, including the Fisher equation for real return, age-based Fidelity milestones, and a FIRE projection through the selected life-expectancy horizon. The projection does not use the 4% rule or Trinity Study.

---

## ✨ Features

The application is structured into 4 cohesive functional tabs:

### 1. Input Data & Budgeting
- **Income & Expenses:** Monthly income and expenses with expandable category guidance.
- **Three Asset Types:**
  - *Liquid Assets:* Cash, high-yield checking, bank deposits.
  - *Financial Assets:* Stock portfolios, index funds/ETFs, bonds, retirement accounts.
  - *Property Assets:* Full estimated value of a primary residence, vehicles, and other property. Enter debts separately, so they are deducted once.
- **Liabilities:** Enter a total for mortgages, car loans, consumer loans, credit balances, or other obligations.
- **Emergency Fund Setting:** The reserve uses liquid assets by default on new installations. Enable the setting to include financial assets as well. Existing installations keep their reserve setting after updates.
- **Demographics & Investment Parameters:** Birth date, life expectancy, expected nominal return, inflation, and capital-gains tax assumption.
- **Currency Display:** Choose among USD, EUR, RUB, UAH, KZT, BYN, AMD, GBP, JPY, CHF, CAD, AUD, and INR symbols. This changes displayed units; it does not convert amounts or fetch exchange rates.
- **Precision:** Money uses two decimal places; yen amounts are displayed and entered as whole numbers. Input rounding follows the selected currency precision.
- **Dynamic Cash Flow & Savings Rate Preview:** Real-time feedback directly on the input cards.

### 2. 9 Core Financial Metrics
1. **Cash Flow:** `Monthly Income - Monthly Expenses` (net monthly surplus/deficit).
2. **Savings Rate:** `(Cash Flow / Income) * 100%` (budget surplus as a share of income).
3. **Emergency Fund:** Total crisis buffer volume with dynamic color-coding.
4. **Safety Months:** Runway duration in months of living expenses.
5. **Debt Ratio:** `Liabilities / Total Assets`.
6. **Net Worth:** `Total Assets - Total Liabilities`.
7. **Fidelity Benchmark:** Compares liquid and financial assets minus debts not covered by property against `Annual Income * Age Multiplier`. The multiplier is interpolated between age checkpoints; the app uses 0.5x up to age 25.
8. **Financial Freedom Ratio (CFS):** `Net Worth / Annual Expenses`, including property in net worth. It expresses capital in years of current expenses; readiness to live on capital income is assessed separately on the FIRE tab.
9. **Real Return:** Fisher equation `r = (1 + R) / (1 + i) - 1`, with the model's lower limit of −50%.

Cash flow and savings rate at or below zero are negative indicators. A zero net worth is neutral. In 1.0.3, a cash surplus is neutral through a savings rate of 20% and positive above 20%. The net worth indicator turns green at 70% of positive total assets, matching the debt ratio cutoff of 30%. Fidelity is unavailable when the birth date is invalid or its income-based target is zero. Further boundary rules are documented in [APP_DESCRIPTION.md](./APP_DESCRIPTION.md).

### 3. Scores & Auditor Opinion

The assessment below is implemented in the working version **1.0.3**. The published **v1.0.2** uses the earlier scoring method. The underlying metric formulas above still apply.

- **Financial health score.** Nine audit indicators use a 0–10 scale. Eight contribute to the total in four groups: budget (25%), reserve (25%), debt (15%), and capital (35%). Real return is shown separately as a forecast assumption.
- **Availability and coverage.** Each group averages its available components by weight. If a group is unavailable, the total is normalized over the remaining groups. Coverage is the sum of the original weights of available components. The total requires at least 75% coverage. The app checks for zero income, expenses, assets and liabilities together first, then for a lack of scorable groups, then for coverage below 75%. The minimum is a product rule without scientific validation. Partial and full assessments are comparable only as a rough guide.
- **Score and status.** Negative net worth or debt without assets limits the total to 6.0. The total is rounded HALF_UP to one decimal. It is red below 3.5, yellow from 3.5 to below 7.0, and green from 7.0, with the excellent rating starting at 8.5. Component scores use red for 0–4, yellow for 5–7, and green for 8–10.
- **Audit screen.** The overall card, gauge and top-bar badge use the same score. Each indicator card shows its own score or explains why it is unavailable. The screen shows coverage for a partial total. When the total is unavailable, the gauge is hidden and the badge is neutral. For insufficient coverage, the screen shows both the actual and minimum percentages. It offers an expandable methodology with the component weights.
- **Three exports.** Android's share menu handles the numeric assessment, the qualitative financial audit, and the full results with inputs, metrics and FIRE. All three use base inputs and run locally. See the [assessment methodology](docs/financial-assessment-methodology.md).

The score is an author-defined heuristic. Several indicators are correlated, Fidelity is a general age-and-income benchmark, and a planned drawdown can still lower the budget score. CFS includes property, while the separate FIRE projection uses investable capital.

### 4. FIRE & Pension Simulator
- **FIRE Method:** Projects capital accumulation and drawdown through the selected life-expectancy age at a constant real return. Target capital is calculated as the present value of future expenses; the 4% rule and Trinity Study are not used.
- **Starting FIRE position:** `L + F − max(0, D0 − P) − U`. Here `L` and `F` are liquid and financial assets after scenario adjustments, `P` is remaining property value, `D0` is original debt, and `U` is new uncovered scenario debt. Property stays outside the invested balance. Payments on original debts up to `P` are assumed to be included in expenses, so increasing those debts at the same expenses can leave FIRE unchanged. A negative position represents a deficit at 0% real interest. Future savings cover it before investment.
- **Target capital:** The present value of remaining retirement expenses, including temporary expenses and deferred reductions, divided by one minus the estimated effective tax rate. The model estimates the share financed by gains by comparing discounted and undiscounted expenses, independently of current asset composition. Target capital and the trajectory chart's capital amounts are displayed in whole currency units. See [the FIRE methodology](docs/fire-model-methodology.md).
- **Time to FIRE:** The model checks 0.01-year steps from today up to, but excluding, the end of the horizon. The first nonnegative position that covers the target determines the estimated time, displayed to 0.1 year. With no qualifying point, FIRE is shown as unreachable and the chart continues the accumulation projection. The estimate gives no assurance that real loans will be repaid.
- **Simulation:** Sliders and toggles change a separate "What if?" calculation without overwriting the original inputs. Simulator state is saved locally and can be cleared with the reset button.
- **Three Sliders:** Adjust the monthly savings/income level, monthly expenses, and real investment return for the hypothetical projection.
- **14 Built-in Scenarios:**
  - *Positive:* income +20%; financial assets +25%; expenses −15%; cost of living −30%; a one-off inheritance of 12 monthly incomes; property sale proceeds capped at 20 monthly incomes and property value; expenses −25% after 18 years.
  - *Stress tests:* loss of income for the first 12 months before FIRE, with expenses continuing and income then resuming; financial assets −30%; mortgage payments of 35% of monthly income for 20 years; car payments of 20% of monthly income for 5 years; immediate expense of five base monthly incomes (paid from liquid and then financial assets, with any shortfall carried as debt); expenses +25%; child/dependent costs +25% of expenses for 18 years.
- **Scenario Income Bases:** Lost income and mortgage/car payments include the salary-increase scenario. Inheritance, property sales and large one-off expenses use the original monthly income.
- **Interactive Trajectory Chart:** Compare projected capital with required capital through the selected life-expectancy horizon.

The projection assumes constant return and inflation. Other taxes, market-event ordering, and income inflation are excluded. Results are estimates under the entered assumptions, not forecasts or guarantees. The Audit and exported reports always use the base inputs, while simulator changes affect the FIRE tab.

---

## 🌐 Languages & Localization

- **Application Languages (6 supported languages):**
  - 🇬🇧 **English** — default language for all other system locales.
  - 🇷🇺 **Russian** — automatically selected for `ru` and `be` locales.
  - 🇩🇪 **German** — automatically selected for `de` locales.
  - 🇫🇷 **French** — automatically selected for `fr` locales.
  - 🇮🇹 **Italian** — automatically selected for `it` locales.
  - 🇪🇸 **Spanish** — automatically selected for `es` locales.
  - *Detection:* The interface follows the current Android system language when opened and when the locale configuration changes. The detected language is saved locally.
- **Currency symbols:** `$`, `€`, `₽`, `₴`, `₸`, `Br`, `֏`, `£`, `¥`, `CHF`, `C$`, `A$`, `₹`. Values are not converted between currencies.

---

## 📋 Requirements

| Parameter | Current configuration / verification |
| :--- | :--- |
| **Minimum Android** | Android 7.0 (API 24) |
| **Target / compile SDK** | API 36 / SDK 36.1 |
| **Release APK native libraries** | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` |
| **Runtime checks, 2026-11-06** | AOSP x86_64 emulators on API 24 and 36: installation, cold start, four tabs, and resume |
| **Internet permission** | Not requested |
| **Build tools** | Gradle Wrapper 9.3.1, AGP 9.1.1, Kotlin 2.2.10; JDK 17 supported, JDK 21 used for local verification |

Hardware RAM and installed-size requirements have not been benchmarked. Emulator checks and their exact scope are recorded in the [verification report](./docs/release-readiness-1.0.1.md).

---

## 🏗 Technical Notes & Architecture

```
app/src/main/java/com/example/
├── data/
│   ├── model/              # FinancialInputData, CalculatedMetrics, TrajectoryPoint
│   └── repository/         # LocalPreferencesManager (SharedPreferences)
├── domain/                 # Calculator, evaluator, projection engine, scales, scenarios, audit
├── ui/
│   ├── components/         # MetricCard, ScoreGauge, FireTrajectoryChart, ScenarioTogglesPanel
│   ├── screens/            # InputDataScreen, MetricsScreen, AuditScoreScreen, FireRetirementScreen
│   ├── theme/              # Color, Theme, Type (Material 3 palette)
│   ├── FinanceApp.kt       # Root Scaffold, TopAppBar & NavigationBar
│   └── MainViewModel.kt    # MVVM StateFlow Coordinator & Real-Time Calculation Engine
└── util/
    ├── Formatters.kt       # Currency, ratio, percentage & score number formatters
    └── localization/       # AppLanguage, AppStrings, StringsRu, StringsEn, StringsDe, StringsFr, StringsIt, StringsEs
```

### Architecture Highlights
- **MVVM:** Financial calculations live in `domain/`; screens read input, metrics, and simulation state from `MainViewModel`.
- **Reactive State Management:** Kotlin Coroutines and `MutableStateFlow` / `StateFlow` with `collectAsStateWithLifecycle`.
- **No app network permission:** The manifest does not request internet access. Android's share sheet can hand a report to an app selected by the user.
- **Compose UI:** Four scrollable screens, reusable metric and scenario components, and a capital trajectory chart.

---

## 🧪 Tests & Quality Assurance

The project includes automated JVM unit and Robolectric integration test suites:
- **Formula Accuracy Tests:** Precision validation of Cash Flow, Savings Rate, Net Worth, Fisher Real Return, and Fidelity multiplier steps.
- **First-Launch & Persistence Tests:** Demonstration defaults, restored input and simulator state, numeric validation, active-tab persistence, and recalculation after resume.
- **Stress-Test Recalculations:** Automated testing of dynamic simulator scale bounds and scenario stacking.
- **Localization & Text Assertions:** Formatting, plural forms, model assumptions, and audit icon/status consistency across all six languages.

### Running Tests Locally

The former GitHub Actions workflow used JDK 17 and was intentionally removed by the owner. Checks and release publication are manual. Local JVM/Robolectric checks and screenshot generation use JDK 21. The shared Robolectric configuration in `app/src/test/resources/robolectric.properties` specifies API 35; localization/formatting suites also run on API 28. Separate emulator checks covered API 24 and 36. See the [dated results](./docs/release-readiness-1.0.1.md) for the tested snapshot and limits of those checks.

```bash
# Run all unit and Robolectric tests
bash ./gradlew testDebugUnitTest

# Run specific test suite
bash ./gradlew testDebugUnitTest --tests "com.example.MainActivityRobolectricTest"
```

Use `--offline` when dependencies are already cached. A fresh build needs the Android SDK and network access to download build dependencies; the installed app works offline.

---

## 📦 Building & Installation

Install Android SDK Platform `android-36.1` and Build Tools `36.0.0`, and select JDK 17 or JDK 21 (used for local verification). Set `ANDROID_HOME` or a local `sdk.dir` entry in `local.properties`; keep that file and signing keys out of Git. Use the checked-in Gradle Wrapper.

### 1. Clone the repository
```bash
git clone https://github.com/volmir/personal_finance.git
cd personal_finance
```

### 2. Build Debug APK
```bash
bash ./gradlew assembleDebug
```
The APK will be generated at: `app/build/outputs/apk/debug/app-debug.apk`.

### 3. Build Release APK
```bash
bash ./gradlew lintRelease assembleRelease
```
With `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`, and `KEY_ALIAS` set for your release keystore, the signed APK will be generated at `app/build/outputs/apk/release/app-release.apk`. Without signing configuration, Gradle produces `app-release-unsigned.apk`.

---

## 🏪 Distribution

Distribution uses signed GitHub Releases:

- 📦 **[GitHub Releases](https://github.com/volmir/personal_finance/releases):** Signed APKs, APK checksums, and public signing certificate information.
- 🤖 **[F-Droid Inclusion Guide](./FDROID_SETUP.md):** Prepare and test the build recipe in advance. Submit to the official repository no earlier than **January 10, 2027**, after three months of active development since October 10, 2026, unless a documented policy exception applies. Inclusion remains subject to review.
- 🚀 **Manual release:** The owner intentionally removed the GitHub Actions release workflow. Build, sign with the existing release key, verify the APK and prepare its checksum and certificate information manually; publish only after explicit author approval. See the [1.0.3 preparation checklist](./docs/release-prep-1.0.3.md).
- 📁 **Fastlane Metadata:** The single source of store titles and descriptions is [fastlane/metadata/android](./fastlane/metadata/android): `title.txt`, `short_description.txt`, and `full_description.txt` for `ru-RU`, `en-US`, `de-DE`, `es-ES`, `fr-FR`, and `it-IT`. Historical `v1.0` release notes remain in `changelogs/1.txt`; release notes for `v1.0.1` (`versionCode = 2`) are in `changelogs/2.txt`, and notes for `v1.0.2` (`versionCode = 3`) are in `changelogs/3.txt`. Draft notes for `1.0.3` (`versionCode = 4`) are in `changelogs/4.txt`. Screenshots are in `images/phoneScreenshots/` for each locale. The published app version is `1.0.2 / 3`. Future release tags require an explicit author request; published tags are never moved.
- 📄 **OSI-Approved License:** [MIT License](./LICENSE) in the project root.

For `v1.0.1`, `fdroid lint` and a local build in the official F-Droid buildserver container passed; the Binaries check verified reproducibility against the published signed APK. For `v1.0`, a local rebuild in the official F-Droid buildserver container passed comparison with the published APK using `apksigcopier`. For `v1.0.2`, the recipe entry was added after publication, the official F-Droid container build passed, and the published APK was verified against both the container build and an independent rebuild from the tag with `apksigcopier`. The [F-Droid guide](./FDROID_SETUP.md) records the verification and recipe for retaining the developer's signature. Official repository verification and inclusion are still pending.

The development snapshot recorded on 2026-11-06 built with SDK 36.1 in the official F-Droid container. This is a local compatibility check, not a build on F-Droid's production infrastructure or proof that the next signed release is reproducible. `lintRelease` completed with 0 errors and 38 warnings; see the [verification report](./docs/release-readiness-1.0.1.md).

The 1.0.3 store materials include 30 screenshots: four main tabs and an active simulation in each of the six languages, at 1080×2400. The generator captures the Compose interface in the light theme on Robolectric. With the fixed calculation date 2026-11-02, the first-launch example shows a total score of 6.2 out of 10 and a liquid reserve of $15,000 covering 3.12 months of expenses. Run with JDK 21 and the Android SDK:

```bash
GENERATE_STORE_SCREENSHOTS=1 bash ./gradlew testDebugUnitTest --tests com.example.StoreScreenshotsTest --rerun-tasks
```

---

## ⚠️ Developer Disclaimer

> **Important:** This project is a personal development and is provided solely for informational purposes "as is". The author is not responsible for any malfunctions, data loss, or other damages arising from the use of this software. All calculations, formulas, metrics, and simulations are for informational purposes only and do not constitute individual financial, investment, or tax advice. You use this tool at your own risk.
> 
> *Note:* This application is not affiliated with or endorsed by Fidelity Investments and solely uses publicly available research milestones and educational benchmarks.

---

## 📄 License

This project is open source and available under the terms of the **[MIT License](./LICENSE)**.

Icon provenance, adaptation, and licensing notes are recorded in [docs/icon-source.md](./docs/icon-source.md).


---

## 💬 Feedback and Community

Questions about the app, FIRE assumptions, and feature ideas: **[GitHub Discussions](https://github.com/volmir/personal_finance/discussions)**.

Reproducible bugs, calculation errors, and interface problems: **[Report an issue](https://github.com/volmir/personal_finance/issues/new/choose)** using the guided forms.

See [FEEDBACK.md](./docs/FEEDBACK.md) for Russian and English guidance. The [video walkthrough](https://www.youtube.com/watch?v=BnHzJTz49Uo) demonstrates the main workflows.

Please use fictional financial figures when reporting problems. Do not post private balances, account information, or personal documents.
