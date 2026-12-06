# Complete App Description

**Personal Finance & FIRE Audit** is an Android app for manually recording a monthly budget and balance sheet, calculating financial indicators, and modeling a FIRE (Financial Independence, Retire Early) scenario. It is a calculator and educational tool, with no connection to banks.

This document describes the working version **1.0.3 / versionCode 4**, prepared for a future release. It is not published and has no release tag. The published version remains [v1.0.2 / versionCode 3](https://github.com/volmir/personal_finance/releases/tag/v1.0.2); its checks are recorded in [the 1.0.2 report](docs/release-readiness-1.0.2.md). Current preparation and verification limits are recorded in [the 1.0.3 checklist](docs/release-prep-1.0.3.md).

## App Screens

### 1. Input Data

The user enters:

- monthly income and expenses;
- liquid assets, financial assets, and the full estimated value of property;
- total liabilities;
- expected nominal return, inflation, and the capital-gains tax rate;
- birth date and the life-expectancy age through which the projection runs.

Expandable guidance with category examples is available for income, expenses, assets, liabilities, investments, and planning-horizon parameters. The reserve uses liquid assets by default on new installations. The emergency-fund toggle adds financial assets to the reserve, and existing installations keep their reserve setting after updates. Older installations without a saved setting continue to include financial assets. The initial form contains demonstration values identified in the code as US averages; these are a starting example, not an assessment of the user or local statistics.

Users can choose among 13 currency symbols: `$`, `€`, `₽`, `₴`, `₸`, `Br`, `֏`, `£`, `¥`, `CHF`, `C$`, `A$`, `₹`. The selection changes the displayed symbol without converting amounts or using exchange rates.

Enter property at its full value and debts separately. Amounts range from 0 to 1,000,000,000,000. Money is displayed and entered to two decimal places, except yen, which uses whole units; accepted input is rounded HALF_UP to that precision. Percentage input uses two decimal places. Nominal return and inflation are limited to −50% through 100%; the entered capital-gains tax rate is limited to 0% through 100%.

Base monetary metrics are rounded to the selected currency precision before dependent ratios are calculated.

The keyboard supports moving to the next field and completing entry; the lower fields remain reachable while the keyboard is visible. The birth date is displayed in the interface language and edited in ISO format. The total-assets formula and real-return formula are available in their category hints.

The life-expectancy input must be greater than the current age and no more than 120. While an empty or invalid draft is shown, a hint identifies the saved value used in calculations. If a birth-date change exhausts the saved horizon, the app reports that condition rather than automatically extending the horizon. Current age and the remaining planning horizon are calculated in whole years. Age is recalculated when the app resumes.

### 2. Financial Metrics

The app calculates nine metrics:

1. **Cash Flow:** monthly income minus monthly expenses.
2. **Savings Rate:** cash flow divided by income, expressed as a percentage.
3. **Emergency Fund:** liquid assets plus financial assets when the toggle is enabled.
4. **Safety Months:** the reserve divided by monthly expenses.
5. **Debt Ratio:** liabilities divided by total assets.
6. **Net Worth:** all assets minus liabilities.
7. **Fidelity Benchmark:** compares eligible capital against annual income multiplied by an age-based factor. Eligible capital is `liquid + financial − max(0, liabilities − property)` and can be negative. The app uses 0.5x up to age 25, then interpolates through 1x at 30, 3x at 40, 6x at 50, 8x at 60, and 10x at 67; the factor remains 10x thereafter. An invalid birth date or zero income-based target makes the benchmark unavailable.
8. **Financial Freedom Ratio (CFS):** net worth, including property, divided by annual expenses. It expresses net worth in years of expenses. Readiness to live on capital income is assessed on the FIRE tab, which uses investable capital.
9. **Real Return:** nominal return adjusted for inflation using the Fisher equation: `(1 + nominal return) / (1 + inflation) − 1`. The model applies a lower limit of −50% to the resulting real return.

Values are accompanied by color-coded assessments and brief explanations. Metric formulas expand on tap, and the information control sits next to the value.

Cash flow and savings rate at or below zero are negative indicators in the metrics view. A cash surplus is neutral through a savings rate of 20% and positive above 20%. With positive total assets, net worth is green at 70% of assets or above, neutral from zero to below 70%, and negative below zero. This green threshold matches a debt ratio of 30% or below at the same currency precision. Fidelity is positive at 100% of its target or above, neutral from 70% up to but excluding 100%, and negative below 70%. When Fidelity is unavailable, the audit explains the missing prerequisite.

Zero denominators have explicit boundary rules. With no income, savings rate is −100% for a deficit and 0% otherwise. With no assets, debt ratio is positive infinity when liabilities exist, a critical case worth 0 points, and 0 when there are no liabilities. With zero expenses, the underlying formulas still produce 12 safety months for a positive reserve and 0 for a zero reserve. They produce CFS values of 30, −1 or 0 according to the sign of net worth. The metrics screen shows safety months and CFS as unavailable in this case and still displays the emergency fund amount.

### 3. Analysis

The working version scores nine indicators on a 0–10 integer scale. Eight contribute to the total.

| Group | Group weight | Component weights |
| --- | ---: | --- |
| Budget | 25% | Cash flow 5%, savings rate 20% |
| Reserve | 25% | Emergency fund 5%, safety months 20% |
| Debt | 15% | Debt ratio 10%, net worth 5% |
| Capital | 35% | Fidelity 10%, CFS 25% |

Both budget indicators use the savings rate scale when income and cash flow are positive. Their combined 25% weight reflects a single aspect of the budget. The audit text and ✅ still indicate a surplus when the cash flow card is neutral.

Net worth scores 0 below zero and 5 at zero. With positive net worth and positive assets, the score is 6 below a 55% share of assets, then 7, 8, 9 and 10 starting at 55%, 70%, 85% and 95%, respectively.

Real return receives a separate forecast rating with zero weight. Each group averages the available component scores using their weights. The group keeps its original weight unless all its components are unavailable, in which case the total is normalized over the remaining groups. Coverage is the sum of the original weights of the available components. The total requires at least 75% coverage. The app checks for zero income, expenses, assets and liabilities together first, then for a lack of scorable groups, then for coverage below 75%. The minimum is a product rule without scientific validation. Partial and full assessments are comparable only as a rough guide. See the [assessment methodology](docs/financial-assessment-methodology.md).

With positive expenses, CFS stages follow inclusive lower and exclusive upper bounds. The CFS and reserve scores are unavailable when expenses are zero.

| CFS range | Component score | Indicator status |
| --- | ---: | --- |
| CFS < 0 | 0 | Negative |
| CFS >= 0 and < 0.5 | 2 | Negative |
| CFS >= 0.5 and < 2 | 4 | Negative |
| CFS >= 2 and < 5 | 6 | Neutral |
| CFS >= 5 and < 15 | 8 | Positive |
| CFS >= 15 and < 30 | 9 | Positive |
| CFS >= 30 | 10 | Positive |

Negative net worth or liabilities without assets caps the total at 6.0. The total is rounded HALF_UP to one decimal. Its color is red below 3.5, yellow from 3.5 to below 7.0, and green from 7.0, with the excellent rating starting at 8.5. Component scores use red for 0–4, yellow for 5–7, and green for 8–10. The audit groups use each metric's qualitative status from the shared evaluator.

The top-bar badge and audit gauge share the same total. Each audit card shows its own score or explains its unavailability. The screen shows coverage for a partial total. When the total is unavailable, the gauge is hidden and the badge is neutral. For insufficient coverage, the screen shows both the actual and minimum percentages. It groups unavailable indicators in their own section when present. The methodology, model assumptions and disclaimer expand independently.

The store screenshots use the initial demo profile as of 2026-11-02. It shows a complete assessment of 6.2 out of 10 and a $15,000 reserve, covering 3.125 months of expenses and displayed as 3.12 months in English. See the [fixed-date calculation](docs/release-prep-1.0.3.md#exp-10-финальная-сверка--06122026).

Three reports use base inputs and Android's share menu.

- **Export assessment** includes the total or its unavailability, the brief conclusion, coverage for a partial total or actual and required coverage when insufficient, the nine individual scores and metric values where available, and the FIRE timing estimate.
- **Export financial audit** includes the qualitative conclusion and explanations for all nine indicators, including unavailable indicators and forecast real return. It omits scoring numbers, weights and the coverage percentage.
- **Export results** includes inputs, metrics, the assessment with nine scores and coverage for a partial total or actual and required coverage when insufficient, and the FIRE section.

### 4. FIRE & "What if?"

The screen shows the projected time and age at which FIRE is reached, the required capital, and a chart comparing projected capital with required capital through the selected life-expectancy age. Separate messages identify an invalid age, an exhausted horizon, and a FIRE point that is unattainable under the current assumptions; unavailable target values are displayed as `—`.

**Starting FIRE position**

```text
B0 = L + F − max(0, D0 − P) − U
```

Here `L` and `F` are liquid and financial assets after scenario adjustments, `P` is the remaining property value, `D0` is original debt and `U` is new uncovered scenario debt. Property stays outside the invested balance. Payments on original debt up to `P` are assumed to be included in the entered expenses. Raising that debt within `P` at the same expenses can leave FIRE unchanged. Original debt above `P` and the entire uncovered scenario debt reduce the starting position.

Negative values on the chart represent a funding deficit. The model applies investment returns to positive capital and assumes 0% real interest on the deficit. Future savings cover it before building investments. The model treats all positive available capital and subsequent savings as invested, even without current financial assets. Creditworthiness, actual interest and loan terms are outside the projection. Reaching FIRE gives no assurance that actual loans will be fully repaid, especially the part treated as covered by `P`.

**Required capital** uses the present value `V` of remaining retirement expenses before tax and their undiscounted sum `W`. Both include applicable temporary expenses and deferred reductions. The model uses a constant real return and discounts the expenses through the selected life-expectancy age. It does not use the 4% rule or the Trinity Study.

```text
gainShare = clamp(1 − V/W, 0, 0.95) when W > 0, otherwise 0
effectiveRate = clamp(enteredTaxPercent / 100 × gainShare, 0, 0.50)
requiredCapital = V / (1 − effectiveRate)
```

This is an estimate of the tax on gains used to fund future expenses. It ignores tax cost basis and uses the same rules regardless of current asset composition. The effective rate is zero for an invalid age, exhausted horizon, zero retirement expenses or real return at most 0.01%. When FIRE is unreachable, the export reports 0% because there is no retirement point at which to estimate the rate. After FIRE the chart uses the tax factor fixed at the modeled retirement date. Other taxes, the sequence of market returns and income inflation are outside the projection.

**Time to FIRE** is the first point at which the projected position is nonnegative and covers the target. The model checks from today in 0.01-year steps and excludes the end of the horizon. The horizon is life expectancy minus current age, using full years. If no point qualifies, FIRE is unreachable and the chart continues accumulation without a retirement marker. A crossing between grid points may be missed.

FIRE durations and projected retirement ages are displayed to tenths of a year without trailing zeros. A small positive time that rounds to zero has a separate label. The simulation has a pinned three-row comparison with the base time, retirement age and time change, plus an active-change count and reset control.

Target capital in the app and export, along with capital amounts on the chart axis, selected points and accessibility descriptions, are rounded HALF_UP to whole currency units. The FIRE calculation keeps its full precision.

**Three simulator sliders** adjust monthly savings/income, expenses, and the real-return adjustment. Changes apply to a separate "What if?" calculation without overwriting the original financial inputs. Slider state is bounded after input changes, scenario changes, and restoration from local storage. Return adjustments respect the nominal-return limits at the selected inflation rate. Metrics, Audit, and exported reports use the base calculation; the FIRE tab shows the simulation while it is active.

**14 built-in scenarios:**

- income increases by 20%;
- financial assets increase by 25%;
- ongoing expenses decrease by 15%;
- expenses decrease by 30% after relocation;
- a one-off inheritance/gift equals 12 monthly incomes;
- property sale proceeds are capped at the lower of property value and 20 monthly incomes;
- expenses decrease by 25% after 18 years;
- job-loss stress: the first 12 months before FIRE suspend monthly income, including any simulated raise, with expenses continuing and income then resuming;
- financial assets decrease by 30%;
- mortgage payments equal 35% of monthly income for 20 years;
- car payments equal 20% of monthly income for 5 years;
- an immediate one-off expense equals five base monthly incomes, paid from liquid assets first and then financial assets, with any shortfall carried as new uncovered debt;
- expenses increase by 25%;
- child or dependent costs add 25% of original expenses for 18 years.

Sliders and scenarios can be reset. Simulator state is saved locally between app launches.

Lost income and mortgage/car payments use income after the salary-increase scenario. Inheritance, property-sale limits, and the large one-off expense use the original monthly income. A property sale transfers the capped amount from property to liquid assets. One-off expenses consume liquid assets first, then financial assets; an uncovered remainder becomes additional debt. Permanent expense multipliers combine multiplicatively, and the expense slider cannot reduce ongoing expenses below 10% of the original monthly expenses.

## Language, Storage & Limitations

- The interface supports 6 languages: English (default), Russian (for system locales `ru` and `be`), German (`de`), French (`fr`), Italian (`it`), and Spanish (`es`). The language is selected automatically from the Android system locale without additional interface controls.
- The app runs on Android 7.0 (API 24) and later. Emulator checks at API 24 and 36 recorded in the 1.0.2 report apply to that published version; checks of the prepared 1.0.3 APK are recorded separately in its preparation checklist.
- Scroll positions, filters and disclosure states are retained when navigating between tabs. Simulator state and base inputs remain separate.
- The app does not request the `INTERNET` permission; inputs and calculations are processed locally. Reports are shared only at the user's initiative through Android and an app of their choice.
- The app does not connect to banks, import transactions, or download market quotes or exchange rates.
- Inputs, the current tab, detected language, and simulator state are saved in local preferences. Invalid stored numeric values are restored to valid defaults or bounds. System-language changes are reflected when the app observes the updated locale configuration.
- The projection assumes a constant real return and relies on user-entered amounts and simplified scenarios. It is not a promise of returns or personalized financial, investment, or tax advice.
- The assessment is an author-defined heuristic. Reserve and safety months are closely related, and debt and capital measures can overlap. Fidelity is a general age-and-income benchmark. A planned drawdown can reduce the budget score, and the constant-return FIRE projection does not model the order of market gains and losses. CFS includes property and FIRE evaluates investable capital separately. The app is not affiliated with Fidelity Investments.
