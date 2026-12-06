package com.example.domain

import com.example.data.model.CalculatedMetrics
import com.example.data.model.FinancialInputData
import com.example.data.model.FireStatus
import com.example.domain.model.FinancialAssessmentComponent
import com.example.domain.model.FinancialAssessmentId
import com.example.domain.model.FinancialAssessmentId.*
import com.example.domain.model.FinancialAssessmentUnavailableReason
import com.example.util.Formatters
import com.example.util.localization.AppLanguage
import com.example.util.localization.AppStrings
import com.example.util.localization.assessmentCoverageExplanation
import com.example.util.localization.getAppStrings
import java.util.Locale
import kotlin.math.roundToInt

typealias AuditIndicatorStatus = com.example.domain.model.AuditIndicatorStatus

data class AuditIndicatorAnalysis(
    val component: FinancialAssessmentComponent,
    val title: String,
    val status: AuditIndicatorStatus?,
    val text: String,
    val displayValue: String? = null
) {
    val id: String get() = component.id.stableId
}

data class GroupedAuditOpinion(
    val positive: List<AuditIndicatorAnalysis>,
    val neutral: List<AuditIndicatorAnalysis>,
    val negative: List<AuditIndicatorAnalysis>,
    val unavailable: List<AuditIndicatorAnalysis>
) {
    private val assessedCount: Int get() = positive.size + neutral.size + negative.size
    val totalCount: Int get() = assessedCount + unavailable.size

    fun toFormattedShareText(
        inputData: FinancialInputData,
        metrics: CalculatedMetrics,
        lang: AppLanguage = AppLanguage.RU
    ): String {
        val strings = getAppStrings(lang)
        return buildString {
            appendLine(strings.auditShareHeaderTitle)
            appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
            val summary = FinancialAssessmentSummaryGenerator.generate(metrics.scores, inputData, metrics, lang)
            appendLine(summary.text)
            if (summary.isIncomplete && !summary.isAvailable &&
                metrics.scores.unavailableReason != FinancialAssessmentUnavailableReason.INSUFFICIENT_COVERAGE
            ) {
                appendLine(strings.assessmentSummaryNoteIncomplete)
            }
            appendLine(String.format(Locale.ROOT, strings.auditShareTotalCountLine, assessedCount))
            appendLine()

            appendLine(String.format(Locale.ROOT, strings.auditSharePositiveHeader, positive.size))
            if (positive.isEmpty()) {
                appendLine(strings.auditSharePositiveEmpty)
            } else {
                positive.forEach { appendAuditIndicator(it, strings) }
            }
            appendLine()

            appendLine(String.format(Locale.ROOT, strings.auditShareNeutralHeader, neutral.size))
            if (neutral.isEmpty()) {
                appendLine(strings.auditShareNeutralEmpty)
            } else {
                neutral.forEach { appendAuditIndicator(it, strings) }
            }
            appendLine()

            appendLine(String.format(Locale.ROOT, strings.auditShareNegativeHeader, negative.size))
            if (negative.isEmpty()) {
                appendLine(strings.auditShareNegativeEmpty)
            } else {
                negative.forEach { appendAuditIndicator(it, strings) }
            }
            appendLine()
            if (unavailable.isNotEmpty()) {
                appendLine(strings.auditUnavailableSection(unavailable.size))
                unavailable.forEach {
                    appendLine(it.title)
                    appendAuditIndicator(it, strings)
                }
                appendLine()
            }
            appendExportFooter(inputData, lang, strings)
        }
    }
}

private fun StringBuilder.appendAuditIndicator(item: AuditIndicatorAnalysis, strings: AppStrings) {
    appendLine(item.displayValue?.let { "$it · ${item.text}" } ?: item.text)
    if (item.component.isForecastOnly) appendLine(strings.auditForecastOnly)
}

private fun StringBuilder.appendExportFooter(
    inputData: FinancialInputData,
    lang: AppLanguage,
    strings: AppStrings
) {
    appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
    appendLine(strings.auditShareGeneratedBy)
    appendLine()
    appendLine("📐 ${strings.fireAssumptionsTitle}")
    appendLine(strings.fireAssumptionsSummary(
        Formatters.formatPercent(inputData.nominalReturnPercent, lang),
        Formatters.formatPercent(inputData.inflationPercent, lang)
    ))
    appendLine()
    appendLine(strings.auditShareDisclaimer)
}

