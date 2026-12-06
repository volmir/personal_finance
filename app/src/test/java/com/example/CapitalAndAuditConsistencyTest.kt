package com.example

import com.example.data.model.FinancialInputData
import com.example.domain.AuditorAnalysisGenerator
import com.example.domain.FinanceCalculator
import com.example.domain.FinancialMetricEvaluator
import com.example.domain.ProjectionParams
import com.example.domain.coverOneOffExpense
import com.example.domain.model.AuditIndicatorStatus
import com.example.domain.model.FinancialAssessmentId
import com.example.ui.theme.ScoreColorEvaluator
import com.example.ui.theme.SuccessGreen
import com.example.util.localization.AppLanguage
import java.time.LocalDate
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CapitalAndAuditConsistencyTest {
    private val today = LocalDate.of(2026, 11, 6)

    @Test
    fun `debt and net worth agree on the green boundary at currency precision`() {
        val positive = AuditIndicatorStatus.POSITIVE
        val neutral = AuditIndicatorStatus.NEUTRAL
        val negative = AuditIndicatorStatus.NEGATIVE
        data class Case(val assets: Double, val debt: Double, val debtStatus: AuditIndicatorStatus, val netWorthScore: Int)

        for ((currency, unit) in listOf("€" to 0.01, "¥" to 1.0)) {
            val cases = listOf(
                Case(100.0, 30.0 - unit, positive, 8),
                Case(100.0, 30.0, positive, 8),
                Case(100.0, 30.0 + unit, neutral, 7),
                Case(100.0, 40.0, neutral, 7),
                Case(100.0, 50.0, neutral, 6),
                Case(100.0, 70.0, negative, 6),
                Case(100.0, 100.0, negative, 5),
                Case(100.0, 101.0, negative, 0),
                Case(0.0, 0.0, positive, 5),
                Case(0.0, 1.0, negative, 0),
                Case(1e12, 3e11 - unit, positive, 8),
                Case(1e12, 3e11, positive, 8),
                Case(1e12, 3e11 + unit, neutral, 7)
            ) + if (currency == "€") listOf(
                Case(4.10, 1.23, positive, 8),  // Double: 1.23 / 4.10 > 0.30
                Case(8.30, 2.49, positive, 8)   // Double: 5.81 / 8.30 < 0.70
            ) else emptyList()

            for (case in cases) {
                val input = FinancialInputData.usAverageData().copy(
                    currencySymbol = currency, liquidAssets = case.assets, financialAssets = 0.0,
                    propertyAssets = 0.0, liabilities = case.debt
                )
                val metrics = FinanceCalculator.calculate(input, today = today)
                val debtStatus = FinancialMetricEvaluator.getDebtRatioStatus(metrics.debtRatio, metrics.totalAssets, input.liabilities)
                val capitalStatus = FinancialMetricEvaluator.getNetWorthStatus(metrics.netWorth, metrics.totalAssets)
                val expectedCapitalStatus = when (case.netWorthScore) {
                    0 -> negative
                    in 5..7 -> neutral
                    else -> positive
                }
                val label = "$currency $case"
                assertEquals(label, case.debtStatus, debtStatus)
                assertEquals(label, expectedCapitalStatus, capitalStatus)
                assertEquals(label, case.netWorthScore, metrics.scores.components.scoreOf(FinancialAssessmentId.NET_WORTH))
                if (metrics.netWorth > 0.0) {
                    assertEquals(label, debtStatus == positive, capitalStatus == positive)
                }
                if (case.debtStatus == positive) {
                    val expectedDebtScore = if (case.assets == 0.0) 10 else 8
                    assertEquals(label, expectedDebtScore, metrics.scores.components.scoreOf(FinancialAssessmentId.DEBT_RATIO))
                }
                val audit = AuditorAnalysisGenerator.generate(input, metrics, AppLanguage.RU)
                val items = audit.positive + audit.neutral + audit.negative
                assertEquals(label, debtStatus, items.single { it.id == "debt_ratio" }.status)
                assertEquals(label, capitalStatus, items.single { it.id == "net_worth" }.status)
            }
        }
    }

    @Test
    fun `debt below currency precision keeps the raw ratio and rounded net worth`() {
        val input = FinancialInputData.usAverageData().copy(
            currencySymbol = "€", liquidAssets = 100.0, financialAssets = 0.0,
            propertyAssets = 0.0, liabilities = 30.004
        )
        val metrics = FinanceCalculator.calculate(input, today = today)
        assertEquals(30.004 / 100.0, metrics.debtRatio, 0.0)
        assertEquals(70.0, metrics.netWorth, 0.0)
        assertEquals(AuditIndicatorStatus.NEUTRAL,
            FinancialMetricEvaluator.getDebtRatioStatus(metrics.debtRatio, metrics.totalAssets, input.liabilities))
        assertEquals(AuditIndicatorStatus.POSITIVE,
            FinancialMetricEvaluator.getNetWorthStatus(metrics.netWorth, metrics.totalAssets))
    }

    @Test
    fun `FIRE deducts scenario debt separately from the Fidelity benchmark for 1000 seeded inputs`() {
        val random = Random(20261106)
        val scenarioRandom = Random(20261108)
        repeat(1_000) { index ->
            val liquid = random.nextDouble(0.0, 1e12)
            val financial = random.nextDouble(0.0, 1e12)
            val property = random.nextDouble(0.0, 1e12)
            val originalDebt = when (index % 4) {
                0 -> property
                1 -> property + liquid + financial
                else -> random.nextDouble(0.0, 1e12)
            }
            val scenarioDebt = if (index % 2 == 0) 0.0 else scenarioRandom.nextDouble(0.0, 1e12)
            val liabilities = originalDebt + scenarioDebt
            val input = FinancialInputData.usAverageData().copy(
                liquidAssets = liquid, financialAssets = financial, propertyAssets = property, liabilities = liabilities
            )
            val expected = liquid + financial - maxOf(0.0, originalDebt - property) - scenarioDebt
            assertEquals("input $index", expected, ProjectionParams.fireStartCapital(input, scenarioDebt), 0.001)
            val params = ProjectionParams.from(input, today = today, uncoveredScenarioDebt = scenarioDebt)
            assertEquals("params $index", expected, params.startCapital, 0.001)
            assertEquals("Fidelity $index", liquid + financial - maxOf(0.0, liabilities - property),
                FinancialMetricEvaluator.fidelityCapital(liquid, financial, property, liabilities), 0.0)
        }
    }

    @Test
    fun `base FIRE position preserves the sign across property and asset coverage boundaries`() {
        val standard = FinancialInputData.usAverageData()
        for ((debt, position) in listOf(
            0.0 to 55_000.0, 280_000.0 to 55_000.0, 335_000.0 to 0.0,
            400_000.0 to -65_000.0, 2_000_000.0 to -1_665_000.0
        )) {
            val input = standard.copy(liabilities = debt)
            assertEquals("D=$debt", position, ProjectionParams.from(input, today = today).startCapital, 0.0)
        }
    }

    @Test
    fun `FIRE accounts for uncovered expenses and the property remaining after a sale`() {
        val base = FinancialInputData.usAverageData()
        val stressed = base.copy(liquidAssets = 0.0, financialAssets = 0.0, liabilities = 325_000.0)
        assertEquals(-145_000.0, ProjectionParams.fireStartCapital(stressed, 145_000.0), 0.0)
        assertEquals(-265_000.0,
            ProjectionParams.fireStartCapital(stressed.copy(liabilities = 545_000.0), 145_000.0), 0.0)
        val sold = base.copy(liquidAssets = 135_000.0, propertyAssets = 160_000.0)
        assertEquals(155_000.0, ProjectionParams.fireStartCapital(sold), 0.0)
    }

    @Test
    fun `remaining property cannot cover an expense shortfall after sale and inheritance`() {
        // Продажа добавила 120 000 к L и уменьшила P на ту же сумму. Наследство добавило ещё 72 000.
        val afterWindfalls = FinancialInputData.usAverageData().copy(liquidAssets = 207_000.0, propertyAssets = 160_000.0)
        val coverage = coverOneOffExpense(afterWindfalls.liquidAssets, afterWindfalls.financialAssets, 250_000.0)
        assertEquals(3_000.0, coverage.uncoveredDebt, 0.0)
        for ((originalDebt, expectedFire, expectedFidelity) in listOf(
            Triple(120_000.0, -3_000.0, 0.0),
            Triple(180_000.0, -23_000.0, -23_000.0)
        )) {
            val input = afterWindfalls.copy(
                liquidAssets = coverage.liquidAssets,
                financialAssets = coverage.financialAssets,
                liabilities = originalDebt + coverage.uncoveredDebt
            )
            val metrics = FinanceCalculator.calculate(input, today = today, uncoveredScenarioDebt = coverage.uncoveredDebt)
            val trajectory = FinanceCalculator.generateTrajectory(
                metrics, input, today = today, uncoveredScenarioDebt = coverage.uncoveredDebt
            )
            assertEquals(expectedFire, trajectory.first().accumulatedCapital, 0.0)
            assertEquals(expectedFidelity, metrics.fidelityCapital, 0.0)
            assertEquals(160_000.0 - originalDebt - 3_000.0, metrics.netWorth, 0.0)
            assertEquals(metrics.netWorth / 57_600.0, metrics.financialFreedomRatio, 0.0)
        }
    }

    @Test
    fun `scenario debt must be within total liabilities`() {
        val input = FinancialInputData.usAverageData().copy(liabilities = 100.0)
        assertEquals(54_900.0, ProjectionParams.fireStartCapital(input, 100.0), 0.0)
        for (debt in listOf(-0.01, 100.01, Double.NaN, Double.POSITIVE_INFINITY)) {
            assertThrows(IllegalArgumentException::class.java) { ProjectionParams.fireStartCapital(input, debt) }
        }
    }

    @Test
    fun `unavailable Fidelity target has neutral fallback and zero ratio regardless of capital`() {
        for (target in listOf(-100.0, -0.0, 0.0)) {
            for (capital in listOf(-100.0, 0.0, 100.0)) {
                assertEquals("capital=$capital target=$target", AuditIndicatorStatus.NEUTRAL, FinancialMetricEvaluator.getFidelityStatus(capital, target))
                assertEquals(0.0, FinancialMetricEvaluator.calculateFidelityRatio(capital, target), 0.0)
                assertEquals(0.0, FinancialMetricEvaluator.calculateFidelityPercent(capital, target), 0.0)
            }
        }
        for (input in listOf(
            FinancialInputData.usAverageData().copy(birthDate = "invalid-date"),
            FinancialInputData.usAverageData().copy(monthlyIncome = 0.0)
        )) {
            val metrics = FinanceCalculator.calculate(input, today = today)
            assertTrue(!metrics.isFidelityAvailable)
            assertEquals(0.0, metrics.fidelityRatio, 0.0)
            for (lang in AppLanguage.values()) {
                val opinion = AuditorAnalysisGenerator.generate(input, metrics, lang)
                assertTrue((opinion.positive + opinion.neutral + opinion.negative).none { it.id == "fidelity" })
            }
        }
    }

    @Test
    fun `audit groups and icons follow their rules for 100 seeded profiles in all languages`() {
        val random = Random(20261107)
        val seenGroups = mutableSetOf<AuditIndicatorStatus>()
        repeat(100) { index ->
            val inflation = random.nextDouble(0.0, 10.0)
            val input = FinancialInputData.usAverageData().copy(
                birthDate = if (index % 17 == 0) "invalid-date" else today.minusYears(random.nextLong(18, 100)).toString(),
                monthlyIncome = if (index % 7 == 0) 0.0 else random.nextDouble(0.0, 20_000.0),
                monthlyExpenses = if (index % 11 == 0) 0.0 else random.nextDouble(0.0, 20_000.0),
                liquidAssets = random.nextDouble(0.0, 50_000.0),
                financialAssets = random.nextDouble(0.0, 2_000_000.0),
                propertyAssets = random.nextDouble(0.0, 2_000_000.0),
                liabilities = if (index % 9 == 0) 0.0 else random.nextDouble(0.0, 3_000_000.0),
                nominalReturnPercent = if (index % 10 == 0) inflation else random.nextDouble(-20.0, 20.0),
                inflationPercent = inflation,
                includeFinancialInEmergencyFund = index % 2 == 0,
                currencySymbol = if (index % 5 == 0) "¥" else "€"
            )
            val metrics = FinanceCalculator.calculate(input, today = today)
            val statuses = mapOf(
                "cash_flow" to FinancialMetricEvaluator.getCashFlowStatus(metrics.cashFlow, metrics.savingsRate),
                "savings_rate" to FinancialMetricEvaluator.getSavingsRateStatus(metrics.savingsRate),
                "emergency_fund" to FinancialMetricEvaluator.getSafetyMonthsStatus(metrics.safetyMonths),
                "safety_months" to FinancialMetricEvaluator.getSafetyMonthsStatus(metrics.safetyMonths),
                "debt_ratio" to FinancialMetricEvaluator.getDebtRatioStatus(metrics.debtRatio),
                "net_worth" to FinancialMetricEvaluator.getNetWorthStatus(metrics.netWorth, metrics.totalAssets),
                "fidelity" to if (metrics.isFidelityAvailable) FinancialMetricEvaluator.getFidelityStatus(metrics.fidelityCapital, metrics.fidelityTarget) else null,
                "cfs" to FinancialMetricEvaluator.getCfsStatus(metrics.financialFreedomRatio),
                "real_return" to FinancialMetricEvaluator.getRealReturnStatus(metrics.realReturnPercent)
            )
            val unavailableIds = metrics.scores.components.components.filterNot { it.isAvailable }
                .map { it.id.stableId }.toSet()
            for (lang in AppLanguage.values()) {
                val opinion = AuditorAnalysisGenerator.generate(input, metrics, lang)
                val groups = listOf(
                    Triple(AuditIndicatorStatus.POSITIVE, opinion.positive, listOf("✅", "🎉")),
                    Triple(AuditIndicatorStatus.NEUTRAL, opinion.neutral, listOf("ℹ️")),
                    Triple(AuditIndicatorStatus.NEGATIVE, opinion.negative, listOf("⚠️", "🚨"))
                )
                assertEquals(statuses.keys - unavailableIds, groups.flatMap { it.second }.map { it.id }.toSet())
                assertEquals(unavailableIds, opinion.unavailable.map { it.id }.toSet())
                assertEquals(statuses.size, opinion.totalCount)
                for ((status, items, icons) in groups) {
                    for (item in items) {
                        val label = "profile=$index language=$lang id=${item.id}: ${item.text}"
                        seenGroups += status
                        assertEquals(label, status, item.status)
                        assertEquals(label, statuses[item.id], item.status)
                        if (item.id == "cash_flow") {
                            val icon = when {
                                metrics.cashFlow > 0.0 -> "✅"
                                metrics.cashFlow == 0.0 -> "⚠️"
                                else -> "🚨"
                            }
                            assertTrue(label, item.text.startsWith(icon))
                        } else {
                            assertTrue(label, icons.any { item.text.startsWith(it) })
                        }
                    }
                }
            }
        }
        assertEquals(AuditIndicatorStatus.values().toSet(), seenGroups)
    }

    @Test
    fun `calculated total remains green with neutral CFS at both ends of the neutral interval`() {
        for ((cfs, expectedTotal) in listOf(2.0 to 8.3, 3.0 to 8.4, 4.99 to 8.7)) {
            val input = FinancialInputData.usAverageData().copy(
                monthlyIncome = 10_000.0, monthlyExpenses = 5_000.0,
                liquidAssets = 60_000.0, financialAssets = cfs * 60_000.0 - 60_000.0,
                propertyAssets = 0.0, liabilities = 0.0, includeFinancialInEmergencyFund = true
            )
            val metrics = FinanceCalculator.calculate(input, today = today)
            assertEquals(cfs, metrics.financialFreedomRatio, 0.0)
            assertEquals(AuditIndicatorStatus.NEUTRAL, FinancialMetricEvaluator.getCfsStatus(metrics.financialFreedomRatio))
            assertEquals(6, metrics.scores.components.scoreOf(FinancialAssessmentId.CFS))
            // FA-06: all three previously scored 8.2. Fidelity now distinguishes their capital.
            val total = requireNotNull(metrics.scores.totalScore)
            assertEquals(expectedTotal, total, 0.0)
            assertEquals(AuditIndicatorStatus.POSITIVE, metrics.scores.overallStatus)
            assertEquals(SuccessGreen, ScoreColorEvaluator.getTotalScoreColor(total))
        }
    }
}
