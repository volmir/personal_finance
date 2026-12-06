package com.example.util.localization

val StringsEn: AppStrings = object : AppStrings {
    override val language: AppLanguage = AppLanguage.EN

    override val appName: String = "Finance & FIRE"
    override val tabInputTitle: String = "Input Data & Parameters"
    override val tabInputShort: String = "Inputs"
    override val tabMetricsTitle: String = "Calculated Metrics"
    override val tabMetricsShort: String = "Metrics"
    override val tabScoresTitle: String = "Score Breakdown & Financial Audit"
    override val tabScoresShort: String = "Analysis"
    override val tabFireTitle: String = "Financial Independence, Retirement, FIRE"
    override val tabFireShort: String = "FIRE"
    override val quickScorePrefix: String = "Score"

    override val sampleDataNoticeMessage: String = "Sample values are pre-filled on first launch — review and replace them with your own"
    override val sampleDataNoticeConfirm: String = "Got it"

    override val block1Title: String = "1. Income & Expenses"
    override val block1Subtitle: String = "Monthly cash inflows and outflows"
    override val monthlyIncomeLabel: String = "Income (monthly)"
    override val monthlyExpensesLabel: String = "Expenses (monthly)"
    override val incomeBreakdownName: String = "Income"
    override val incomeHintCollapsed: String = "What is included in \"Income\"? (hint)"
    override val incomeHintExpanded: String = "Hide structure of \"Income\""
    override val expensesBreakdownName: String = "Expenses"
    override val expensesHintCollapsed: String = "What is included in \"Expenses\"? (hint)"
    override val expensesHintExpanded: String = "Hide structure of \"Expenses\""
    override val breakdownInstruction: String = "Calculate and add up your items from the list below yourself, and enter the resulting total in the field above."
    override val breakdownInstructionIcon: String = "💡 "
    override val breakdownCategoryTitleFormat: (title: String) -> String = { title -> "• $title" }
    override val breakdownCategoryItemFormat: (item: String) -> String = { item -> "    – $item" }
    override val incomeCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Employment & Salary",
            items = listOf(
                "Primary employment (base salary, bonuses, overtime)",
                "Secondary job, moonlighting, part-time work"
            )
        ),
        BreakdownCategory(
            title = "Business & Self-Employment",
            items = listOf(
                "Net profit from owned business / sole proprietorship",
                "Freelancing, consulting, side gigs, one-off services"
            )
        ),
        BreakdownCategory(
            title = "Passive & Investment Income",
            items = listOf(
                "Interest on bank deposits and high-yield savings accounts",
                "Stock dividends and bond coupon payments",
                "Rental income from real estate or vehicles",
                "Royalties, intellectual property"
            )
        ),
        BreakdownCategory(
            title = "Social & Other Inflows",
            items = listOf(
                "Pensions, government benefits, subsidies",
                "Child support, regular family assistance",
                "Tax refunds, cashbacks"
            )
        )
    )
    override val expensesCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Essential Living Expenses",
            items = listOf(
                "Groceries and household goods",
                "Rent or primary mortgage interest/payments",
                "Utilities (electricity, gas, water, heating)",
                "Telecommunications, internet, mobile plans"
            )
        ),
        BreakdownCategory(
            title = "Transportation & Commute",
            items = listOf(
                "Public transit, commuter passes",
                "Fuel, parking, car wash",
                "Vehicle maintenance, insurance, repairs",
                "Taxis, ride-sharing, car sharing"
            )
        ),
        BreakdownCategory(
            title = "Health & Personal Care",
            items = listOf(
                "Medications, doctor visits, dental care, health insurance",
                "Clothing, footwear, personal grooming",
                "Sports, fitness memberships, athletic clubs"
            )
        ),
        BreakdownCategory(
            title = "Leisure, Education & Family",
            items = listOf(
                "Dining out, coffee shops, food delivery",
                "Entertainment, movies, travel, hobbies",
                "Education, courses, books, children's activities",
                "Gifts, charity, miscellaneous unexpected expenses"
            )
        ),
        BreakdownCategory(
            title = "Debt Service",
            items = listOf(
                "Monthly minimums and payments on personal loans and credit cards"
            )
        )
    )
    override val cashFlowTitle: String = "Cash Flow:"
    override val cashFlowFormula: String = "(Income - Expenses)"
    override val savingsRateTitle: String = "Savings Rate:"
    override val savingsRateFormula: String = "(Cash Flow / Income) * 100%"

    override val block2Title: String = "2. Assets (Σ)"
    override val block2Subtitle: String = "Liquid, financial and physical wealth accumulation"
    override val liquidAssetsLabel: String = "Liquid (cash, checking, demand deposits)"
    override val financialAssetsLabel: String = "Financial (stocks, bonds, ETFs, brokerage)"
    override val propertyAssetsLabel: String = "Physical / Property (real estate, vehicles, valuables)"
    override val assetsBreakdownName: String = "Assets"
    override val assetsHintCollapsed: String = "What is included in \"Assets\"? (hint)"
    override val assetsHintExpanded: String = "Hide structure of \"Assets\""
    override val assetsCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Liquid Assets",
            items = listOf(
                "Cash holdings in any currency",
                "Balances on checking and debit accounts",
                "High-yield savings accounts and money market funds",
                "Short-term deposits (up to 1-3 months)"
            )
        ),
        BreakdownCategory(
            title = "Financial (Investment) Assets",
            items = listOf(
                "Equities, ETFs, mutual funds",
                "Bonds (government, municipal, corporate)",
                "Brokerage balances and tax-advantaged accounts",
                "Long-term fixed certificates of deposit",
                "Precious metals (bullion, allocated accounts, coins)",
                "Cryptocurrencies and digital assets",
                "Retirement plan balances (401k, IRA, pensions)"
            )
        ),
        BreakdownCategory(
            title = "Physical (Property) Assets",
            items = listOf(
                "Residential real estate (primary home, apartment, land)",
                "Commercial real estate, parking spaces, garages",
                "Vehicles (cars, motorcycles, boats)",
                "Machinery, equipment, antiques, fine jewelry",
                "Equity share in privately held operating businesses"
            )
        )
    )
    override val totalAssetsTitle: String = "Assets (Σ):"
    override val totalAssetsFormula: String = "(Liquid + Financial + Property)"
    override val toggleEmergencyFundTitle: String = "Include financial assets in emergency buffer"
    override val toggleEmergencyFundSubOn: String = "Buffer = Liquid + Financial"
    override val toggleEmergencyFundSubOff: String = "Buffer = Liquid Only"

    override val block3Title: String = "3. Liabilities"
    override val block3Subtitle: String = "Debt obligations, loans, credit cards and mortgages"
    override val liabilitiesLabel: String = "Liabilities (all debts and obligations)"
    override val liabilitiesBreakdownName: String = "Liabilities"
    override val liabilitiesHintCollapsed: String = "What is included in \"Liabilities\"? (hint)"
    override val liabilitiesHintExpanded: String = "Hide structure of \"Liabilities\""
    override val liabilitiesCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Secured & Long-Term Debt",
            items = listOf(
                "Remaining principal on residential mortgage",
                "Auto loans (remaining balance)",
                "Collateralized home equity loans"
            )
        ),
        BreakdownCategory(
            title = "Consumer & Short-Term Loans",
            items = listOf(
                "Unsecured personal bank loans",
                "Outstanding credit card balances and revolving lines",
                "Installment plans, BNPL services, microloans"
            )
        ),
        BreakdownCategory(
            title = "Personal & Private Debts",
            items = listOf(
                "Debts owed to relatives, friends or colleagues",
                "Private promissory notes and personal loans"
            )
        ),
        BreakdownCategory(
            title = "Other Financial Obligations",
            items = listOf(
                "Back taxes, unpaid legal claims, fines",
                "Delinquent utility bills"
            )
        )
    )
    override val netWorthTitle: String = "Net Worth:"
    override val netWorthFormula: String = "(Assets - Liabilities)"

    override val block4Title: String = "4. Investments, Inflation & Taxes"
    override val block4Subtitle: String = "Parameters of return, purchasing power, and capital gains tax"
    override val nominalReturnLabel: String = "Nominal return %"
    override val inflationLabel: String = "Inflation %"
    override val capitalGainsTaxLabel: String = "Capital gains tax (%)"
    override val capitalGainsTaxBreakdownName: String = "Capital Gains Tax"
    override val capitalGainsTaxHintCollapsed: String = "How is capital gains tax calculated? (hint)"
    override val capitalGainsTaxHintExpanded: String = "Hide capital gains tax details"
    override val capitalGainsTaxInstruction: String = "Enter your capital gains tax rate. The model estimates the effective rate on retirement withdrawals."
    override val capitalGainsTaxFormula: String = "Effective rate e = clamp(Entered rate × g, 0%, 50%)\nTarget capital = V / (1 − e)"
    private val fireTaxExplanation: List<String> = listOf(
        "Capital-gains tax is estimated in a simplified way, even if you hold no financial assets today. The estimate ignores the tax cost basis.",
        "W is the sum of remaining retirement expenses and V is their present value before tax. Both include temporary expenses and deferred expense reductions.",
        "Estimated share funded by gains g = clamp(1 − V/W, 0%, 95%) (when W > 0, otherwise 0)",
        "The effective rate is zero when expenses are zero, age is invalid, the horizon has ended or the real return is at most 0.01%. The full results export shows 0% if FIRE is unreachable because there is no retirement point at which to estimate the rate."
    )
    override val capitalGainsTaxCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = capitalGainsTaxBreakdownName,
            items = fireTaxExplanation
        )
    )
    override val investmentsBreakdownName: String = "Investments & Inflation"
    override val investmentsHintCollapsed: String = "What to consider in \"Investments & Inflation\"? (hint)"
    override val investmentsHintExpanded: String = "Hide hint for investments and inflation"
    override val investmentsCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Nominal Capital Return (% p.a.)",
            items = listOf(
                "Weighted average expected return of your total investment portfolio",
                "Interest yields from bank deposits and savings accounts",
                "Bond coupons and anticipated stock dividend yields",
                "Developed markets benchmark (US, EU, etc.): 6–9% in hard currency",
                "Emerging markets benchmark: 10–16% in local national currency"
            )
        ),
        BreakdownCategory(
            title = "Expected Annual Inflation (% p.a.)",
            items = listOf(
                "Central banks' official targets and economic forecasts",
                "Personal household inflation based on your living expenditure basket",
                "Historical average inflation rate over the past 5–10 years",
                "Developed markets benchmark: 2–3% annually (historically 2–4%)",
                "Emerging markets benchmark: typically 5–9% annually"
            )
        ),
        BreakdownCategory(
            title = "Real Capital Return (Fisher Equation)",
            items = listOf(
                "Formula: ((1 + Nominal Return) / (1 + Inflation) - 1) * 100%",
                "Inflation-adjusted growth of real purchasing power",
                "Typical real return benchmark: 3–5% p.a. for developed markets and 3–6% for emerging markets",
                "A positive rate (> 0%) protects wealth against depreciation and grows capital"
            )
        )
    )
    override val realReturnTitle: String = "Real Capital Return:"
    override val realReturnFormula: String = "(1 + Nominal Return) / (1 + Inflation) - 1"

    override val block5Title: String = "5. Age & Planning Horizon"
    override val block5Subtitle: String = "Parameters for retirement planning"
    override val birthDateLabel: String = "Birth date (YYYY-MM-DD)"
    override val invalidBirthDateError: String = "Please specify a valid birth date"
    override val lifeExpectancyLabel: String = "Life expectancy (yrs)"
    override val lifeExpectancyError: String = "Life expectancy must be greater than your current age and no more than 120 years"
    override val lifeExpectancyUsedValueFormat: (years: Int) -> String = { years -> "Calculation: $years ${plural(years, yearPluralForms)}" }
    override val fireHorizonBreakdownName: String = "Age & FIRE Horizon"
    override val fireHorizonHintCollapsed: String = "How to determine age and life expectancy? (hint)"
    override val fireHorizonHintExpanded: String = "Hide hint for age and horizon"
    override val fireHorizonInstruction: String = "Enter your date of birth and expected life expectancy, using the benchmarks and recommendations below."
    override val fireHorizonCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Birth Date and Current Age",
            items = listOf(
                "Used to calculate age-based capital benchmark milestones (Fidelity)",
                "Defines remaining accumulation timeline for compound wealth compounding",
                "Guides optimal asset allocation between growth and capital preservation"
            )
        ),
        BreakdownCategory(
            title = "Target Life Expectancy (Years)",
            items = listOf(
                "The maximum age target covered by your financial retirement model",
                "Statistical demographic baselines: 75–85 for men, 80–90 for women",
                "For conservative financial safety, setting 85–95 years is recommended",
                "Choosing a higher age extends the period for which expenses are planned."
            )
        ),
        BreakdownCategory(
            title = "Planning Horizon (Years)",
            items = listOf(
                "Formula: Target life expectancy minus Current age",
                "The overall period during which capital must sustain your living expenses",
                "Core mathematical parameter driving required FIRE capital calculations"
            )
        )
    )
    override val horizonTitle: String = "Planning Horizon:"
    override val horizonFormula: String = "(Life expectancy - Current age)"
    override val horizonValueFormat: (horizon: Int, age: Int) -> String = { horizon, _ -> "$horizon ${plural(horizon, yearPluralForms)}" }

    override val calculateButtonText: String = "View Metrics"
    override val exportButtonText: String = "Export Results"
    override val exportChooserTitle: String = "Export Results"

    override val metricsHeaderTitle: String = "Calculated Metrics"
    override val metricsHeaderSubtitle: String = "All key financial indicators with formulas & evaluation"
    override val categoryAll: String = "All"
    override val categoryCashFlow: String = "Cash Flow"
    override val categoryCapitalRisks: String = "Capital & Risks"
    override val categoryBenchmarks: String = "Benchmarks"
    override val metricCardInfo: String = "Info"
    override val metricCardHide: String = "Hide"
    override val metricCardFormulaPrefix: String = "Formula: "
    override val metricCardExpand: String = "Expand"
    override val metricCardCollapse: String = "Collapse"

    override val metricCashFlowTitle: String = "Cash Flow"
    override val metricCashFlowFormula: String = "(Income - Expenses)"
    override val metricCashFlowDesc: String = "Cash Flow. Net movement of funds (inflows and outflows) per period.\n\n• Positive value (> 0): You earn more than you spend.\n• Zero or negative value (≤ 0): Income equals or is lower than expenses."
    override val metricCashFlowPositiveSub: String = "Positive cash surplus"
    override val metricCashFlowNeutralSub: String = "Income equals expenses"
    override val metricCashFlowNegativeSub: String = "Budget deficit"

    override val metricSavingsRateTitle: String = "Savings Rate"
    override val metricSavingsRateFormula: String = "(Cash Flow / Income) * 100%"
    override val metricSavingsRateDesc: (String, String) -> String = { neutral, positive -> "It is recommended to aim for a savings rate above ${positive}% of gross household income.\n\n• Less than or equal to ${neutral}%: Negative; above ${neutral}% and up to ${positive}%: Neutral; above ${positive}%: Positive." }
    override val metricSavingsRateSub: (String, String) -> String = { neutral, positive -> "Less than or equal to ${neutral}%: Negative; above ${neutral}% and up to ${positive}%: Neutral; above ${positive}%: Positive." }

    override val metricEmergencyFundTitle: String = "Emergency Fund"
    override val metricEmergencyFundFormula: String = "(Liquid Assets)"
    override val metricEmergencyFundDesc: String = "A personal safety net created to cover unforeseen emergencies (illness, job loss, emergency repairs) and safeguard financial stability without incurring high-interest debt."
    override val metricEmergencyFundSubLiquidPlusFin: String = "Liquid + Financial"
    override val metricEmergencyFundSubOnlyLiquid: String = "Liquid Only"

    override val metricSafetyMonthsTitle: String = "Emergency Buffer (Months)"
    override val metricSafetyMonthsFormula: String = "(Emergency Fund / Monthly Expenses)"
    override val metricSafetyMonthsDesc: (String, String, String) -> String = { neutral, positive, excellent -> "The number of months you can sustain baseline living expenses solely from your emergency reserves.\n\n• Minimum target: ${neutral}-${positive} months of core living costs (rent/mortgage, food, utilities, transport). Guarantees calm recovery during income gaps.\n• Ideal target: Up to ${excellent} months for comprehensive crisis resilience, especially for freelancers or households with dependents." }
    override val metricSafetyMonthsSub: (String, String, String) -> String = { neutral, positive, excellent -> "Norm: ${neutral}-${positive} mo, Ideal: ${excellent}+ mo" }
    override val monthsSuffix: String = "mo."

    override val metricDebtRatioTitle: String = "Debt-to-Asset Ratio"
    override val metricDebtRatioFormula: String = "(Liabilities / Assets)"
    override val metricDebtRatioDesc: (String, String, String, String) -> String = { zero, positive, neutral, critical -> "Measures the proportion of assets financed through debt obligations, reflecting financial risk exposure and dependency on creditors.\n\n• ${zero} - ${positive}: Strong financial solvency, most assets funded by equity\n• ${positive} - ${neutral}: Balanced leverage for most households\n• Above ${neutral}: High risk, excessive debt dependency\n• Above ${critical}: Liabilities exceed assets (insolvency risk)" }
    override val metricDebtRatioLowSub: String = "Low risk (excellent)"
    override val metricDebtRatioHighSub: String = "High debt risk"

    override val metricNetWorthTitle: String = "Net Worth"
    override val metricNetWorthFormula: String = "(Assets - Liabilities)"
    override val metricNetWorthDesc: String = "The total value of all assets minus all outstanding liabilities. This represents what you truly own outright after settling all obligations."
    override val metricNetWorthSubPrefix: String = "Total assets: "
    override val metricNetWorthNegativeSub: String = "Negative equity (deficit!)"
    override val metricNetWorthAssetsFormat: (prefix: String, amount: String) -> String = { prefix, amount -> "$prefix$amount" }
    override val metricNetWorthNegativeAssetsFormat: (prefix: String, amount: String, negative: String) -> String = { prefix, amount, negative -> "$prefix$amount ($negative)" }

    override val metricFidelityTitle: String = "Benchmark: Fidelity Capital Milestones"
    override val metricFidelityFormula: String = "Annual Income * Multiplier"
    override val metricFidelityDesc: String = "Fidelity reference points are shown: age 30 — 1x, 40 — 3x, 50 — 6x, 60 — 8x, and 67 — 10x. The app linearly interpolates between points and uses a 0.5x multiplier before age 25 (an app simplification). The comparison uses liquid and financial assets minus debts not covered by property; property itself is excluded.\n\nExample: at age 40 with annual income of 100,000, the target is 300,000.\n\nNote: This application is not affiliated with or endorsed by Fidelity Investments and solely uses publicly available research milestones and educational benchmarks."
    override val metricFidelitySubFormat: (age: Int, mult: String) -> String = { age, mult -> "Age: $age yrs | Multiplier: ${mult}x" }
    override val metricFidelityProgress: String = "Progress toward Fidelity goal:"
    override val metricFidelityCapitalFormat: (capital: String) -> String = { capital -> "Eligible capital: $capital" }
    override val fidelityProgressRatioFormat: (String, String) -> String = { capital, target -> "($capital of $target)" }

    override val metricCfsTitle: String = "Financial Freedom Ratio (CFS)"
    override val metricCfsFormula: String = "(Net capital, including property / Annual expenses)"
    override val metricCfsDesc: (String, String, String, String, String, String) -> String = { debt, buffer, neutral, positive, stability, independence -> "Net capital = all assets, including property, minus all debts. This metric does not mean you can live on income from your capital; the FIRE tab assesses that readiness and excludes property.\n\nMeasures how many years of baseline living expenses are covered by your net assets (net worth).\n\n• CFS < ${debt} — You are in net debt\n• CFS >= $debt and < $buffer — Minimal emergency cushion\n• CFS >= $buffer and < $neutral — Initial capital accumulation stage\n• CFS >= $neutral and < $positive — Long-term investing stage\n• CFS >= $positive and < $stability — Investment returns provide tangible income. Inflation impact grows\n• CFS >= ${stability} and < ${independence} — Solid financial stability. How do you value your irreplaceable time?\n• CFS >= ${independence} — Complete financial independence achieved" }

    override val metricRealReturnTitle: String = "Real Return on Capital, %"
    override val metricRealReturnFormula: String = "(1 + Nominal Return) / (1 + Inflation) - 1"
    override val metricRealReturnDesc: String = "The net real expansion of purchasing power after deducting inflation from nominal investment yields. Shows real wealth creation."
    override val metricRealReturnSubFormat: (nom: String, infl: String) -> String = { nom, infl -> "Nominal: $nom | Inflation: $infl" }
    override val metricUnavailableValue: String = "—"

    override val scoreUnavailable: String = "Score unavailable"
    override val scoresHeaderTitle: String = "Financial Assessment"
    override val scoresShareReportChooser: String = "Share Report"
    override val scoresGaugeOutOf: (max: Int) -> String = { max -> "of $max" }
    override val scoresTotalResult: (score: String) -> String = { score -> "Overall Score: $score of 10" }
    override val scoreOutOfTen: (score: Int) -> String = { score -> "$score of 10" }
    override val scoreSlashOutOfTen: (score: String) -> String = { score -> "$score / 10" }
    override val savingsRateScoreComment: (rate: Double, sr: String, positiveThreshold: String) -> String = { rate, sr, positiveThreshold ->
        when {
            rate > com.example.domain.FinancialMetricEvaluator.SAVINGS_RATE_POSITIVE_THRESHOLD -> "Recommended above ${positiveThreshold}%. You maintain an excellent rate ($sr)."
            rate > com.example.domain.FinancialMetricEvaluator.SAVINGS_RATE_NEUTRAL_THRESHOLD -> "Recommended above ${positiveThreshold}%. A rate up to and including ${positiveThreshold}% is neutral ($sr)."
            else -> "Recommended above ${positiveThreshold}%. A zero or negative rate ($sr) is negative: income equals or is lower than expenses."
        }
    }
    override val safetyMonthsScoreComment: (months: Double, monthsText: String, neutral: String, positive: String, excellent: String) -> String = { months, monthsText, neutral, positive, excellent ->
        when {
            months >= com.example.domain.FinancialMetricEvaluator.SAFETY_MONTHS_TIER_EXCELLENT -> "Minimum ${neutral}-${positive} months, ideal ${excellent}+ months. Excellent result: buffer exceeds ${excellent} months ($monthsText)."
            months >= com.example.domain.FinancialMetricEvaluator.SAFETY_MONTHS_POSITIVE_THRESHOLD -> "Minimum ${neutral}-${positive} months, ideal ${excellent}+ months. Good buffer ($monthsText), ${positive}-month benchmark achieved."
            months >= com.example.domain.FinancialMetricEvaluator.SAFETY_MONTHS_NEUTRAL_THRESHOLD -> "Minimum ${neutral}-${positive} months, ideal ${excellent}+ months. Basic buffer ($monthsText), expanding to ${positive}-${excellent} months recommended."
            else -> "Minimum ${neutral}-${positive} months, ideal ${excellent}+ months. You have an insufficient buffer ($monthsText), elevated financial risk."
        }
    }
    override val debtComment1: (String, String) -> String = { positive, neutral -> "$positive - $neutral: Balanced leverage, manageable borrowing level." }

    override val auditorOpinionTitle: String = "Auditor Opinion"
    override val auditorOpinionSubtitle: (count: Int) -> String = { count -> "Audit indicators: $count" }
    override val auditAssessmentCoverage: (coverage: Int) -> String = { coverage -> "Incomplete assessment · $coverage% of original weights covered. Unavailable indicators are listed below." }
    override val auditInsufficientAssessmentCoverage: (coverage: Int, minimum: Int) -> String = { coverage, minimum -> "Coverage: $coverage%. Minimum required: $minimum%." }
    override val assessmentMethodologyTitle: String = "Scoring methodology"
    override val assessmentMethodologyIndicatorLabel: String = "Indicator"
    override val assessmentMethodologyWeightLabel: String = "Weight"
    override val assessmentGroupBudget: String = "Budget"
    override val assessmentGroupReserve: String = "Reserve"
    override val assessmentGroupDebt: String = "Debt"
    override val assessmentGroupCapital: String = "Capital"
    override val metricUnavailableWithoutExpenses: String = "Unavailable with zero expenses"
    override val metricEmergencyFundNotAssessed: String = "Reserve adequacy is not assessed when expenses are zero."
    override val assessmentMethodologyBody: (cap: String, minimumCoverage: Int) -> String = { cap, minimumCoverage ->
        """
        Indicator scores are whole numbers from 0 to 10. The overall score is rounded to one decimal place. Some indicators are correlated, such as the reserve and months of expenses covered, or the debt and capital measures.

        Unavailable indicators are excluded from the group's weighted average. The group keeps its weight. If an entire group is unavailable, the score is recalculated using the remaining group weights. Coverage is the share of original weights for available indicators. The overall score requires at least $minimumCoverage% coverage. Full and partial scores are only loosely comparable.

        The overall score is capped at $cap for negative net worth or debt without assets.

        Fidelity is a general benchmark based on age and income. A budget deficit affects the score even when drawing down savings is planned.

        This is the author's scoring method. It offers no guarantee of financial well-being. The FIRE projection is calculated separately.
        """.trimIndent()
    }

    override val auditUnavailableSection: (count: Int) -> String = { count -> "Unscored indicators: $count" }
    override val auditNoScore: String = "No score"
    override val auditForecastOnly: String = "Forecast assumption · excluded from the total"
    override val auditUnavailableBudget: String = "Both income and expenses are zero."
    override val auditUnavailableExpenses: String = "Monthly expenses are zero."
    override val auditUnavailableAge: String = "A valid date of birth is needed for the age benchmark."
    override val auditUnavailableIncome: String = "The age benchmark is unavailable when income is zero."
    override val auditUnavailableData: String = "There is insufficient data to score this indicator."
    override val shareAuditorOpinionChooser: String = "Share Auditor Opinion"
    override val exportAuditorOpinionButtonText: String = "Export Opinion"
    override val positiveBadgeText: (count: Int) -> String = { count -> "🟢 $count positive" }
    override val neutralBadgeText: (count: Int) -> String = { count -> "🟡 $count neutral" }
    override val negativeBadgeText: (count: Int) -> String = { count -> "🔴 $count negative" }
    override val positiveSectionTitle: (count: Int) -> String = { count -> "Positive Indicators ($count)" }
    override val neutralSectionTitle: (count: Int) -> String = { count -> "Neutral Indicators ($count)" }
    override val negativeSectionTitle: (count: Int) -> String = { count -> "Negative Indicators ($count)" }
    override val positiveEmptyText: String = "No positive factors identified yet. Recommended to optimize income and expenses."
    override val neutralEmptyText: String = "No neutral indicators — all metrics fall into either positive or negative zones."
    override val negativeEmptyText: String = "🎉 No critical or negative risk factors found — all metrics are in safe territory!"

    override val fireHeroTitle: String = "Financial Independence, FIRE"
    override val fireHeroSubtitle: String = "Retirement timeline and wealth projection"
    override val fireSubtabBase: String = "FIRE"
    override val fireSubtabSimulation: String = "Simulation"
    override val fireTimeToRetire: String = "Time to retirement:"
    override val fireYearsSuffix: String = " years"
    override val fireHeroAssumption: String = "FIRE uses the available capital after deducting uncovered debts."
    override val fireRetirementAgeLabel: String = "Retirement age:"
    override val fireRetirementAgeValue: (age: String) -> String = { age -> "$age yrs" }
    override val fireTargetCapitalLabel: String = "Target required capital:"
    override val fireParamsTitle: String = "Age & Planning Horizon Parameters"
    override val fireBirthDateLabel: String = "Date of birth:"
    override val fireCurrentAgeLabel: String = "Current age:"
    override val fireCurrentAgeValue: (age: Int) -> String = { age -> "$age yrs" }
    override val fireLifeExpectancyLabel: String = "Life expectancy:"
    override val fireLifeExpectancyValue: (exp: Int) -> String = { exp -> "$exp yrs" }
    override val fireHorizonLabel: String = "(Life expectancy - Current age):"
    override val fireHorizonValue: (h: Int) -> String = { h -> "$h yrs" }
    override val fireRealReturnLabel: String = "Real return on capital:"
    override val fireTrajectoryTitle: String = "Capital Accumulation Trajectory"
    override val fireTrajectorySubtitle: String = "Values below zero show a funding deficit."
    override val fireChartBaseForecast: String = "Base capital forecast."
    override val fireChartAxes: (String, String, String, String) -> String = { minAge, maxAge, minCapital, maxCapital -> "Horizontal axis: age from $minAge to $maxAge years. Vertical axis: capital from $minCapital to $maxCapital." }
    override val fireChartDataPoint: (String, String, String) -> String = { age, accumulated, required -> "Age $age years: net available capital $accumulated; required capital $required." }
    override val fireSliderAccessibility: (String, String, String, String, String) -> String = { value, adjustment, min, max, step -> "Current value: $value. Adjustment: $adjustment. Adjustment range: $min to $max. Step: $step." }
    override val fireSliderReductionAccessibility: String = "A positive adjustment reduces monthly expenses; a negative adjustment increases them."
    override val firePercentagePoints: (String) -> String = { value -> "$value percentage points" }
    override val fireChartAccumulated: String = "Net available capital"
    override val fireChartRequired: String = "Required capital"
    override val fireChartYearsSuffix: String = " yrs"
    override val fireChartFirePoint: (age: String) -> String = { age -> "FIRE: $age yrs" }
    override val fireSimTimeLabel: String = "Time to FIRE"
    override val fireSimAgeLabel: String = "FIRE age"
    override val fireSimDeltaLabel: String = "Time change"
    override val fireSimNoChanges: String = "No changes"
    override val fireSimChangesCount: (count: Int) -> String = { count -> "Changes: $count" }
    override val fireSimSummaryTitle: String = "Simulation result"
    override val fireSimEarlier: (diff: String, target: String, age: String) -> String = { diff, target, age -> "⚡ Retirement achieved $diff yrs earlier (in $target yrs, at age $age)!" }
    override val fireSimLater: (diff: String, target: String, age: String) -> String = { diff, target, age -> "⏳ Time to retirement increased by $diff yrs (in $target yrs, at age $age)." }
    override val fireSimSame: (target: String) -> String = { target -> "Retirement timeline remains unchanged (in $target yrs)." }
    override val fireSimWithoutBase: (target: String, age: String) -> String = { target, age -> "Retirement reachable in $target yrs (at age $age yrs)." }
    override val fireUnreachableText: String = "Unachievable with current parameters"
    override val fireUnreachableShortText: String = "Unreachable"
    override val fireUnreachableSimulationText: String = "Unachievable with simulation parameters"
    override val fireReachedBaseText: String = "FIRE goal reached"
    override val fireReachedSimulationText: String = "FIRE goal reached in scenario"
    override val fireLessThanTenthYearText: String = "Less than 0.1 years"
    override val fireHorizonExhaustedText: String = "Planning horizon exhausted"
    override val fireSimCashFlowRow: String = "Cash flow (savings):"
    override val fireSimExpensesRow: String = "Monthly expenses:"
    override val fireSimNetWorthRow: String = "Net worth:"
    override val fireSimPropertyRow: String = "Property increase (at loan completion):"
    override val fireSimSliderTitle: String = "Simulator \"What If?\""
    override val fireSimReset: String = "Reset"
    override val fireSimFineTuning: String = "Fine-tune scales (sliders):"
    override val fireSliderSavings: String = "Monthly savings:"
    override val fireSliderExpenses: String = "Monthly expenses:"
    override val fireSliderReturn: String = "Real return on capital:"
    override val fireSliderBaseSuffix: String = " to base"
    override val fireSliderBaseReturnSuffix: String = "% to base"
    override val fireSliderFrom: (v: String) -> String = { v -> "from $v" }
    override val fireSliderStep: (v: String) -> String = { v -> "step $v" }
    override val fireSliderTo: (v: String) -> String = { v -> "up to +${v.trim().trimStart('+')}" }
    override val fireSliderInc: String = "growth"
    override val fireSliderDec: String = "red."

    override val scenarioHeaderTitle: String = "Scenario Panel (Stress Tests)"
    override val scenarioHeaderSubtitle: String = "The collective impact of sliders and checkboxes accumulates and is calculated together. The final result reflects in numbers and on the trajectory chart:"
    override val scenarioTotalBadge: (count: Int) -> String = { count -> "Total: $count" }
    override val scenarioPositiveTitle: String = "Positive Events"
    override val scenarioPositiveActive: (count: Int) -> String = { count -> "Active: $count" }
    override val scenarioPositiveSubtitle: String = "Events that accelerate capital accumulation and retirement:"
    override val scenarioNegativeTitle: String = "Negative Events"
    override val scenarioNegativeActive: (count: Int) -> String = { count -> "Active: $count" }
    override val scenarioNegativeSubtitle: String = "Stress tests, unforeseen expenses and crisis scenarios:"
    override val scenarioParamsPrefix: String = "Parameters: "

    override val scenarioSalaryIncreaseTitle: String = "Salary Increase"
    override val scenarioSalaryIncreaseParam: (String) -> String = { percent -> "income +${percent}% monthly, permanent" }
    override val scenarioSalaryIncreaseDesc: (amt: String) -> String = { amt -> "Income increase: +$amt/mo." }

    override val scenarioMarketGrowthTitle: (String) -> String = { percent -> "Market Growth +${percent}%" }
    override val scenarioMarketGrowthParam: (String) -> String = { percent -> "ETF +${percent}%" }
    override val scenarioMarketGrowthDesc: (amt: String) -> String = { amt -> "Financial portfolio gain: +$amt" }

    override val scenarioExpenseOptTitle: String = "Expense Optimization"
    override val scenarioExpenseOptParam: (String) -> String = { percent -> "−${percent}% to monthly expenses, permanent" }
    override val scenarioExpenseOptDesc: (amt: String) -> String = { amt -> "Ongoing savings: -$amt/mo." }

    override val scenarioRelocationTitle: String = "Relocation to Lower-Cost Region"
    override val scenarioRelocationParam: (String) -> String = { percent -> "−${percent}% to monthly expenses, permanent" }
    override val scenarioRelocationDesc: (amt: String) -> String = { amt -> "Living cost reduction: -$amt/mo." }

    override val scenarioInheritanceTitle: String = "Inheritance or Windfall Gift"
    override val scenarioInheritanceParam: (String) -> String = { percent -> "one-time windfall ${percent}% monthly income" }
    override val scenarioInheritanceDesc: (amt: String) -> String = { amt -> "Capital inflow: +$amt (into liquid assets)" }

    override val scenarioPropertySaleTitle: String = "Sale of Property (car, land, real estate)"
    override val scenarioPropertySaleParam: (String) -> String = { percent -> "one-time proceeds up to ${percent}% of monthly income" }
    override val scenarioPropertySaleDesc: (amt: String) -> String = { amt -> "Sale proceeds: +$amt (into liquid assets)" }

    override val scenarioChildrenSelfSufficientTitle: String = "Children Become Independent"
    override val scenarioChildrenSelfSufficientParam: (String, String) -> String = { percent, years -> "expenses −${percent}% in $years yrs (child costs already in your expenses)" }
    override val scenarioChildrenSelfSufficientDesc: (amt: String, years: String) -> String = { amt, years -> "Family expense reduction: -$amt/mo. (in $years yrs)" }

    override val scenarioJobLossTitle: String = "Job Loss"
    override val scenarioJobLossParam: (String) -> String = { months -> "Income stops for the first $months months before FIRE, then resumes" }
    override val scenarioJobLossDesc: (String) -> String = { amount -> "Income at risk over the full period: $amount" }

    override val scenarioMarketCrashTitle: (String) -> String = { percent -> "Market Crash −${percent}%" }
    override val scenarioMarketCrashParam: (String) -> String = { percent -> "ETF −${percent}%" }
    override val scenarioMarketCrashDesc: (percent: String, amt: String) -> String = { percent, amt -> "Portfolio drawdown of ${percent}% ($amt)" }

    override val scenarioMortgageTitle: String = "Home Mortgage"
    override val scenarioMortgageParam: (String, String) -> String = { percent, years -> "${percent}% income for $years yrs" }
    override val scenarioMortgageDesc: (pay: String, years: String) -> String = { pay, years -> "Payment: $pay/mo. ($years yrs)" }

    override val scenarioCarLoanTitle: String = "Car Loan"
    override val scenarioCarLoanParam: (String, String) -> String = { percent, years -> "${percent}% income for $years yrs" }
    override val scenarioCarLoanDesc: (pay: String, years: String) -> String = { pay, years -> "Payment: $pay/mo. ($years yrs)" }

    override val scenarioLargeExpenseTitle: String = "Major One-Off Expense"
    override val scenarioLargeExpenseParam: (String) -> String = { percent -> "one-off expense of ${percent}% of base monthly income" }
    override val scenarioLargeExpenseDesc: (amt: String) -> String = { amt -> "Immediate expense of $amt. Any shortfall becomes debt." }

    override val scenarioInflationTitle: String = "Expense Increase"
    override val scenarioInflationParam: (String) -> String = { percent -> "+${percent}% to monthly expenses" }
    override val scenarioInflationDesc: (amt: String) -> String = { amt -> "Expenses increase: +$amt/mo." }

    override val scenarioChildTitle: String = "Child Birth"
    override val scenarioChildParam: (String, String) -> String = { percent, years -> "+${percent}% to expenses for $years yrs" }
    override val scenarioChildDesc: (amt: String, years: String) -> String = { amt, years -> "Childcare costs: +$amt/mo. (for $years years)" }

    override val disclaimerTitle: String = "Disclaimer"
    override val disclaimerText: String = "Important: This project is a personal development and is provided solely for informational purposes \"as is\". The author is not responsible for any malfunctions, data loss, or other damages arising from the use of this software. All calculations, formulas, metrics, and simulations are for informational purposes only and do not constitute individual financial, investment, or tax advice. You use this tool at your own risk."
    override val assumptionsDisclaimerTitle: String = "Disclaimer"
    override val assumptionsDisclaimerBody: (returnRate: String, inflation: String) -> String = { returnRate, inflation -> fireAssumptionsBody(returnRate, inflation) }
    override val fireAssumptionsTitle: String = "Model assumptions"
    override val fireAssumptionsSummary: (returnRate: String, inflation: String) -> String = { returnRate, inflation ->
        "The model assumes a constant nominal return of $returnRate and inflation of $inflation. It excludes other taxes, the sequence of market returns and income inflation."
    }
    override val fireAssumptionsBody: (returnRate: String, inflation: String) -> String = { returnRate, inflation ->
        listOf(
            fireAssumptionsSummary(returnRate, inflation),
            "B0 = L + F − max(0, D0 − P) − U\n" +
                "L and F are the liquid and financial assets available after scenario adjustments, P is the remaining property value, D0 is the original debt and U is new uncovered scenario debt. Property itself earns no investment return. The model treats payments on original debt up to P as part of the stated expenses. A higher debt within that limit can leave FIRE unchanged if expenses stay the same. Original debt above P and all of U reduce the starting position.",
            "The starting position can be negative. On the chart, values below zero represent a deficit. The deficit earns no investment return and is modeled at 0% real interest. Future savings pay it off before any capital is invested. The model treats all positive available capital and subsequent savings as invested, even when current financial assets are zero. It does not model creditworthiness, actual interest or loan terms. Reaching FIRE gives no guarantee that actual loans will be paid off, especially the part treated as covered by P.",
            fireTaxExplanation.joinToString("\n") + "\n" + capitalGainsTaxFormula,
            "Job loss suspends the stated monthly income, including any simulated raise, from the start of the simulation until 12 months pass or FIRE is reached, whichever comes first. Expenses continue. If the 12 months end before FIRE, income resumes. The separate one-off expense equals five base monthly incomes and is paid immediately from liquid assets first, then financial assets. Any shortfall becomes U.",
            "The horizon is life expectancy minus current age. The model looks for the first point at which the position is nonnegative and covers the target, starting now in 0.01-year steps and excluding the end of the horizon. Time is displayed to 0.1 year. FIRE is shown as unreachable if no point qualifies. A crossing between grid points can be missed.",
            "This is a guideline, not a forecast or a guarantee."
        ).joinToString("\n\n")
    }


    // Pluralization
    override val moneyFormat: String = "%3${'$'}s%1${'$'}s%2${'$'}s"
    override val countFormat: String = "%1${'$'}s\u00A0%2${'$'}s"
    override val checkboxPluralForms = PluralForms(one = "checkbox", other = "checkboxes")
    override val yearPluralForms = PluralForms(one = "year", other = "years")
    override val monthPluralForms = PluralForms(one = "month", other = "months")
    override val pointPluralForms = PluralForms(one = "point", other = "points")
    override val simulationBadgeSlidersSuffix: String = "sliders"
    override val simulationBadgeOnlySliders: String = "Adjustment sliders"

    // Score & Safety Months formats
    override val safetyMonthsValueFormat: String = "%1${'$'}s mo."
    override val shareScoreReportTitle: String = "📊 Financial Report & Capital Audit:"

    // CFS Stage descriptions
    override val cfsStageDebt: (String) -> String = { debt -> "CFS < $debt — You are in debt" }
    override val cfsStageBuffer: (String, String) -> String = { debt, buffer -> "CFS >= $debt and < $buffer — You have a minimal emergency buffer" }
    override val cfsStageCapital: (String, String) -> String = { buffer, neutral -> "CFS >= $buffer and < $neutral — You have started building financial capital" }
    override val cfsStageInvesting: (String, String) -> String = { neutral, positive -> "CFS >= $neutral and < $positive — You can begin engaging in long-term investing" }
    override val cfsStageReturns: (String, String) -> String = { positive, stability -> "CFS >= $positive and < $stability — Investment returns provide significant income. Inflation affects capital more" }
    override val cfsStageStability: (String, String) -> String = { stability, independence -> "CFS >= $stability and < $independence — Solid financial stability. How do you spend your irreplaceable time?" }
    override val cfsStageIndependence: (String) -> String = { independence -> "CFS >= $independence — net capital, including property, exceeds $independence years of expenses" }

    // Auditor Opinion Share Text
    override val auditShareHeaderTitle: String = "📋 AUDITOR OPINION ACROSS ALL INDICATORS"
    override val auditShareTotalCountLine: String = "Total indicators analyzed: %1${'$'}d"
    override val auditSharePositiveHeader: String = "🟢 POSITIVE INDICATORS (%1${'$'}d):"
    override val auditSharePositiveEmpty: String = "• No positive indicators identified"
    override val auditShareNeutralHeader: String = "🟡 NEUTRAL INDICATORS (%1${'$'}d):"
    override val auditShareNeutralEmpty: String = "• No neutral indicators"
    override val auditShareNegativeHeader: String = "🔴 NEGATIVE INDICATORS (%1${'$'}d):"
    override val auditShareNegativeEmpty: String = "• No critical or negative factors detected 🎉"
    override val auditShareGeneratedBy: String = "💡 Generated in \"Finance & FIRE\" app"
    override val auditShareDisclaimer: String = "⚠️ Important: This project is a personal development and is provided solely for informational purposes \"as is\". The author is not responsible for any malfunctions, data loss, or other damages arising from the use of this software. All calculations, formulas, metrics, and simulations are for informational purposes only and do not constitute individual financial, investment, or tax advice. You use this tool at your own risk."

    // Auditor Indicators
    override val auditCashFlowTitle: String = "Cash Flow"
    override val auditCashFlowPositive: String = "✅ Cash Flow (+%1${'$'}s/mo.): Budget surplus. Your income exceeds expenses, generating a regular investment resource for wealth accumulation."
    override val auditCashFlowNeutral: String = "⚠️ Cash Flow (0 %1${'$'}s/mo.): Balanced budget (income equals expenses). There is no surplus available for savings, so this indicator is negative."
    override val auditCashFlowNegative: String = "🚨 Cash Flow (%1${'$'}s/mo.): Expenses exceed income. If this is a planned drawdown, savings cover the shortfall and the reserve decreases."

    override val auditSavingsRateTitle: String = "Savings Rate"
    override val auditSavingsRatePositive: (String, String) -> String = { value, threshold -> "✅ Savings Capacity (Savings Rate: $value): High savings rate (above ${threshold}%). Maintaining this savings rate can help build assets steadily." }
    override val auditSavingsRateNeutral: (String, String, String) -> String = { value, neutral, positive -> "ℹ️ Savings Capacity (Savings Rate: $value): Neutral range (above $neutral and up to ${positive}%). Capital accumulation proceeds steadily; expense optimization can help reach the >${positive}% target." }
    override val auditSavingsRateNegative: String = "🚨 Savings Capacity (Savings Rate: %1${'$'}s): Zero or negative cash flow: your current income does not add to your capital."

    override val auditEmergencyFundTitle: String = "Emergency Fund"
    override val auditEmergencyFundPositive: String = "✅ Emergency Fund (Reserve Volume: %1${'$'}s): The reserve meets the target for months of expenses and can help cover unexpected costs."
    override val auditEmergencyFundNeutral: (String, String) -> String = { value, months -> "ℹ️ Emergency Fund (Reserve Volume: $value): Baseline minimal reserve established. Recommended to gradually expand to $months months of living expenses." }
    override val auditEmergencyFundNegative: String = "⚠️ Emergency Fund (Reserve Volume: %1${'$'}s): Critically low reserve. High vulnerability to unforeseen costs and forced borrowing."

    override val auditSafetyMonthsTitle: String = "Emergency Buffer (Months)"
    override val auditSafetyMonthsHigh: (String, String) -> String = { value, months -> "✅ Financial Cushion (Emergency Buffer: $value mo.): Fully formed with ample margin. Income loss risks are mitigated. Excess liquidity above $months months should be deployed into productive investments." }
    override val auditSafetyMonthsTarget: (String, String) -> String = { value, months -> "✅ Financial Cushion (Emergency Buffer: $value mo.): The target of $months months of expenses has been reached. The reserve can help cover unexpected costs." }
    override val auditSafetyMonthsNeutral: (String, String) -> String = { value, months -> "ℹ️ Financial Cushion (Emergency Buffer: $value mo.): Minimal baseline reserve created; recommended to expand to $months months for better crisis resilience." }
    override val auditSafetyMonthsNegative: (String, String, String) -> String = { value, neutral, positive -> "⚠️ Financial Cushion (Emergency Buffer: $value mo.): Critically insufficient reserve (under $neutral months). Cash crunch risks creating debt traps. Priority: build a ${positive}-month reserve urgently." }

    override val auditDebtRatioTitle: String = "Debt Ratio"
    override val auditDebtRatioZero: String = "✅ Debt Load (Debt Ratio: 0.00): There are no debts or loans."
    override val auditDebtRatioConservative: String = "✅ Debt Load (Debt Ratio: %1${'$'}s, debt %2${'$'}s of assets): Liabilities are low relative to total assets."
    override val auditDebtRatioModerate: String = "ℹ️ Debt Load (Debt Ratio: %1${'$'}s, debt %2${'$'}s of assets): Moderate borrowing level. Debt is controlled but requires discipline during major purchases."
    override val auditDebtRatioHigh: String = "⚠️ Warning: High Debt Load (Debt Ratio: %1${'$'}s, debt %2${'$'}s of assets)! Heavy reliance on creditors. Refinancing and debt repayment advised."
    override val auditDebtRatioCritical: String = "🚨 CRITICAL RISK: Negative Equity Margin (Debt Ratio: %1${'$'}s, debts exceed assets by %2${'$'}s)! Obligations exceed total asset value. Emergency restructuring required."

    override val auditNetWorthTitle: String = "Net Worth"
    override val auditNetWorthStrong: String = "✅ Net Worth (Own Capital: %1${'$'}s): Strong positive balance. Aggregate assets comfortably exceed financial liabilities, providing a solid foundation."
    override val auditNetWorthBalanced: String = "ℹ️ Net Worth (Own Capital: %1${'$'}s): Net worth is not negative, but liabilities exceed %2${'$'}s%% of total assets."
    override val auditNetWorthNoAssets: String = "ℹ️ Net Worth (%1${'$'}s): No assets or liabilities are recorded."
    override val auditNetWorthNegative: String = "🚨 Net Worth (Negative Balance: %1${'$'}s): Negative net worth (technical insolvency). Total liabilities exceed all possessed assets."

    override val auditFidelityTitle: String = "Fidelity Benchmark"
    override val auditFidelityPositive: String = "✅ Age Capital Milestone (Fidelity Benchmark: %1${'$'}s of goal): Capital meets the benchmark for your age %2${'$'}s. Excellent long-term trajectory."
    override val auditFidelityNeutral: String = "ℹ️ Age Capital Milestone (Fidelity Benchmark: %1${'$'}s of goal): Capital matches recommended age savings guidelines %2${'$'}s."
    override val auditFidelityNegativeInsolvent: String = "🚨 Age Capital Milestone (Fidelity Benchmark): Liquid and financial capital after debts is negative (%1${'$'}s). Outstanding liabilities prevent reaching recommended retirement milestone %2${'$'}s."
    override val auditFidelityNegativeLagging: String = "⚠️ Age Capital Milestone (Fidelity Benchmark: %1${'$'}s of goal): Lagging behind recommended age benchmark %2${'$'}s. Accelerating savings pace advised."

    override val auditCfsTitle: String = "Financial Freedom Ratio"
    override val auditCfsIndependence: (String, String) -> String = { cfs, independence -> "🎉 Financial Freedom (CFS: $cfs): Net capital, including property, exceeds $independence years of expenses." }
    override val auditCfsStability: (String, String, String) -> String = { cfs, stability, independence -> "✅ Financial Freedom (CFS: $cfs): Net capital, including property, exceeds $stability years of expenses; the next stage leads to the $independence-year threshold." }
    override val auditCfsGrowth: (String, String) -> String = { cfs, stability -> "✅ Financial Freedom (CFS: $cfs): Net capital, including property, covers several years of expenses. Next target: CFS > $stability." }
    override val auditCfsInitial: String = "ℹ️ Financial Freedom (CFS: %1${'$'}s): Initial stage of investment capital (%2${'$'}s). Primary focus on disciplined regular savings."
    override val auditCfsNegative: String = "🚨 Financial Freedom (CFS: %1${'$'}s): Negative ratio (%2${'$'}s). Debts exceed all assets, including property, leaving negative net capital."
    override val auditCfsBuffer: (String, String) -> String = { cfs, buffer -> "📈 Financial Freedom (CFS: $cfs): Net capital, including property, covers no more than $buffer years of expenses." }
    override val auditCfsPathToIndependence: String = "You are on the path to independence, but still far from the goal."
    override val auditCfsCloseToIndependence: (percent: Int) -> String = { percent -> "Net worth is about $percent% of the CFS target. Net worth includes property; the FIRE tab assesses readiness to live on capital income." }
    override val auditCfsFinanciallyIndependent: (threshold: String) -> String = { threshold -> "The CFS threshold of $threshold has been reached. Net worth includes property. The FIRE tab assesses readiness to live on capital income." }

    override val auditRealReturnTitle: String = "Real Return on Capital"
    override val auditRealReturnPositive: String = "✅ Real Return on Capital (+%1${'$'}s): Under the assumptions entered, returns exceed inflation (%2${'$'}s vs %3${'$'}s). The forecast shows a gain in purchasing power."
    override val auditRealReturnNeutral: String = "ℹ️ Real Return on Capital (%1${'$'}s): Under the assumptions entered, returns match inflation. The forecast shows unchanged purchasing power."
    override val auditRealReturnNegative: String = "⚠️ Real Return on Capital (%1${'$'}s): Under the assumptions entered, inflation (%2${'$'}s) exceeds returns (%3${'$'}s). The forecast shows a loss of purchasing power."

    // Export Summary
    override val exportHeaderTitle: String = "📊 FINANCIAL REPORT — FINANCE & FIRE"
    override val exportSection1Title: String = "1. Input Data:"
    override val exportIncomeLine: String = "• Income: %1${'$'}s/mo."
    override val exportExpensesLine: String = "• Expenses: %1${'$'}s/mo."
    override val exportLiquidAssetsLine: String = "• Liquid assets: %1${'$'}s"
    override val exportFinancialAssetsLine: String = "• Financial assets: %1${'$'}s"
    override val exportPropertyAssetsLine: String = "• Real estate / property: %1${'$'}s"
    override val exportLiabilitiesLine: String = "• Liabilities (debts): %1${'$'}s"
    override val exportAgeHorizonLine: (age: Int, lifeExpectancy: Int, horizon: Int) -> String = { age, lifeExpectancy, horizon -> "• Age: $age yrs (life expectancy: $lifeExpectancy yrs, horizon: $horizon yrs)" }
    override val exportAgeHorizonUnavailableLine: (Int) -> String = { lifeExpectancy ->
        "• Age: $metricUnavailableValue (life expectancy: $lifeExpectancy years, horizon: $metricUnavailableValue)"
    }
    override val exportReturnsInflationLine: String = "• Nominal return: %1${'$'}s | Inflation: %2${'$'}s"
    override val exportTaxLine: String = "• Entered capital gains tax rate: %1${'$'}s"

    override val exportSection2Title: String = "2. Calculated Metrics:"
    override val exportCashFlowLine: String = "• Cash flow: %1${'$'}s/mo."
    override val exportSavingsRateLine: String = "• Savings rate: %1${'$'}s"
    override val exportEmergencyFundLine: String = "• Emergency fund: %1${'$'}s (%2${'$'}s)"
    override val exportDebtRatioLine: String = "• Debt ratio: %1${'$'}s"
    override val exportDebtWithoutAssets: String = "Debt without assets"
    override val exportNetWorthLine: String = "• Net worth: %1${'$'}s"
    override val exportRealReturnLine: String = "• Real return: %1${'$'}s"
    override val exportEffectiveTaxLine: String = "• Estimated effective FIRE withdrawal tax rate: %1${'$'}s"

    override val exportSection3Title: String = "3. Score Summary:"
    override val exportScoreTotalLine: String = "• Overall score: %1${'$'}s"

    override val exportSection4Title: String = "4. Financial Independence, FIRE:"
    override val exportCfsLine: String = "• CFS: %1${'$'}s (%2${'$'}s)"
    override val exportFireTargetCapitalLine: String = "• Target FIRE capital: %1${'$'}s"
    override val exportFireTimeToRetirementLine: String = "• Time to retirement: %1${'$'}s"
    override val exportFidelityLine: String = "• Fidelity benchmark: %1${'$'}s (%2${'$'}sx annual income) — %3${'$'}s of goal"

    // Financial Assessment Summary (FA-05)
    override val assessmentSummaryStatusAttention: String = "Your financial situation requires attention."
    override val assessmentSummaryStatusModerate: String = "Moderate financial stability."
    override val assessmentSummaryStatusGood: String = "Good financial standing."
    override val assessmentSummaryStatusExcellent: String = "Excellent financial stability across the assessed indicators."
    override val assessmentSummaryStatusUnavailable: String = "Not enough data for a comprehensive assessment."
    override val assessmentSummaryStrengthsOne: (String) -> String = { first -> "Strength: $first." }
    override val assessmentSummaryStrengthsTwo: (String, String) -> String = { first, second -> "Strengths: $first; $second." }
    override val assessmentSummaryRisksOne: (String) -> String = { first -> "Risk: $first." }
    override val assessmentSummaryRisksTwo: (String, String) -> String = { first, second -> "Risks: $first; $second." }
    override val assessmentSummaryNoCriticalDeviations: String = "No critical deviations were found among the assessed indicators."
    override val assessmentSummaryNoteIncomplete: String = "The assessment is incomplete: some indicators are unavailable."
    override val assessmentSummaryNotePlannedDrawdown: String = "If savings are being spent according to plan, a deficit is not necessarily a problem."

    override val assessmentSummaryStrengthCashFlow: String = "the current budget generates a positive cash flow"
    override val assessmentSummaryStrengthSavingsRate: String = "the savings rate is at a high level"
    override val assessmentSummaryStrengthEmergencyFund: String = "the emergency fund is sufficient to cover unexpected expenses"
    override val assessmentSummaryStrengthSafetyMonths: String = "the reserve covers expenses adequately"
    override val assessmentSummaryStrengthDebtRatioNoDebt: String = "there is no debt"
    override val assessmentSummaryStrengthDebtRatioLow: String = "debt load is low relative to assets"
    override val assessmentSummaryStrengthNetWorth: (String) -> String = { share -> "net worth is at least ${share}% of total assets" }
    override val assessmentSummaryStrengthFidelity: String = "liquid and financial capital meets the age benchmark"
    override val assessmentSummaryStrengthCfs: String = "net capital, including property, covers several years of expenses"

    override val assessmentSummaryRiskNegativeNetWorth: String = "liabilities exceed assets and net worth is negative"
    override val assessmentSummaryRiskBudgetDeficit: String = "expenses exceed the stated income"
    override val assessmentSummaryRiskBudgetNoSurplus: String = "the current budget generates no surplus"
    override val assessmentSummaryRiskEmergencyFund: String = "the emergency fund is insufficient to cover expenses"
    override val assessmentSummaryRiskSafetyMonths: String = "the expense buffer is insufficient"
    override val assessmentSummaryRiskDebtRatio: String = "debt load is high relative to assets"
    override val assessmentSummaryRiskFidelity: String = "liquid and financial capital is below the age benchmark"
    override val assessmentSummaryRiskCfs: String = "accumulated capital is insufficient relative to expenses"
}