object AuditorAnalysisGenerator {

    fun generate(
        inputData: FinancialInputData,
        metrics: CalculatedMetrics,
        lang: AppLanguage = AppLanguage.RU
    ): GroupedAuditOpinion {
        val currency = inputData.currencySymbol
        val strings = getAppStrings(lang)
        val amounts = FinancialAssessmentAggregationInput.from(inputData, metrics)
        val noIncome = amounts.isZeroAmount(inputData.monthlyIncome)
        val noExpenses = amounts.isZeroAmount(inputData.monthlyExpenses)

        fun indicator(
            id: FinancialAssessmentId,
            title: String,
            status: AuditIndicatorStatus?,
            text: String,
            displayValue: String? = null
        ): AuditIndicatorAnalysis {
            val component = metrics.scores.components[id]
            if (component.isAvailable) return AuditIndicatorAnalysis(component, title, status, text, displayValue)

            val reason = when (id) {
                CASH_FLOW, SAVINGS_RATE ->
                    if (noIncome && noExpenses) {
                        strings.auditUnavailableBudget
                    } else {
                        strings.auditUnavailableData
                    }
                SAFETY_MONTHS, EMERGENCY_FUND, CFS ->
                    if (noExpenses) strings.auditUnavailableExpenses else strings.auditUnavailableData
                FIDELITY -> when {
                    !metrics.isAgeValid -> strings.auditUnavailableAge
                    noIncome -> strings.auditUnavailableIncome
                    else -> strings.auditUnavailableData
                }
                else -> strings.auditUnavailableData
            }
            val value = when (id) {
                EMERGENCY_FUND -> metrics.emergencyFund
                FIDELITY -> metrics.fidelityCapital
                else -> null
            }
            val unavailableText = if (value != null && value.isFinite()) {
                "${Formatters.formatMoney(value, currency, lang)}. $reason"
            } else {
                reason
            }
            return AuditIndicatorAnalysis(component, title, null, unavailableText)
        }

        // 1. Денежный поток (Cash Flow)
        val cashFlowStatus = FinancialMetricEvaluator.getCashFlowStatus(metrics.cashFlow, metrics.savingsRate)
        val cashFlowAnalysis = when {
            metrics.cashFlow > 0.0 -> indicator(
                id = CASH_FLOW,
                title = strings.auditCashFlowTitle,
                status = cashFlowStatus,
                text = String.format(Locale.ROOT, strings.auditCashFlowPositive, Formatters.formatMoney(metrics.cashFlow, currency, lang))
            )
            metrics.cashFlow == 0.0 -> indicator(
                id = CASH_FLOW,
                title = strings.auditCashFlowTitle,
                status = cashFlowStatus,
                text = String.format(Locale.ROOT, strings.auditCashFlowNeutral, currency)
            )
            else -> indicator(
                id = CASH_FLOW,
                title = strings.auditCashFlowTitle,
                status = cashFlowStatus,
                text = String.format(Locale.ROOT, strings.auditCashFlowNegative, Formatters.formatMoney(metrics.cashFlow, currency, lang))
            )
        }

        // 2. Норма сбережений
        val savingsRateStatus = FinancialMetricEvaluator.getSavingsRateStatus(metrics.savingsRate)
        val savingsRateAnalysis = when (savingsRateStatus) {
            AuditIndicatorStatus.POSITIVE -> indicator(
                id = SAVINGS_RATE,
                title = strings.auditSavingsRateTitle,
                status = savingsRateStatus,
                text = strings.auditSavingsRatePositive(
                    Formatters.formatPercent(metrics.savingsRate, lang),
                    strings.formatThreshold(FinancialMetricEvaluator.SAVINGS_RATE_POSITIVE_THRESHOLD)
                )
            )
            AuditIndicatorStatus.NEUTRAL -> indicator(
                id = SAVINGS_RATE,
                title = strings.auditSavingsRateTitle,
                status = savingsRateStatus,
                text = strings.auditSavingsRateNeutral(
                    Formatters.formatPercent(metrics.savingsRate, lang),
                    strings.formatThreshold(FinancialMetricEvaluator.SAVINGS_RATE_NEUTRAL_THRESHOLD),
                    strings.formatThreshold(FinancialMetricEvaluator.SAVINGS_RATE_POSITIVE_THRESHOLD)
                )
            )
            AuditIndicatorStatus.NEGATIVE -> indicator(
                id = SAVINGS_RATE,
                title = strings.auditSavingsRateTitle,
                status = savingsRateStatus,
                text = String.format(Locale.ROOT, strings.auditSavingsRateNegative, Formatters.formatPercent(metrics.savingsRate, lang))
            )
        }

        // 3. Подушка безопасности (сумма)
        val safetyMonthsStatus = FinancialMetricEvaluator.getSafetyMonthsStatus(metrics.safetyMonths)
        val emergencyFundAnalysis = when (safetyMonthsStatus) {
            AuditIndicatorStatus.POSITIVE -> indicator(
                id = EMERGENCY_FUND,
                title = strings.auditEmergencyFundTitle,
                status = safetyMonthsStatus,
                text = String.format(Locale.ROOT, strings.auditEmergencyFundPositive, Formatters.formatMoney(metrics.emergencyFund, currency, lang))
            )
            AuditIndicatorStatus.NEUTRAL -> indicator(
                id = EMERGENCY_FUND,
                title = strings.auditEmergencyFundTitle,
                status = safetyMonthsStatus,
                text = strings.auditEmergencyFundNeutral(
                    Formatters.formatMoney(metrics.emergencyFund, currency, lang),
                    strings.formatThreshold(FinancialMetricEvaluator.SAFETY_MONTHS_POSITIVE_THRESHOLD)
                )
            )
            AuditIndicatorStatus.NEGATIVE -> indicator(
                id = EMERGENCY_FUND,
                title = strings.auditEmergencyFundTitle,
                status = safetyMonthsStatus,
                text = String.format(Locale.ROOT, strings.auditEmergencyFundNegative, Formatters.formatMoney(metrics.emergencyFund, currency, lang))
            )
        }

        // 4. Запас месячных расходов
        val safetyMonthsAnalysis = when {
            safetyMonthsStatus == AuditIndicatorStatus.POSITIVE &&
                metrics.safetyMonths >= FinancialMetricEvaluator.SAFETY_MONTHS_TIER_EXCELLENT -> indicator(
                id = SAFETY_MONTHS,
                title = strings.auditSafetyMonthsTitle,
                status = safetyMonthsStatus,
                text = strings.auditSafetyMonthsHigh(
                    Formatters.formatRatio(metrics.safetyMonths, lang),
                    strings.formatThreshold(FinancialMetricEvaluator.SAFETY_MONTHS_TIER_EXCELLENT)
                )
            )
            safetyMonthsStatus == AuditIndicatorStatus.POSITIVE -> indicator(
                id = SAFETY_MONTHS,
                title = strings.auditSafetyMonthsTitle,
                status = safetyMonthsStatus,
                text = strings.auditSafetyMonthsTarget(
                    Formatters.formatRatio(metrics.safetyMonths, lang),
                    strings.formatThreshold(FinancialMetricEvaluator.SAFETY_MONTHS_POSITIVE_THRESHOLD)
                )
            )
            safetyMonthsStatus == AuditIndicatorStatus.NEUTRAL -> indicator(
                id = SAFETY_MONTHS,
                title = strings.auditSafetyMonthsTitle,
                status = safetyMonthsStatus,
                text = strings.auditSafetyMonthsNeutral(
                    Formatters.formatRatio(metrics.safetyMonths, lang),
                    strings.formatThreshold(FinancialMetricEvaluator.SAFETY_MONTHS_POSITIVE_THRESHOLD)
                )
            )
            else -> indicator(
                id = SAFETY_MONTHS,
                title = strings.auditSafetyMonthsTitle,
                status = safetyMonthsStatus,
                text = strings.auditSafetyMonthsNegative(
                    Formatters.formatRatio(metrics.safetyMonths, lang),
                    strings.formatThreshold(FinancialMetricEvaluator.SAFETY_MONTHS_NEUTRAL_THRESHOLD),
                    strings.formatThreshold(FinancialMetricEvaluator.SAFETY_MONTHS_POSITIVE_THRESHOLD)
                )
            )
        }

        // 5. Коэффициент задолженности
        val debtRatio = amounts.debtRatioAtCurrencyPrecision(metrics.debtRatio)
        val debtPct = debtRatio * 100.0
        val debtRatioStatus = FinancialMetricEvaluator.getDebtRatioStatus(debtRatio, amounts.totalAssets, amounts.liabilities)
        val debtRatioAnalysis = when {
            debtRatio == 0.0 -> indicator(
                id = DEBT_RATIO,
                title = strings.auditDebtRatioTitle,
                status = debtRatioStatus,
                text = strings.auditDebtRatioZero
            )
            debtRatioStatus == AuditIndicatorStatus.POSITIVE -> indicator(
                id = DEBT_RATIO,
                title = strings.auditDebtRatioTitle,
                status = debtRatioStatus,
                text = String.format(Locale.ROOT,
                    strings.auditDebtRatioConservative,
                    Formatters.formatRatio(debtRatio, lang),
                    Formatters.formatPercent(debtPct, lang)
                )
            )
            debtRatioStatus == AuditIndicatorStatus.NEUTRAL -> indicator(
                id = DEBT_RATIO,
                title = strings.auditDebtRatioTitle,
                status = debtRatioStatus,
                text = String.format(Locale.ROOT,
                    strings.auditDebtRatioModerate,
                    Formatters.formatRatio(debtRatio, lang),
                    Formatters.formatPercent(debtPct, lang)
                )
            )
            debtRatio <= FinancialMetricEvaluator.DEBT_RATIO_TIER_CRITICAL -> indicator(
                id = DEBT_RATIO,
                title = strings.auditDebtRatioTitle,
                status = debtRatioStatus,
                text = String.format(Locale.ROOT,
                    strings.auditDebtRatioHigh,
                    Formatters.formatRatio(debtRatio, lang),
                    Formatters.formatPercent(debtPct, lang)
                )
            )
            else -> indicator(
                id = DEBT_RATIO,
                title = strings.auditDebtRatioTitle,
                status = debtRatioStatus,
                text = String.format(Locale.ROOT,
                    strings.auditDebtRatioCritical,
                    Formatters.formatRatio(debtRatio, lang),
                    if (debtPct.isFinite()) Formatters.formatPercent(debtPct - 100.0, lang) else strings.metricUnavailableValue
                )
            )
        }

        // 6. Чистый капитал
        val netWorthAnalysis = when (FinancialMetricEvaluator.getNetWorthStatus(metrics.netWorth, metrics.totalAssets)) {
            AuditIndicatorStatus.POSITIVE -> indicator(
                id = NET_WORTH,
                title = strings.auditNetWorthTitle,
                status = AuditIndicatorStatus.POSITIVE,
                text = String.format(Locale.ROOT, strings.auditNetWorthStrong, Formatters.formatMoney(metrics.netWorth, currency, lang))
            )
            AuditIndicatorStatus.NEUTRAL -> indicator(
                id = NET_WORTH,
                title = strings.auditNetWorthTitle,
                status = AuditIndicatorStatus.NEUTRAL,
                text = String.format(
                    Locale.ROOT,
                    if (metrics.totalAssets == 0.0 && metrics.netWorth == 0.0) strings.auditNetWorthNoAssets
                    else strings.auditNetWorthBalanced,
                    Formatters.formatMoney(metrics.netWorth, currency, lang),
                    strings.formatThreshold(FinancialMetricEvaluator.DEBT_RATIO_POSITIVE_THRESHOLD * 100)
                )
            )
            AuditIndicatorStatus.NEGATIVE -> indicator(
                id = NET_WORTH,
                title = strings.auditNetWorthTitle,
                status = AuditIndicatorStatus.NEGATIVE,
                text = String.format(Locale.ROOT, strings.auditNetWorthNegative, Formatters.formatMoney(metrics.netWorth, currency, lang))
            )
        }

        // 7. Бенчмарк Fidelity
        val fidelityAnalysis = if (metrics.scores.components[FIDELITY].isAvailable) {
            val fidelityPercent = FinancialMetricEvaluator.calculateFidelityPercent(metrics.fidelityCapital, metrics.fidelityTarget)
            val fidelityStatus = FinancialMetricEvaluator.getFidelityStatus(metrics.fidelityCapital, metrics.fidelityTarget)
            val formattedPercent = Formatters.formatPercent(fidelityPercent, lang)
            val formattedTarget = Formatters.formatMoney(metrics.fidelityTarget, currency, lang)
            val formattedFidelityCapital = Formatters.formatMoney(metrics.fidelityCapital, currency, lang)
            val formattedCapitalOfTarget = strings.fidelityProgressRatioFormat(formattedFidelityCapital, formattedTarget)
            when (fidelityStatus) {
                AuditIndicatorStatus.POSITIVE -> indicator(
                    id = FIDELITY,
                    title = strings.auditFidelityTitle,
                    status = AuditIndicatorStatus.POSITIVE,
                    text = String.format(Locale.ROOT, strings.auditFidelityPositive, formattedPercent, formattedCapitalOfTarget)
                )
                AuditIndicatorStatus.NEUTRAL -> indicator(
                    id = FIDELITY,
                    title = strings.auditFidelityTitle,
                    status = AuditIndicatorStatus.NEUTRAL,
                    text = String.format(Locale.ROOT, strings.auditFidelityNeutral, formattedPercent, formattedCapitalOfTarget)
                )
                AuditIndicatorStatus.NEGATIVE -> {
                    if (metrics.fidelityCapital < 0.0) {
                        indicator(
                            id = FIDELITY,
                            title = strings.auditFidelityTitle,
                            status = AuditIndicatorStatus.NEGATIVE,
                            text = String.format(Locale.ROOT, strings.auditFidelityNegativeInsolvent, formattedFidelityCapital, formattedCapitalOfTarget)
                        )
                    } else {
                        indicator(
                            id = FIDELITY,
                            title = strings.auditFidelityTitle,
                            status = AuditIndicatorStatus.NEGATIVE,
                            text = String.format(Locale.ROOT, strings.auditFidelityNegativeLagging, formattedPercent, formattedCapitalOfTarget)
                        )
                    }
                }
            }
        } else indicator(FIDELITY, strings.auditFidelityTitle, null, "")

        // 8. Коэффициент финансовой свободы (КФС)
        val cfs = metrics.financialFreedomRatio
        val cfsStatus = FinancialMetricEvaluator.getCfsStatus(cfs)
        val rawCfsText = when {
            cfs >= FinancialMetricEvaluator.CFS_THRESHOLD_INDEPENDENCE ->
                strings.auditCfsFinanciallyIndependent(strings.formatThreshold(FinancialMetricEvaluator.CFS_THRESHOLD_INDEPENDENCE))
            cfs >= FinancialMetricEvaluator.CFS_THRESHOLD_STABILITY &&
                    cfs < FinancialMetricEvaluator.CFS_THRESHOLD_INDEPENDENCE ->
                strings.auditCfsCloseToIndependence(
                    (cfs / FinancialMetricEvaluator.CFS_THRESHOLD_INDEPENDENCE * 100.0).roundToInt()
                )
            else ->
                FinancialMetricEvaluator.getCfsStageDescription(cfs, lang)
        }
        val cfsIcon = when (cfsStatus) {
            AuditIndicatorStatus.POSITIVE -> if (cfs >= FinancialMetricEvaluator.CFS_THRESHOLD_INDEPENDENCE) "🎉" else "✅"
            AuditIndicatorStatus.NEUTRAL -> "ℹ️"
            AuditIndicatorStatus.NEGATIVE -> if (cfs < 0.0) "🚨" else "⚠️"
        }
        val cfsAnalysis = indicator(
            id = CFS,
            title = strings.auditCfsTitle,
            status = cfsStatus,
            text = "$cfsIcon $rawCfsText",
            displayValue = Formatters.formatRatio(cfs, lang)
        )

        // 9. Реальная доходность капитала
        val realReturnAnalysis = when (FinancialMetricEvaluator.getRealReturnStatus(metrics.realReturnPercent)) {
            AuditIndicatorStatus.POSITIVE -> indicator(
                id = REAL_RETURN,
                title = strings.auditRealReturnTitle,
                status = AuditIndicatorStatus.POSITIVE,
                text = String.format(Locale.ROOT,
                    strings.auditRealReturnPositive,
                    Formatters.formatPercent(metrics.realReturnPercent, lang),
                    Formatters.formatPercent(inputData.nominalReturnPercent, lang),
                    Formatters.formatPercent(inputData.inflationPercent, lang)
                )
            )
            AuditIndicatorStatus.NEUTRAL -> indicator(
                id = REAL_RETURN,
                title = strings.auditRealReturnTitle,
                status = AuditIndicatorStatus.NEUTRAL,
                text = String.format(Locale.ROOT, strings.auditRealReturnNeutral, Formatters.formatPercent(metrics.realReturnPercent, lang))
            )
            AuditIndicatorStatus.NEGATIVE -> indicator(
                id = REAL_RETURN,
                title = strings.auditRealReturnTitle,
                status = AuditIndicatorStatus.NEGATIVE,
                text = String.format(Locale.ROOT,
                    strings.auditRealReturnNegative,
                    Formatters.formatPercent(metrics.realReturnPercent, lang),
                    Formatters.formatPercent(inputData.inflationPercent, lang),
                    Formatters.formatPercent(inputData.nominalReturnPercent, lang)
                )
            )
        }

        val allIndicators = listOf(
            cashFlowAnalysis,
            savingsRateAnalysis,
            emergencyFundAnalysis,
            safetyMonthsAnalysis,
            debtRatioAnalysis,
            netWorthAnalysis,
            fidelityAnalysis,
            cfsAnalysis,
            realReturnAnalysis
        )

        return GroupedAuditOpinion(
            positive = allIndicators.filter { it.status == AuditIndicatorStatus.POSITIVE },
            neutral = allIndicators.filter { it.status == AuditIndicatorStatus.NEUTRAL },
            negative = allIndicators.filter { it.status == AuditIndicatorStatus.NEGATIVE },
            unavailable = allIndicators.filter { !it.component.isAvailable }
        )
    }

