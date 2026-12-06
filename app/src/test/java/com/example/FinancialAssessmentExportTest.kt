package com.example

import com.example.data.model.CalculatedMetrics
import com.example.data.model.FinancialInputData
import com.example.data.model.FireStatus
import com.example.domain.AuditorAnalysisGenerator
import com.example.domain.FinanceCalculator
import com.example.domain.FinancialAssessmentSummaryGenerator
import com.example.domain.model.FinancialAssessmentId.*
import com.example.domain.model.FinancialAssessmentUnavailableReason
import com.example.util.Formatters
import com.example.util.localization.AppLanguage
import com.example.util.localization.AppStrings
import com.example.util.localization.getAppStrings
import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FinancialAssessmentExportTest {
    private val today = LocalDate.of(2026, 11, 30)
    private val base = FinancialInputData(currencySymbol = "€")
    private val ids = listOf(CASH_FLOW, SAVINGS_RATE, EMERGENCY_FUND, SAFETY_MONTHS, DEBT_RATIO, NET_WORTH, FIDELITY, CFS, REAL_RETURN)

    @Test
    fun `all exports preserve the assessment and financial facts in every language`() {
        val profiles = listOf(
            base,
            base.copy(currencySymbol = "¥", liquidAssets = 15_000.5),
            base.copy(birthDate = "invalid"),
            base.copy(monthlyIncome = 0.0),
            base.copy(monthlyExpenses = 0.0),
            base.copy(liabilities = 400_000.0),
            base.copy(liquidAssets = 0.0, financialAssets = 0.0, propertyAssets = 0.0, liabilities = 1000.0),
            base.copy(nominalReturnPercent = 100.0, inflationPercent = -50.0),
            base.copy(monthlyIncome = 0.0, monthlyExpenses = 0.0, liquidAssets = 0.0,
                financialAssets = 0.0, propertyAssets = 0.0, liabilities = 0.0)
        )
        for (input in profiles) {
            val metrics = FinanceCalculator.calculate(input, today = today)
            assertEquals(ids, metrics.scores.components.components.map { it.id })
            for (lang in AppLanguage.entries) {
                assertExports(input, metrics, lang)
            }
        }
    }

    @Test
    fun `all exports omit the detailed FIRE assumptions in every language`() {
        val metrics = FinanceCalculator.calculate(base, today = today)
        for (lang in AppLanguage.entries) {
            val strings = getAppStrings(lang)
            val assumptions = strings.fireAssumptionsBody(
                Formatters.formatPercent(base.nominalReturnPercent, lang),
                Formatters.formatPercent(base.inflationPercent, lang)
            ).split("\n\n")
            val exports = listOf(
                AuditorAnalysisGenerator.generateScoreReport(base, metrics, lang),
                AuditorAnalysisGenerator.generate(base, metrics, lang).toFormattedShareText(base, metrics, lang),
                AuditorAnalysisGenerator.generateExportSummary(base, metrics, lang)
            )
            for (text in exports) {
                for (line in assumptions.drop(1).flatMap { it.lines() }) {
                    assertFalse("$lang: $line", text.contains(line))
                }
            }
        }
    }

    private fun assertExports(input: FinancialInputData, metrics: CalculatedMetrics, lang: AppLanguage) {
        val strings = getAppStrings(lang)
        val scores = metrics.scores
        val score = scores.totalScore?.let { strings.scoreSlashOutOfTen(Formatters.formatScore(it, lang)) }
            ?: strings.scoreUnavailable
        val total = format(strings.exportScoreTotalLine, score)
        val summary = FinancialAssessmentSummaryGenerator.generate(scores, input, metrics, lang)
        val numericSummary = summary.copy(notes = summary.notes - strings.assessmentSummaryNoteIncomplete).text
        val insufficientCoverage = scores.unavailableReason == FinancialAssessmentUnavailableReason.INSUFFICIENT_COVERAGE
        val coverage = when {
            insufficientCoverage -> strings.auditInsufficientAssessmentCoverage(scores.coveragePercent, 75)
            scores.isIncomplete && scores.isAvailable -> strings.auditAssessmentCoverage(scores.coveragePercent)
            else -> null
        }
        val preamble = buildList {
            add(total)
            add(numericSummary)
            coverage?.let { add(it) }
        }
        val unavailable = strings.metricUnavailableValue
        val titles = titles(strings)
        val values = listOf(
            if (scores.components[CASH_FLOW].isAvailable) Formatters.formatMoney(metrics.cashFlow, input.currencySymbol, lang) else unavailable,
            if (scores.components[SAVINGS_RATE].isAvailable) Formatters.formatPercent(metrics.savingsRate, lang) else unavailable,
            Formatters.formatMoney(metrics.emergencyFund, input.currencySymbol, lang),
            if (input.monthlyExpenses > 0) format(strings.safetyMonthsValueFormat, Formatters.formatRatio(metrics.safetyMonths, lang)) else unavailable,
            if (metrics.debtRatio.isInfinite()) "— (${strings.exportDebtWithoutAssets})" else Formatters.formatRatio(metrics.debtRatio, lang),
            Formatters.formatMoney(metrics.netWorth, input.currencySymbol, lang),
            if (metrics.isFidelityAvailable) Formatters.formatPercent(metrics.fidelityPercent, lang) else unavailable,
            if (input.monthlyExpenses > 0) Formatters.formatRatio(metrics.financialFreedomRatio, lang) else unavailable,
            Formatters.formatPercent(metrics.realReturnPercent, lang)
        )
        val report = AuditorAnalysisGenerator.generateScoreReport(input, metrics, lang)
        val results = AuditorAnalysisGenerator.generateExportSummary(input, metrics, lang)
        assertExactlyOnce(format(strings.exportTaxLine, Formatters.formatPercent(input.capitalGainsTaxPercent, lang)), results)
        assertExactlyOnce(
            format(strings.exportEffectiveTaxLine, Formatters.formatPercent(metrics.effectiveCapitalGainsTaxRate, lang)),
            results
        )
        assertEquals(strings.shareScoreReportTitle, report.lineSequence().first())
        val resultAssessment = results.lineSequence().dropWhile { it != strings.exportSection3Title }.drop(1)
        for ((assessment, includeValues) in listOf(report.lineSequence().drop(1) to true, resultAssessment to false)) {
            val expected = ids.mapIndexed { index, id ->
                val componentScore = scores.components.scoreOf(id)?.let { strings.scoreSlashOutOfTen(it.toString()) }
                    ?: strings.scoreUnavailable
                val value = if (includeValues) " · ${values[index]}" else ""
                val forecast = if (id == REAL_RETURN) " · ${strings.auditForecastOnly}" else ""
                "• ${titles[index]} — $componentScore$value$forecast"
            }
            assertEquals("$lang assessment", preamble + expected, assessment.takeWhile(String::isNotBlank).toList())
        }
        for (text in listOf(report, results)) {
            assertExactlyOnce(total, text)
            assertExactlyOnce(numericSummary, text)
            coverage?.let { assertExactlyOnce(it, text) }
            assertFalse(text.contains(strings.assessmentSummaryNoteIncomplete))
            assertExactlyOnce(strings.auditForecastOnly, text)
        }
        if (input.monthlyExpenses == 0.0) {
            assertTrue(format(strings.exportEmergencyFundLine, values[2], strings.metricUnavailableWithoutExpenses) in results.lineSequence())
            assertTrue(format(strings.exportCfsLine, unavailable, strings.auditUnavailableExpenses) in results.lineSequence())
        }

        val opinion = AuditorAnalysisGenerator.generate(input, metrics, lang)
        val audit = opinion.toFormattedShareText(input, metrics, lang)
        assertExactlyOnce(summary.text, audit)
        assertExactlyOnce(strings.auditForecastOnly, audit)
        coverage?.let { assertFalse(audit.contains(it)) }
        assertFalse(audit.contains(strings.auditAssessmentCoverage(scores.coveragePercent)))
        assertFalse(audit.contains(strings.auditInsufficientAssessmentCoverage(scores.coveragePercent, 75)))
        assertFalse(audit.lineSequence().any { it.startsWith(strings.exportScoreTotalLine.substringBefore("%")) })
        assertFalse(audit.contains(strings.scoresTotalResult("7.0")))
        assertFalse(audit.contains(Regex("""\d+(?:[.,]\d+)?\s*/\s*10\b""")))
        for (componentScore in 0..10) {
            assertFalse(audit.contains(strings.scoreOutOfTen(componentScore)))
        }
        val items = opinion.positive + opinion.neutral + opinion.negative + opinion.unavailable
        assertEquals(ids.toSet(), items.map { it.component.id }.toSet())
        assertEquals(9, items.size)
        for (item in items) {
            val text = item.displayValue?.let { "$it · ${item.text}" } ?: item.text
            assertTrue("$lang ${item.id}", text in audit.lineSequence())
        }

        if (opinion.unavailable.isNotEmpty()) {
            val heading = strings.auditUnavailableSection(opinion.unavailable.size)
            val expected = opinion.unavailable.flatMap { item ->
                listOf(item.title, item.text) + if (item.component.isForecastOnly) listOf(strings.auditForecastOnly) else emptyList()
            }
            val section = audit.lineSequence().dropWhile { it != heading }.drop(1).takeWhile(String::isNotBlank)
            assertEquals(expected, section.toList())
            if (scores.isIncomplete && !insufficientCoverage) assertExactlyOnce(strings.assessmentSummaryNoteIncomplete, audit)
        } else {
            assertFalse(audit.contains(strings.auditUnavailableSection(0)))
        }

        for (text in listOf(report, audit, results)) {
            assertExactlyOnce("📐 ${strings.fireAssumptionsTitle}", text)
            assertExactlyOnce(strings.fireAssumptionsSummary(
                Formatters.formatPercent(input.nominalReturnPercent, lang),
                Formatters.formatPercent(input.inflationPercent, lang)
            ), text)
            assertExactlyOnce(strings.auditShareDisclaimer, text)
            assertTrue(text.indexOf(strings.fireAssumptionsTitle) < text.indexOf(strings.auditShareDisclaimer))
            val placeholder = Regex("""(?:NaN|Infinity|N/A)|(?:^|[·:—=(])\s*null|%\d+\$[sd]|: *:""").find(text)
            assertEquals("$lang unexpected placeholder", null, placeholder?.value)
        }
        if (insufficientCoverage) {
            assertEquals(strings.assessmentSummaryStatusUnavailable, summary.text)
            assertTrue(summary.strengths.isEmpty())
            assertTrue(summary.risks.isEmpty())
            assertFalse(audit.contains(strings.assessmentSummaryNoteIncomplete))
        }
    }

    @Test
    fun `FIRE statements use localized statuses and show age only when known`() {
        val cases = listOf(
            base to FireStatus.REACHABLE,
            base.copy(monthlyExpenses = 0.0) to FireStatus.REACHED_NOW,
            base.copy(monthlyIncome = 100.0, nominalReturnPercent = 0.0, inflationPercent = 0.0) to FireStatus.UNREACHABLE,
            base.copy(lifeExpectancy = 38) to FireStatus.HORIZON_EXHAUSTED,
            base.copy(birthDate = "invalid") to FireStatus.INVALID_AGE
        )
        for ((input, status) in cases) {
            val metrics = FinanceCalculator.calculate(input, today = today)
            assertEquals(status, metrics.fireStatus)
            for (lang in AppLanguage.entries) {
                val strings = getAppStrings(lang)
                val age = "${strings.fireRetirementAgeLabel} ${Formatters.formatFireRetirementAge(metrics.retirementAge, status, lang)}"
                val message = when (status) {
                    FireStatus.REACHED_NOW -> "${strings.fireReachedBaseText} · $age"
                    FireStatus.REACHABLE -> "${Formatters.formatYears(metrics.yearsToRetirement, lang)} ${strings.fireYearsSuffix(metrics.yearsToRetirement)} · $age"
                    FireStatus.UNREACHABLE -> strings.fireUnreachableText
                    FireStatus.HORIZON_EXHAUSTED -> strings.fireHorizonExhaustedText
                    FireStatus.INVALID_AGE -> strings.invalidBirthDateError
                }
                val line = format(strings.exportFireTimeToRetirementLine, message)
                assertExactlyOnce(line, AuditorAnalysisGenerator.generateScoreReport(input, metrics, lang))
                assertExactlyOnce(line, AuditorAnalysisGenerator.generateExportSummary(input, metrics, lang))
            }
        }
    }

    @Test
    fun `exports retain cents in euros and display yen as whole units`() {
        for ((currency, money) in listOf("€" to "1 200,50 €", "¥" to "1 201 ¥")) {
            val input = base.copy(currencySymbol = currency, monthlyIncome = 6000.5)
            val metrics = FinanceCalculator.calculate(input, today = today)
            val lang = AppLanguage.RU
            assertTrue(AuditorAnalysisGenerator.generateScoreReport(input, metrics, lang).contains(money))
            assertTrue(AuditorAnalysisGenerator.generateExportSummary(input, metrics, lang).contains("• Денежный поток: $money/мес."))
            assertTrue(AuditorAnalysisGenerator.generate(input, metrics, lang).toFormattedShareText(input, metrics, lang).contains(money))
        }
    }

    @Test
    fun `exports retain the reserve and disclose unavailable scores for expenses below half a yen`() {
        val input = base.copy(currencySymbol = "¥", monthlyExpenses = 0.4, includeFinancialInEmergencyFund = true)
        val metrics = FinanceCalculator.calculate(input, today = today)
        for (lang in AppLanguage.entries) {
            val strings = getAppStrings(lang)
            val fund = Formatters.formatMoney(55_000.0, "¥", lang)
            val report = AuditorAnalysisGenerator.generateScoreReport(input, metrics, lang)
            val results = AuditorAnalysisGenerator.generateExportSummary(input, metrics, lang)
            val audit = AuditorAnalysisGenerator.generate(input, metrics, lang).toFormattedShareText(input, metrics, lang)

            assertTrue("• ${strings.auditEmergencyFundTitle} — ${strings.scoreUnavailable} · $fund" in report.lineSequence())
            assertTrue("• ${strings.auditSafetyMonthsTitle} — ${strings.scoreUnavailable} · —" in report.lineSequence())
            assertTrue("• ${strings.auditCfsTitle} — ${strings.scoreUnavailable}" in results.lineSequence())
            assertTrue(format(strings.exportEmergencyFundLine, fund, strings.metricUnavailableWithoutExpenses) in results.lineSequence())
            assertTrue(format(strings.exportCfsLine, "—", strings.auditUnavailableExpenses) in results.lineSequence())
            assertTrue("$fund. ${strings.auditUnavailableExpenses}" in audit.lineSequence())
            val coverage = strings.auditInsufficientAssessmentCoverage(50, 75)
            val unavailableTotal = format(strings.exportScoreTotalLine, strings.scoreUnavailable)
            for (text in listOf(report, results)) {
                assertExactlyOnce(unavailableTotal, text)
                assertExactlyOnce(coverage, text)
                assertFalse(text.contains(strings.auditAssessmentCoverage(50)))
            }
            assertFalse(audit.contains(coverage))
        }
    }

    @Test
    fun `results export preserves life expectancy when age and horizon are unavailable`() {
        val input = base.copy(birthDate = "invalid", lifeExpectancy = 82)
        val metrics = FinanceCalculator.calculate(input, today = today)
        val expected = mapOf(
            AppLanguage.EN to "• Age: — (life expectancy: 82 years, horizon: —)",
            AppLanguage.RU to "• Возраст: — (дожитие: 82 года, горизонт: —)",
            AppLanguage.DE to "• Alter: — (Lebenserwartung: 82 Jahre, Horizont: —)",
            AppLanguage.FR to "• Âge : — (espérance : 82 ans, horizon : —)",
            AppLanguage.IT to "• Età: — (aspettativa: 82 anni, orizzonte: —)",
            AppLanguage.ES to "• Edad: — (esperanza: 82 años, horizonte: —)"
        )
        for (lang in AppLanguage.entries) {
            val results = AuditorAnalysisGenerator.generateExportSummary(input, metrics, lang)
            assertTrue("$lang: age and horizon must be unavailable", expected.getValue(lang) in results.lineSequence())
        }
    }

    @Test
    fun `a liability below half a yen without assets is exported as zero debt`() {
        val input = base.copy(currencySymbol = "¥", liquidAssets = 0.0,
            financialAssets = 0.0, propertyAssets = 0.0, liabilities = 0.4)
        val metrics = FinanceCalculator.calculate(input, today = today)
        val lang = AppLanguage.RU
        val strings = getAppStrings(lang)
        val report = AuditorAnalysisGenerator.generateScoreReport(input, metrics, lang)
        val results = AuditorAnalysisGenerator.generateExportSummary(input, metrics, lang)
        val audit = AuditorAnalysisGenerator.generate(input, metrics, lang).toFormattedShareText(input, metrics, lang)

        assertTrue("• ${strings.auditDebtRatioTitle} — ${strings.scoreSlashOutOfTen("10")} · 0,00" in report.lineSequence())
        assertTrue(format(strings.exportLiabilitiesLine, "0 ¥") in results.lineSequence())
        assertTrue(format(strings.exportDebtRatioLine, "0,00") in results.lineSequence())
        assertTrue(strings.auditDebtRatioZero in audit.lineSequence())
    }

    private fun titles(strings: AppStrings) = listOf(
        strings.auditCashFlowTitle,
        strings.auditSavingsRateTitle,
        strings.auditEmergencyFundTitle,
        strings.auditSafetyMonthsTitle,
        strings.auditDebtRatioTitle,
        strings.auditNetWorthTitle,
        strings.auditFidelityTitle,
        strings.auditCfsTitle,
        strings.auditRealReturnTitle
    )

    private fun format(template: String, vararg args: String): String = String.format(Locale.ROOT, template, *args)

    private fun assertExactlyOnce(expected: String, text: String) {
        assertEquals(expected, 1, text.windowed(expected.length).count { it == expected })
    }
}
