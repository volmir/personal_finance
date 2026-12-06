package com.example

import com.example.data.model.FinancialInputData
import com.example.domain.AuditorAnalysisGenerator
import com.example.domain.FinanceCalculator
import com.example.domain.ProjectionEngine
import com.example.domain.ProjectionParams
import com.example.domain.TemporaryExpense
import com.example.util.localization.AppLanguage
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CapitalGainsTaxTest {
    private val today = LocalDate.of(2026, 1, 1)

    @Test
    fun testRetirementTargetAndTaxDoNotDependOnCurrentAssetMix() {
        val input = FinancialInputData(
            monthlyIncome = 8_000.0,
            monthlyExpenses = 4_800.0,
            liquidAssets = 0.0,
            financialAssets = 0.0,
            birthDate = "1990-01-01",
            lifeExpectancy = 80,
            nominalReturnPercent = 7.5,
            inflationPercent = 2.5,
            capitalGainsTaxPercent = 20.0
        )
        val t = 23.75
        val reference = ProjectionEngine(ProjectionParams.from(input.copy(financialAssets = 1.0), today = today))
        assertEquals(44.0, reference.maxYears, 0.0)
        assertEquals(789_693.0, reference.requiredCapitalAt(t), 2.0)
        val referenceTax = reference.getEffectiveTaxRateAt(t)
        assertTrue(referenceTax > 0.0)

        for ((liquid, financial) in listOf(0.0 to 0.0, 50_000.0 to 0.0, 20_000.0 to 80_000.0)) {
            val profile = input.copy(liquidAssets = liquid, financialAssets = financial)
            val engine = ProjectionEngine(ProjectionParams.from(profile, today = today))
            assertEquals(reference.requiredCapitalAt(t), engine.requiredCapitalAt(t), 0.0)
            assertEquals(referenceTax, engine.getEffectiveTaxRateAt(t), 0.0)
        }

        assertTrue(FinanceCalculator.calculate(input, today = today).effectiveCapitalGainsTaxRate > 0.0)
    }

    @Test
    fun testCapitalGainsTaxCalculationsAndImpact() {
        val baseInput = FinancialInputData(
            monthlyIncome = 100_000.0,
            monthlyExpenses = 50_000.0,
            liquidAssets = 100_000.0,
            financialAssets = 1_000_000.0,
            propertyAssets = 0.0,
            liabilities = 0.0,
            birthDate = "1990-01-01",
            lifeExpectancy = 80,
            nominalReturnPercent = 10.0,
            inflationPercent = 5.0,
            capitalGainsTaxPercent = 20.0
        )

        // 1. Dynamic individual calculation: gain share and effective tax rate are computed from individual user data
        val metrics20 = FinanceCalculator.calculate(baseInput, today = today)
        assertEquals(20.0, metrics20.capitalGainsTaxPercent, 0.01)
        assertTrue(metrics20.capitalGainsGainSharePercent > 0.0)
        assertTrue(metrics20.effectiveCapitalGainsTaxRate > 0.0)

        // Без временных расходов calculate() и движок используют один и тот же расчет налога.
        val engine = ProjectionEngine(ProjectionParams.from(baseInput, today = today))
        assertEquals(
            engine.getEffectiveTaxRateAt(metrics20.yearsToRetirement),
            metrics20.effectiveCapitalGainsTaxRate,
            0.000001
        )
        assertEquals(
            engine.getGainShareAt(metrics20.yearsToRetirement),
            metrics20.capitalGainsGainSharePercent,
            0.000001
        )

        // 2. Custom rate: 23% scales effective tax proportionally
        val input23 = baseInput.copy(capitalGainsTaxPercent = 23.0)
        val metrics23 = FinanceCalculator.calculate(input23, today = today)
        assertEquals(23.0, metrics23.capitalGainsTaxPercent, 0.01)
        assertTrue(metrics23.effectiveCapitalGainsTaxRate > metrics20.effectiveCapitalGainsTaxRate)

        // 3. Higher capital gains tax increases required FIRE capital and years to retirement
        val input0 = baseInput.copy(capitalGainsTaxPercent = 0.0)
        val metrics0 = FinanceCalculator.calculate(input0, today = today)
        assertEquals(0.0, metrics0.effectiveCapitalGainsTaxRate, 0.01)
        assertTrue(metrics23.retirementTargetCapital > metrics0.retirementTargetCapital)
        assertTrue(metrics23.yearsToRetirement >= metrics0.yearsToRetirement)

        // 4. Moving the same amount from financial to liquid assets leaves the projection unchanged.
        val inputNoFin = baseInput.copy(financialAssets = 0.0, liquidAssets = 1_100_000.0)
        val metricsNoFin = FinanceCalculator.calculate(inputNoFin, today = today)
        assertEquals(metrics20.effectiveCapitalGainsTaxRate, metricsNoFin.effectiveCapitalGainsTaxRate, 0.0)
        assertEquals(metrics20.retirementTargetCapital, metricsNoFin.retirementTargetCapital, 0.0)
        assertEquals(metrics20.yearsToRetirement, metricsNoFin.yearsToRetirement, 0.0)

        // Compare tax rates at the same point in the projection with only liquid assets.
        val taxedEngine = ProjectionEngine(ProjectionParams.from(inputNoFin, today = today))
        val untaxedEngine = ProjectionEngine(
            ProjectionParams.from(inputNoFin.copy(capitalGainsTaxPercent = 0.0), today = today)
        )
        val t = 20.0
        assertTrue(t > 0.0 && t < taxedEngine.maxYears)
        assertEquals(0.0, untaxedEngine.getEffectiveTaxRateAt(t), 0.0)
        assertTrue(taxedEngine.getEffectiveTaxRateAt(t) > 0.0)
        assertTrue(taxedEngine.requiredCapitalAt(t) > untaxedEngine.requiredCapitalAt(t))

        // 5. Export summary includes capital gains tax in Block 1 and full effective rate in Block 2 (both RU and EN)
        val exportRu = AuditorAnalysisGenerator.generateExportSummary(baseInput, metrics20, AppLanguage.RU)
        assertTrue(exportRu.contains("Номинальная доходность:"))
        assertTrue(exportRu.contains("• Введённая ставка налога на прирост капитала: 20"))
        assertTrue(exportRu.contains("Оценка эффективной ставки налога при выводе средств в FIRE:"))
        assertFalse(exportRu.contains("эфф."))

        val exportEn = AuditorAnalysisGenerator.generateExportSummary(baseInput, metrics20, AppLanguage.EN)
        assertTrue(exportEn.contains("Nominal return:"))
        assertTrue(exportEn.contains("• Entered capital gains tax rate: 20"))
        assertTrue(exportEn.contains("Estimated effective FIRE withdrawal tax rate:"))
        assertFalse(exportEn.contains("eff."))
    }

    @Test
    fun testTemporaryExpensesUseEngineTaxCalculation() {
        val input = FinancialInputData(
            monthlyIncome = 100_000.0,
            monthlyExpenses = 50_000.0,
            liquidAssets = 100_000.0,
            financialAssets = 1_000_000.0,
            propertyAssets = 0.0,
            liabilities = 0.0,
            birthDate = "1990-01-01",
            lifeExpectancy = 80,
            nominalReturnPercent = 10.0,
            inflationPercent = 5.0,
            capitalGainsTaxPercent = 20.0
        )
        val temporaryExpenses = listOf(TemporaryExpense(annualAmount = 120_000.0, durationYears = 15.0))
        val metrics = FinanceCalculator.calculate(input, temporaryExpenses = temporaryExpenses, today = today)
        val engine = ProjectionEngine(ProjectionParams.from(input, temporaryExpenses = temporaryExpenses, today = today))
        val t = metrics.yearsToRetirement

        assertTrue(t < temporaryExpenses.single().durationYears)
        assertTrue(metrics.effectiveCapitalGainsTaxRate > 0.0)
        assertEquals(engine.getEffectiveTaxRateAt(t), metrics.effectiveCapitalGainsTaxRate, 0.000001)
        assertEquals(engine.getGainShareAt(t), metrics.capitalGainsGainSharePercent, 0.000001)
        assertEquals(engine.requiredCapitalAt(t), metrics.retirementTargetCapital, 0.000001)
    }
}