    fun generateScoreReport(
        inputData: FinancialInputData,
        metrics: CalculatedMetrics,
        lang: AppLanguage
    ): String {
        val strings = getAppStrings(lang)
        return buildString {
            appendLine(strings.shareScoreReportTitle)
            appendAssessment(inputData, metrics, lang, strings, includeValues = true)
            appendLine()
            appendLine(formatFireTimeLine(metrics, lang, strings))
            appendLine()
            appendExportFooter(inputData, lang, strings)
        }
    }

    private fun StringBuilder.appendAssessment(
        inputData: FinancialInputData,
        metrics: CalculatedMetrics,
        lang: AppLanguage,
        strings: AppStrings,
        includeValues: Boolean
    ) {
        val scores = metrics.scores
        val total = scores.totalScore?.let { strings.scoreSlashOutOfTen(Formatters.formatScore(it, lang)) }
            ?: strings.scoreUnavailable
        appendLine(String.format(Locale.ROOT, strings.exportScoreTotalLine, total))
        val summary = FinancialAssessmentSummaryGenerator.generate(scores, inputData, metrics, lang)
        appendLine(summary.copy(notes = summary.notes - strings.assessmentSummaryNoteIncomplete).text)
        strings.assessmentCoverageExplanation(scores)?.let { appendLine(it) }
        for (component in scores.components.components) {
            val title = strings.assessmentIndicatorTitle(component.id)
            val score = component.score?.let { strings.scoreSlashOutOfTen(it.toString()) }
                ?: strings.scoreUnavailable
            append("• $title — $score")
            if (includeValues) {
                append(" · ")
                append(formatAssessmentValue(component, inputData, metrics, lang, strings))
            }
            if (component.isForecastOnly) {
                append(" · ")
                append(strings.auditForecastOnly)
            }
            appendLine()
        }
    }

    private fun formatAssessmentValue(
        component: FinancialAssessmentComponent,
        inputData: FinancialInputData,
        metrics: CalculatedMetrics,
        lang: AppLanguage,
        strings: AppStrings
    ): String {
        if (!component.isAvailable && component.id != EMERGENCY_FUND) return strings.metricUnavailableValue
        val currency = inputData.currencySymbol
        return when (component.id) {
            CASH_FLOW -> Formatters.formatMoney(metrics.cashFlow, currency, lang)
            SAVINGS_RATE -> Formatters.formatPercent(metrics.savingsRate, lang)
            EMERGENCY_FUND -> Formatters.formatMoney(metrics.emergencyFund, currency, lang)
            SAFETY_MONTHS -> formatSafetyMonths(metrics, lang, strings)
            DEBT_RATIO -> formatDebtRatio(
                FinancialAssessmentAggregationInput.from(inputData, metrics).debtRatioAtCurrencyPrecision(metrics.debtRatio),
                lang,
                strings
            )
            NET_WORTH -> Formatters.formatMoney(metrics.netWorth, currency, lang)
            FIDELITY -> Formatters.formatPercent(metrics.fidelityPercent, lang)
            CFS -> Formatters.formatRatio(metrics.financialFreedomRatio, lang)
            REAL_RETURN -> Formatters.formatPercent(metrics.realReturnPercent, lang)
        }
    }

    private fun formatSafetyMonths(
        metrics: CalculatedMetrics,
        lang: AppLanguage,
        strings: AppStrings,
        noExpenses: Boolean = false
    ): String =
        when {
            noExpenses -> strings.metricUnavailableWithoutExpenses
            metrics.scores.components[SAFETY_MONTHS].isAvailable ->
                String.format(Locale.ROOT, strings.safetyMonthsValueFormat, Formatters.formatRatio(metrics.safetyMonths, lang))
            else -> strings.metricUnavailableValue
        }

    private fun formatDebtRatio(debtRatio: Double, lang: AppLanguage, strings: AppStrings): String {
        val ratio = Formatters.formatRatio(debtRatio, lang)
        return if (debtRatio == Double.POSITIVE_INFINITY) "$ratio (${strings.exportDebtWithoutAssets})" else ratio
    }

    private fun formatFireTimeLine(metrics: CalculatedMetrics, lang: AppLanguage, strings: AppStrings): String {
        val status = metrics.fireStatus
        val years = Formatters.formatFireYearsToRetirement(metrics.yearsToRetirement, status, lang)
        val duration = if (status == FireStatus.REACHABLE && !Formatters.isSubTenthPositiveYears(metrics.yearsToRetirement)) {
            "$years ${strings.fireYearsSuffix(metrics.yearsToRetirement)}"
        } else years
        val time = if (status == FireStatus.REACHABLE || status == FireStatus.REACHED_NOW) {
            "$duration · ${strings.fireRetirementAgeLabel} ${Formatters.formatFireRetirementAge(metrics.retirementAge, status, lang)}"
        } else duration
        return String.format(Locale.ROOT, strings.exportFireTimeToRetirementLine, time)
    }

    /**
     * Экспорт в кратком текстовом виде 4 ключевых блоков:
     * 1. Исходные данные
     * 2. Рассчитанные показатели
     * 3. Набранные баллы
     * 4. Финансовая свобода, FIRE
     */
    fun generateExportSummary(
        inputData: FinancialInputData,
        metrics: CalculatedMetrics,
        lang: AppLanguage = AppLanguage.RU
    ): String {
        val currency = inputData.currencySymbol
        val strings = getAppStrings(lang)
        val amounts = FinancialAssessmentAggregationInput.from(inputData, metrics)
        val noExpenses = amounts.isZeroAmount(inputData.monthlyExpenses)
        return buildString {
            appendLine(strings.exportHeaderTitle)
            appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
            appendLine(strings.exportSection1Title)
            appendLine(String.format(Locale.ROOT, strings.exportIncomeLine, Formatters.formatMoney(inputData.monthlyIncome, currency, lang)))
            appendLine(String.format(Locale.ROOT, strings.exportExpensesLine, Formatters.formatMoney(inputData.monthlyExpenses, currency, lang)))
            appendLine(String.format(Locale.ROOT, strings.exportLiquidAssetsLine, Formatters.formatMoney(inputData.liquidAssets, currency, lang)))
            appendLine(String.format(Locale.ROOT, strings.exportFinancialAssetsLine, Formatters.formatMoney(inputData.financialAssets, currency, lang)))
            appendLine(String.format(Locale.ROOT, strings.exportPropertyAssetsLine, Formatters.formatMoney(inputData.propertyAssets, currency, lang)))
            appendLine(String.format(Locale.ROOT, strings.exportLiabilitiesLine, Formatters.formatMoney(inputData.liabilities, currency, lang)))
            appendLine(if (metrics.isAgeValid) {
                strings.exportAgeHorizonLine(metrics.currentAge, metrics.lifeExpectancy, metrics.remainingYearsHorizon)
            } else {
                strings.exportAgeHorizonUnavailableLine(metrics.lifeExpectancy)
            })
            appendLine(String.format(Locale.ROOT, strings.exportReturnsInflationLine, Formatters.formatPercent(inputData.nominalReturnPercent, lang), Formatters.formatPercent(inputData.inflationPercent, lang)))
            appendLine(String.format(Locale.ROOT, strings.exportTaxLine, Formatters.formatPercent(inputData.capitalGainsTaxPercent, lang)))
            appendLine()
            appendLine(strings.exportSection2Title)
            appendLine(String.format(Locale.ROOT, strings.exportCashFlowLine, Formatters.formatMoney(metrics.cashFlow, currency, lang)))
            appendLine(String.format(Locale.ROOT, strings.exportSavingsRateLine, Formatters.formatPercent(metrics.savingsRate, lang)))
            appendLine(String.format(Locale.ROOT, strings.exportEmergencyFundLine, Formatters.formatMoney(metrics.emergencyFund, currency, lang), formatSafetyMonths(metrics, lang, strings, noExpenses)))
            appendLine(String.format(Locale.ROOT, strings.exportDebtRatioLine, formatDebtRatio(amounts.debtRatioAtCurrencyPrecision(metrics.debtRatio), lang, strings)))
            appendLine(String.format(Locale.ROOT, strings.exportNetWorthLine, Formatters.formatMoney(metrics.netWorth, currency, lang)))
            appendLine(String.format(Locale.ROOT, strings.exportRealReturnLine, Formatters.formatPercent(metrics.realReturnPercent, lang)))
            appendLine(String.format(Locale.ROOT, strings.exportEffectiveTaxLine, Formatters.formatPercent(metrics.effectiveCapitalGainsTaxRate, lang)))
            appendLine()
            appendLine(strings.exportSection3Title)
            appendAssessment(inputData, metrics, lang, strings, includeValues = false)
            appendLine()
            appendLine(strings.exportSection4Title)
            val cfsAvailable = metrics.scores.components[CFS].isAvailable
            val cfs = if (cfsAvailable) Formatters.formatRatio(metrics.financialFreedomRatio, lang) else strings.metricUnavailableValue
            val cfsDesc = if (cfsAvailable) {
                FinancialMetricEvaluator.getCfsStageDescription(metrics.financialFreedomRatio, lang)
            } else if (noExpenses) strings.auditUnavailableExpenses else strings.auditUnavailableData
            appendLine(String.format(Locale.ROOT, strings.exportCfsLine, cfs, cfsDesc))
            appendLine(String.format(Locale.ROOT, strings.exportFireTargetCapitalLine, Formatters.formatFireTargetCapital(metrics.retirementTargetCapital, currency, metrics.fireStatus, lang)))
            appendLine(formatFireTimeLine(metrics, lang, strings))
            if (metrics.scores.components[FIDELITY].isAvailable) {
                val capital = Formatters.formatMoney(metrics.fidelityCapital, currency, lang)
                val target = Formatters.formatMoney(metrics.fidelityTarget, currency, lang)
                appendLine(String.format(
                    Locale.ROOT,
                    strings.exportFidelityLine,
                    strings.fidelityProgressRatioFormat(capital, target),
                    Formatters.formatRatio(metrics.fidelityMultiplier, lang),
                    Formatters.formatPercent(metrics.fidelityPercent, lang)
                ))
            } else {
                appendLine("• ${strings.auditFidelityTitle} — ${strings.metricUnavailableValue}")
            }
            appendExportFooter(inputData, lang, strings)
        }
    }
}
