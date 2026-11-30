package com.example

import com.example.domain.ProjectionEngine
import com.example.domain.AnnualIncomeReduction
import com.example.domain.FinanceCalculator
import com.example.domain.FinancialInputLimits
import com.example.domain.ProjectionParams
import com.example.domain.TemporaryExpense
import com.example.domain.advanceBalance
import com.example.data.model.FireStatus
import com.example.data.model.FinancialInputData
import com.example.ui.components.interpolateAccumulatedCapital
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectionEngineTest {

    @Test
    fun `US job loss depletes the remaining reserves after a large expense during the first year`() {
        val input = FinancialInputData.usAverageData().copy(liquidAssets = 0.0, financialAssets = 25_000.0)
        val engine = ProjectionEngine(ProjectionParams.from(
            input,
            today = LocalDate.of(2026, 11, 25),
            annualIncomeReduction = AnnualIncomeReduction(72_000.0, 1.0)
        ))
        assertEquals(25_000.0, engine.accumulatedCapitalAt(0.0), 0.0)
        assertEquals(-31_720.14, engine.accumulatedCapitalAt(1.0), 0.10)
        assertEquals(-17_320.14, engine.accumulatedCapitalAt(2.0), 0.10)
        assertEquals(ProjectionEngine.RetirementResult(28.08, FireStatus.REACHABLE), engine.findYearsToRetirement())
    }

    @Test
    fun `income reduction ends while temporary payments continue at a negative return`() {
        val params = ProjectionParams(
            currentAge = 40, lifeExpectancy = 80, startCapital = 100_000.0,
            annualCashFlow = 12_000.0, annualExpenses = 48_000.0, realReturnRate = -0.1,
            temporaryExpenses = listOf(TemporaryExpense(12_000.0, 2.0))
        )
        val baseline = ProjectionEngine(params)
        val engine = ProjectionEngine(params.copy(annualIncomeReduction = AnnualIncomeReduction(60_000.0, 1.0)))
        val halfYearGrowth = sqrt(0.9)
        assertEquals(100_000.0 * halfYearGrowth - 48_000.0 * (1.0 - halfYearGrowth) / 0.1,
            engine.accumulatedCapitalAt(0.5), 1e-8)
        assertEquals(42_000.0, engine.accumulatedCapitalAt(1.0), 1e-8)
        assertEquals(49_800.0, engine.accumulatedCapitalAt(2.0), 1e-8)
        assertEquals(68_820.0, engine.accumulatedCapitalAt(3.0), 1e-8)
        assertEquals(baseline.requiredCapitalAt(0.5), engine.requiredCapitalAt(0.5), 0.0)
    }

    @Test
    fun `job loss leaves zero income projections and immediate retirement unchanged`() {
        val today = LocalDate.of(2026, 11, 25)
        val inputs = listOf(
            FinancialInputData.usAverageData().copy(monthlyIncome = 0.0),
            FinancialInputData.usAverageData().copy(financialAssets = 5_000_000.0)
        )
        for (input in inputs) {
            val reduction = AnnualIncomeReduction(input.monthlyIncome * 12.0, 1.0)
            val baseline = FinanceCalculator.calculate(input, today = today)
            val jobLoss = FinanceCalculator.calculate(input, today = today, annualIncomeReduction = reduction)
            assertEquals(if (input.monthlyIncome > 0.0) FireStatus.REACHED_NOW else FireStatus.UNREACHABLE, jobLoss.fireStatus)
            assertEquals(baseline, jobLoss)
            assertEquals(
                FinanceCalculator.generateTrajectory(baseline, input, today = today),
                FinanceCalculator.generateTrajectory(jobLoss, input, today = today, annualIncomeReduction = reduction)
            )
        }
    }

    @Test
    fun `debt earns no return and cash flow pays it off before investment`() {
        for (rate in listOf(0.1, 0.0, -0.1)) {
            assertEquals(-100.0, advanceBalance(-100.0, 0.0, 3.0, rate), 0.0)
            assertEquals(-100.0, advanceBalance(-100.0, 50.0, 0.0, rate), 0.0)
            assertEquals(-25.0, advanceBalance(-100.0, 50.0, 1.5, rate), 0.0)
            assertEquals(0.0, advanceBalance(-100.0, 50.0, 2.0, rate), 0.0)
            assertEquals(50.0, advanceBalance(-100.0, 50.0, 3.0, rate), 1e-10)
            assertEquals(-50.0, advanceBalance(0.0, -100.0, 0.5, rate), 0.0)
        }
        assertEquals(-100.0, advanceBalance(100.0, -100.0, 2.0, 0.0), 0.0)
    }

    @Test
    fun `negative cash flow compounds until capital is depleted and then grows debt linearly`() {
        val growth = sqrt(1.25)
        val expectedPositive = 100.0 * growth - 100.0 * (growth - 1.0) / 0.25
        assertEquals(expectedPositive, advanceBalance(100.0, -100.0, 0.5, 0.25), 1e-10)
        val yearsToZero = ln(4.0 / 3.0) / ln(1.25)
        assertEquals(-100.0 * (2.0 - yearsToZero), advanceBalance(100.0, -100.0, 2.0, 0.25), 1e-10)
        val yearsToZeroAtNegativeRate = ln(0.8) / ln(0.75)
        assertEquals(-100.0 * (2.0 - yearsToZeroAtNegativeRate),
            advanceBalance(100.0, -100.0, 2.0, -0.25), 1e-10)
    }

    @Test
    fun `rates at the near zero cutoff are linear but rates just outside compound`() {
        for (rate in listOf(-0.0001, 0.0001)) {
            assertEquals(25.0, advanceBalance(0.0, 50.0, 0.5, rate), 0.0)
        }
        for (rate in listOf(-0.0001001, 0.0001001)) {
            val expected = 50.0 * (sqrt(1.0 + rate) - 1.0) / rate
            assertEquals(expected, advanceBalance(0.0, 50.0, 0.5, rate), 1e-9)
        }
    }

    @Test
    fun `temporary expenses and deferred savings change cash flow at their fractional boundaries`() {
        val params = ProjectionParams(
            currentAge = 35,
            lifeExpectancy = 80,
            startCapital = -100.0,
            annualCashFlow = -40.0,
            annualExpenses = 150.0,
            realReturnRate = 0.25,
            temporaryExpenses = listOf(TemporaryExpense(20.0, 1.5), TemporaryExpense(30.0, 0.5)),
            deferredAnnualExpenseReduction = 90.0,
            deferredStartYears = 1.0
        )
        val engine = ProjectionEngine(params)
        for ((year, expected) in listOf(0.0 to -100.0, 0.5 to -120.0, 1.0 to -125.0, 1.5 to -85.0, 2.35 to 0.0)) {
            assertEquals("year=$year", expected, engine.accumulatedCapitalAt(year), 1e-10)
        }
        assertEquals(100.0 * (sqrt(1.25) - 1.0) / 0.25, engine.accumulatedCapitalAt(2.85), 1e-10)
        val trajectory = engine.buildTrajectory()
        assertEquals(-100.0, trajectory.first().accumulatedCapital, 0.0)
        assertEquals(-125.0, trajectory[1].accumulatedCapital, 1e-10)
        assertTrue(trajectory[3].accumulatedCapital > 0.0)
        for (point in trajectory.takeWhile { !it.isRetired }) {
            assertEquals(engine.accumulatedCapitalAt(point.yearOffset), point.accumulatedCapital, 0.0)
        }
    }

    @Test
    fun `zero required capital does not reach FIRE now while in debt`() {
        val engine = ProjectionEngine(ProjectionParams(
            currentAge = 35,
            lifeExpectancy = 80,
            startCapital = -100.0,
            annualCashFlow = 50.0,
            annualExpenses = 0.0,
            realReturnRate = 0.1
        ))
        val result = engine.findYearsToRetirement()
        assertEquals(ProjectionEngine.RetirementResult(2.0, FireStatus.REACHABLE), result)
        assertTrue(engine.isFireFeasibleAt(2.0))
        assertFalse(engine.isFireFeasibleAt(1.99))
    }

    @Test
    fun `grid search matches independent node reference for zero and negative returns`() {
        data class Case(val rate: Double, val income: Double, val expenses: Double)
        val cases = listOf(
            Case(0.0, 600_000.0, 600_000.0),
            Case(-0.04, 600_000.0, 600_000.0),
            Case(0.05, 0.0, 600_000.0),
            Case(0.0, 0.0, 600_000.0),
            Case(FinancialInputLimits.MIN_REAL_RETURN_RATE, 100_000.0, 600_000.0)
        )
        for (case in cases) {
            val engine = ProjectionEngine(ProjectionParams(
                currentAge = 35,
                lifeExpectancy = 80,
                startCapital = 500_000.0,
                annualCashFlow = case.income - case.expenses,
                annualExpenses = case.expenses,
                realReturnRate = case.rate,
                capitalGainsTaxPercent = 20.0
            ))
            val reference = referenceFirstFeasibleNode(engine)
            val result = engine.findYearsToRetirement()

            assertEquals(case.toString(), reference ?: engine.maxYears, result.years, 0.0)
            when (reference) {
                0.0 -> assertEquals(case.toString(), FireStatus.REACHED_NOW, result.status)
                null -> assertEquals(case.toString(), FireStatus.UNREACHABLE, result.status)
                else -> {
                    assertEquals(case.toString(), FireStatus.REACHABLE, result.status)
                    assertTrue(case.toString(), engine.isFireFeasibleAt(reference))
                    val precedingNode = (Math.round(reference * 100) - 1) / 100.0
                    assertFalse(case.toString(), engine.isFireFeasibleAt(precedingNode))
                }
            }
        }
    }

    @Test
    fun `search finds an early feasible node even when the last node fails`() {
        val engine = ProjectionEngine(ProjectionParams(
            currentAge = 40,
            lifeExpectancy = 60,
            startCapital = 1887.0,
            annualCashFlow = -152.0,
            annualExpenses = 100.0,
            realReturnRate = 0.05,
            capitalGainsTaxPercent = 100.0
        ))

        assertFalse(engine.isFireFeasibleAt(19.99))
        assertFalse(engine.isFireFeasibleAt(2.85))
        assertTrue(engine.isFireFeasibleAt(2.86))
        assertEquals(2.86, referenceFirstFeasibleNode(engine)!!, 0.0)
        assertEquals(
            ProjectionEngine.RetirementResult(2.86, FireStatus.REACHABLE),
            engine.findYearsToRetirement()
        )
    }

    @Test
    fun `search excludes the end of horizon even though it becomes feasible there`() {
        val engine = ProjectionEngine(ProjectionParams(
            currentAge = 40,
            lifeExpectancy = 60,
            startCapital = 0.0,
            annualCashFlow = 0.0,
            annualExpenses = 100.0,
            realReturnRate = 0.0
        ))

        // В самом конце горизонта не остаётся лет пенсии, поэтому требуемый капитал равен нулю.
        assertTrue(engine.isFireFeasibleAt(engine.maxYears))
        val result = engine.findYearsToRetirement()
        assertEquals(FireStatus.UNREACHABLE, result.status)
        assertEquals(engine.maxYears, result.years, 0.0)
    }

    @Test
    fun `unreachable profile scans the maximum supported horizon`() {
        val engine = ProjectionEngine(ProjectionParams(
            currentAge = 0,
            lifeExpectancy = 120,
            startCapital = 100.0,
            annualCashFlow = 0.0,
            annualExpenses = 1_000_000_000.0,
            realReturnRate = 0.04878048780487805,
            temporaryExpenses = listOf(TemporaryExpense(1.0, 12.0)),
            deferredAnnualExpenseReduction = 5.0,
            deferredStartYears = 60.0,
            capitalGainsTaxPercent = 20.0
        ))

        val startedAt = System.nanoTime()
        val result = engine.findYearsToRetirement()
        val elapsedMillis = (System.nanoTime() - startedAt) / 1_000_000.0
        val scannedNodes = engine.maxYears.toInt() * 100
        println("FIRE full grid scan: nodes=$scannedNodes, elapsedMillis=$elapsedMillis")

        assertEquals(FireStatus.UNREACHABLE, result.status)
        assertEquals(engine.maxYears, result.years, 0.0)
        assertEquals(12_000, scannedNodes)
    }

    private fun referenceFirstFeasibleNode(engine: ProjectionEngine): Double? =
        generateSequence(0) { it + 1 }
            .map { it / 100.0 }
            .takeWhile { it < engine.maxYears }
            .firstOrNull { t ->
                val balance = engine.accumulatedCapitalAt(t)
                balance >= 0.0 && balance >= engine.requiredCapitalAt(t)
            }

    @Test
    fun `projection rate and tax clamps use shared named limits`() {
        val engine = ProjectionEngine(ProjectionParams(
            currentAge = 35,
            lifeExpectancy = 80,
            startCapital = 100_000.0,
            annualCashFlow = 0.0,
            annualExpenses = 1_000_000.0,
            realReturnRate = -0.75,
            financialAssets = 100_000.0,
            capitalGainsTaxPercent = 100.0
        ))
        assertEquals(FinancialInputLimits.MIN_REAL_RETURN_RATE, engine.r, 0.0)
        val highReturn = ProjectionEngine(engine.params.copy(realReturnRate = 1.0))
        assertEquals(95.0, highReturn.getGainShareAt(0.0), 0.0)
        assertEquals(FinancialInputLimits.MAX_EFFECTIVE_TAX_RATE * 100.0, highReturn.getEffectiveTaxRateAt(0.0), 0.0)
        val trajectory = engine.buildTrajectory(precomputedRetirement = ProjectionEngine.RetirementResult(0.0, FireStatus.REACHED_NOW), effectiveTaxRate = 0.9)
        val expectedFactor = 1.0 / (1.0 - FinancialInputLimits.MAX_EFFECTIVE_TAX_RATE)
        assertEquals(engine.requiredCapitalAt(0.0, fixedTaxFactor = expectedFactor), trajectory.first().requiredCapital, 0.0)
    }

    @Test
    fun testBaseScenario() {
        val params = ProjectionParams(
            currentAge = 35,
            lifeExpectancy = 80,
            startCapital = 500_000.0,
            annualCashFlow = 600_000.0,
            annualExpenses = 600_000.0,
            realReturnRate = 0.05,
            financialAssets = 300_000.0,
            liquidAssets = 200_000.0,
            capitalGainsTaxPercent = 0.0
        )
        val engine = ProjectionEngine(params)
        val retirement = engine.findYearsToRetirement()
        val years = retirement.years

        // 1. Точное значение срока до пенсии из текущей версии
        assertEquals(11.29, years, 0.01)

        val reqAtRetire = engine.requiredCapitalAt(years)
        val accAtRetire = engine.accumulatedCapitalAt(years)

        // Накопленный капитал в точке FIRE покрывает требуемый целевой капитал
        assertEquals(9_683_192.37, reqAtRetire, 10.0)
        assertEquals(9_683_890.20, accAtRetire, 10.0)
        assertTrue(accAtRetire >= reqAtRetire)

        val trajectory = engine.buildTrajectory(retirement, effectiveTaxRate = 0.0)
        assertEquals(47, trajectory.size) // 46 годовых точек и точный момент FIRE
        assertEquals((0..45).map(Int::toDouble), trajectory.map { it.yearOffset }.filter { it != years })
        val retirementPoint = trajectory.first { it.isRetired }
        assertEquals(35.0 + years, retirementPoint.age, 0.0)
        assertEquals(accAtRetire, retirementPoint.accumulatedCapital, 0.0)
        assertEquals(35.0, trajectory.first().age, 0.001)
        assertEquals(80.0, trajectory.last().age, 0.001)
    }

    @Test
    fun `trajectory recovers a deficit and switches to spending at the exact FIRE age`() {
        val engine = ProjectionEngine(ProjectionParams(
            currentAge = 40,
            lifeExpectancy = 44,
            startCapital = -100.0,
            annualCashFlow = 100.0,
            annualExpenses = 100.0,
            realReturnRate = 0.0
        ))

        assertEquals(ProjectionEngine.RetirementResult(2.5, FireStatus.REACHABLE), engine.findYearsToRetirement())
        val points = engine.buildTrajectory()
        assertEquals(listOf(40.0, 41.0, 42.0, 42.5, 43.0, 44.0), points.map { it.age })
        assertEquals(listOf(false, false, false, true, true, true), points.map { it.isRetired })
        assertEquals(listOf(-100.0, 0.0, 100.0, 150.0, 100.0, 0.0), points.map { it.accumulatedCapital })
        assertEquals(listOf(400.0, 300.0, 200.0, 150.0, 100.0, 0.0), points.map { it.requiredCapital })
    }

    @Test
    fun `technical horizon from metrics keeps an unreachable trajectory in accumulation`() {
        val today = LocalDate.of(2026, 11, 30)
        val input = FinancialInputData.usAverageData().copy(
            birthDate = today.minusYears(40).toString(),
            lifeExpectancy = 43,
            liquidAssets = 0.0,
            financialAssets = 0.0,
            propertyAssets = 0.0,
            liabilities = 300.0,
            monthlyIncome = 0.0,
            monthlyExpenses = 50.0
        )
        val metrics = FinanceCalculator.calculate(input, today = today)
        val engine = ProjectionEngine(ProjectionParams.from(input, today = today))
        val points = FinanceCalculator.generateTrajectory(metrics, input, today = today)
        assertEquals(FireStatus.UNREACHABLE, metrics.fireStatus)
        assertEquals(3.0, metrics.yearsToRetirement, 0.0)
        assertEquals(listOf(-300.0, -900.0, -1_500.0, -2_100.0), points.map { it.accumulatedCapital })
        assertTrue(points.none { it.isRetired })
        assertEquals(engine.params.startCapital, points.first().accumulatedCapital, 0.0)
        assertEquals(engine.accumulatedCapitalAt(engine.maxYears), points.last().accumulatedCapital, 0.0)
        assertEquals(0.0, points.last().requiredCapital, 0.0)
    }

    @Test
    fun `retired immediately uses only pension spending across fractional expense boundaries`() {
        val engine = ProjectionEngine(ProjectionParams(
            currentAge = 40,
            lifeExpectancy = 43,
            startCapital = 400.0,
            annualCashFlow = 1_000.0,
            annualExpenses = 100.0,
            realReturnRate = 0.0,
            temporaryExpenses = listOf(TemporaryExpense(20.0, 0.5), TemporaryExpense(10.0, 1.5)),
            deferredAnnualExpenseReduction = 30.0,
            deferredStartYears = 0.75,
            annualIncomeReduction = AnnualIncomeReduction(900.0, 1.0)
        ))
        assertEquals(FireStatus.REACHED_NOW, engine.findYearsToRetirement().status)
        val points = engine.buildTrajectory()
        assertTrue(points.all { it.isRetired })
        // Расходы 100 до 0.5, затем 80 до 0.75, 50 до 1.5 и 40 до горизонта.
        assertEquals(listOf(400.0, 317.5, 272.5, 232.5), points.map { it.accumulatedCapital })
    }

    @Test
    fun `retirement withdrawal uses fixed tax and stops compounding once capital runs out`() {
        val engine = ProjectionEngine(ProjectionParams(
            currentAge = 40,
            lifeExpectancy = 43,
            startCapital = 100.0,
            annualCashFlow = 0.0,
            annualExpenses = 50.0,
            realReturnRate = 0.25
        ))
        assertEquals(FireStatus.REACHED_NOW, engine.findYearsToRetirement().status)
        val points = engine.buildTrajectory(effectiveTaxRate = 0.5)
        // With the overridden tax the annual withdrawal is 100.
        // While invested, B(t) = 400 - 300 * 1.25^t. After exhaustion the deficit grows linearly.
        val exhaustion = ln(4.0 / 3.0) / ln(1.25)
        assertEquals(400.0 - 300.0 * 1.25.pow(1.0), points[1].accumulatedCapital, 1e-10)
        assertEquals(-100.0 * (2.0 - exhaustion), points[2].accumulatedCapital, 1e-10)
        assertEquals(-100.0 * (3.0 - exhaustion), points[3].accumulatedCapital, 1e-10)
        assertTrue(points.all { it.requiredCapital >= 0.0 })
    }

    @Test
    fun testNegativeRealReturn() {
        val params = ProjectionParams(
            currentAge = 35,
            lifeExpectancy = 80,
            startCapital = 500_000.0,
            annualCashFlow = 600_000.0,
            annualExpenses = 600_000.0,
            realReturnRate = -0.04,
            financialAssets = 300_000.0,
            liquidAssets = 200_000.0,
            capitalGainsTaxPercent = 0.0
        )
        val engine = ProjectionEngine(params)
        val years = engine.findYearsToRetirement().years

        // 2. Отрицательная реальная доходность (инфляция опережает доходность капитала)
        assertEquals(31.53, years, 0.01)

        val reqAtRetire = engine.requiredCapitalAt(years)
        val accAtRetire = engine.accumulatedCapitalAt(years)
        assertTrue(reqAtRetire > 0.0)
        assertTrue(accAtRetire >= reqAtRetire)
    }

    @Test
    fun testTemporaryExpense() {
        val params = ProjectionParams(
            currentAge = 35,
            lifeExpectancy = 80,
            startCapital = 500_000.0,
            annualCashFlow = 600_000.0,
            annualExpenses = 600_000.0,
            realReturnRate = 0.05,
            temporaryExpenses = listOf(
                TemporaryExpense(annualAmount = 120_000.0, durationYears = 10.0)
            ),
            financialAssets = 300_000.0,
            liquidAssets = 200_000.0,
            capitalGainsTaxPercent = 0.0
        )
        val engine = ProjectionEngine(params)
        val years = engine.findYearsToRetirement().years

        // 3. Временные расходы (например, ипотека/автокредит на 10 лет с завершением выплат)
        assertEquals(9.58, years, 0.01)

        val reqAtRetire = engine.requiredCapitalAt(years)
        val accAtRetire = engine.accumulatedCapitalAt(years)
        assertTrue(accAtRetire >= reqAtRetire)
    }

    @Test
    fun testDeferredExpenseReduction() {
        val params = ProjectionParams(
            currentAge = 35,
            lifeExpectancy = 80,
            startCapital = 500_000.0,
            annualCashFlow = 600_000.0,
            annualExpenses = 600_000.0,
            realReturnRate = 0.05,
            deferredAnnualExpenseReduction = 150_000.0,
            deferredStartYears = 15.0,
            financialAssets = 300_000.0,
            liquidAssets = 200_000.0,
            capitalGainsTaxPercent = 0.0
        )
        val engine = ProjectionEngine(params)
        val years = engine.findYearsToRetirement().years

        // 4. Отложенное снижение расходов (выход детей на самообеспечение)
        assertEquals(9.71, years, 0.01)

        val reqAtRetire = engine.requiredCapitalAt(years)
        val accAtRetire = engine.accumulatedCapitalAt(years)
        assertTrue(accAtRetire >= reqAtRetire)
    }

    @Test
    fun testCapitalGainsTax20Percent() {
        val params = ProjectionParams(
            currentAge = 35,
            lifeExpectancy = 80,
            startCapital = 500_000.0,
            annualCashFlow = 600_000.0,
            annualExpenses = 600_000.0,
            realReturnRate = 0.05,
            financialAssets = 400_000.0,
            liquidAssets = 100_000.0,
            capitalGainsTaxPercent = 20.0
        )
        val engine = ProjectionEngine(params)
        val years = engine.findYearsToRetirement().years

        // Доля прироста по V/W даёт 12,21 года вместо 12,16 (+0,05 года).
        assertEquals(12.21, years, 0.01)

        // Налог 20% отодвигает срок FIRE по сравнению с базой (12.21 против 11.29)
        assertTrue(years > 11.29)
        val taxFactor = engine.getTaxFactorAt(years)
        assertTrue(taxFactor > 1.0)
    }

    @Test
    fun testTaxInfoWrappersDelegateToSharedCalculation() {
        val params = ProjectionParams(
            currentAge = 35,
            lifeExpectancy = 80,
            startCapital = 500_000.0,
            annualCashFlow = 600_000.0,
            annualExpenses = 600_000.0,
            realReturnRate = 0.05,
            temporaryExpenses = listOf(TemporaryExpense(120_000.0, 10.0)),
            financialAssets = 400_000.0,
            liquidAssets = 100_000.0,
            capitalGainsTaxPercent = 20.0
        )
        val engine = ProjectionEngine(params)
        val t = 12.0
        val taxInfo = engine.taxInfo(t)

        assertEquals(480_000.0, engine.ongoingAnnualExpenses, 0.001)
        assertEquals(720_000.0, engine.ongoingAnnualCashFlow, 0.001)
        assertEquals(taxInfo.factor, engine.getTaxFactorAt(t), 0.000001)
        assertEquals(taxInfo.effectiveRate * 100.0, engine.getEffectiveTaxRateAt(t), 0.000001)
        assertEquals(taxInfo.gainShare * 100.0, engine.getGainShareAt(t), 0.000001)
    }

    @Test
    fun testTaxUsesFullPresentValueAndUndiscountedExpenses() {
        val engine = ProjectionEngine(ProjectionParams(
            currentAge = 40,
            lifeExpectancy = 60,
            startCapital = 0.0,
            annualCashFlow = 0.0,
            annualExpenses = 1_600.0,
            realReturnRate = 0.05,
            temporaryExpenses = listOf(
                TemporaryExpense(100.0, 3.0),
                TemporaryExpense(300.0, 8.0),
                TemporaryExpense(200.0, 25.0)
            ),
            deferredAnnualExpenseReduction = 400.0,
            deferredStartYears = 9.0,
            capitalGainsTaxPercent = 20.0
        ))

        // At t=5, 15 years of ongoing expenses, 11 years of reductions and 3/15 years of active payments.
        val presentValue = 10_539.081041
        val spend = 14_500.0
        val gainShare = 1.0 - presentValue / spend
        assertEquals(presentValue, engine.requiredCapitalAt(5.0, fixedTaxFactor = 1.0), 0.000001)
        assertEquals(gainShare * 100.0, engine.getGainShareAt(5.0), 0.000001)
        assertEquals(gainShare * 20.0, engine.getEffectiveTaxRateAt(5.0), 0.000001)
        assertEquals(presentValue / (1.0 - gainShare * 0.2), engine.requiredCapitalAt(5.0), 0.000001)

        // At t=10, the reduction applies immediately and only the payment capped at the horizon remains.
        val reducedPresentValue = 6_177.387943
        assertEquals(reducedPresentValue, engine.requiredCapitalAt(10.0, fixedTaxFactor = 1.0), 0.000001)
        assertEquals((1.0 - reducedPresentValue / 8_000.0) * 100.0, engine.getGainShareAt(10.0), 0.000001)

        val trajectory = engine.buildTrajectory(precomputedRetirement = ProjectionEngine.RetirementResult(5.0, FireStatus.REACHABLE))
        assertEquals(engine.requiredCapitalAt(5.0), trajectory[5].requiredCapital, 0.000001)
        assertEquals(reducedPresentValue / (1.0 - gainShare * 0.2), trajectory[10].requiredCapital, 0.000001)
    }

    @Test
    fun testTaxVanishesWithNoGainOrRetirementSpending() {
        val common = ProjectionParams(
            currentAge = 35,
            lifeExpectancy = 80,
            startCapital = 100_000.0,
            annualCashFlow = 20_000.0,
            annualExpenses = 10_000.0,
            realReturnRate = 0.05,
            capitalGainsTaxPercent = 20.0
        )
        val cases = listOf(
            common.copy(realReturnRate = -0.05) to 0.0,
            common.copy(realReturnRate = 0.0) to 0.0,
            common.copy(realReturnRate = 0.0001) to 0.0,
            common.copy(annualExpenses = 0.0) to 0.0,
            common.copy(deferredAnnualExpenseReduction = common.annualExpenses, deferredStartYears = 5.0) to 5.0,
            common.copy(isAgeValid = false) to 0.0,
            common.copy(lifeExpectancy = common.currentAge) to 0.0,
            common to 45.0,
            common to 46.0
        )

        for ((params, t) in cases) {
            val engine = ProjectionEngine(params)
            assertEquals(0.0, engine.getGainShareAt(t), 0.0)
            assertEquals(0.0, engine.getEffectiveTaxRateAt(t), 0.0)
            assertEquals(1.0, engine.getTaxFactorAt(t), 0.0)
            if (t >= engine.maxYears) {
                assertEquals(0.0, engine.requiredCapitalAt(t), 0.0)
            }
        }
    }

    @Test
    fun testZeroCapitalGainsTaxKeepsTaxFreeProjectionResults() {
        val params = ProjectionParams(
            currentAge = 35,
            lifeExpectancy = 80,
            startCapital = 500_000.0,
            annualCashFlow = 600_000.0,
            annualExpenses = 600_000.0,
            realReturnRate = 0.05,
            financialAssets = 300_000.0,
            liquidAssets = 200_000.0,
            capitalGainsTaxPercent = 0.0
        )
        val engine = ProjectionEngine(params)

        assertEquals(11.29, engine.findYearsToRetirement().years, 0.01)
        assertEquals(0.0, engine.getEffectiveTaxRateAt(10.0), 0.0)
        assertEquals(1.0, engine.getTaxFactorAt(10.0), 0.0)
    }

    @Test
    fun testTemporaryExpensesAreCappedToAnnualExpenses() {
        val engine = ProjectionEngine(
            ProjectionParams(
                currentAge = 35,
                lifeExpectancy = 80,
                startCapital = 0.0,
                annualCashFlow = 100.0,
                annualExpenses = 600.0,
                realReturnRate = 0.0,
                temporaryExpenses = listOf(
                    TemporaryExpense(annualAmount = 500.0, durationYears = 5.0),
                    TemporaryExpense(annualAmount = 500.0, durationYears = 10.0)
                )
            )
        )

        assertEquals(0.0, engine.ongoingAnnualExpenses, 0.001)
        assertEquals(700.0, engine.ongoingAnnualCashFlow, 0.001)
    }

    @Test
    fun testDeferredReductionIsCappedBeforeDeferredStart() {
        val engine = ProjectionEngine(
            ProjectionParams(
                currentAge = 40,
                lifeExpectancy = 70,
                startCapital = 0.0,
                annualCashFlow = 0.0,
                annualExpenses = 600.0,
                realReturnRate = 0.0,
                deferredAnnualExpenseReduction = 1_000.0,
                deferredStartYears = 18.0
            )
        )

        assertEquals(4_800.0, engine.computeBaseRequirement(t = 0.0, yearsInRetirement = 20.0), 0.001)
    }

    @Test
    fun testTrajectoryUsesDynamicTaxBeforeRetirementAndFixedTaxAfter() {
        val engine = ProjectionEngine(
            ProjectionParams(
                currentAge = 35,
                lifeExpectancy = 80,
                startCapital = 100_000.0,
                annualCashFlow = 0.0,
                annualExpenses = 1_000_000.0,
                realReturnRate = 0.03,
                financialAssets = 100_000.0,
                liquidAssets = 0.0,
                capitalGainsTaxPercent = 50.0
            )
        )
        val points = engine.buildTrajectory(precomputedRetirement = ProjectionEngine.RetirementResult(5.0, FireStatus.REACHABLE), effectiveTaxRate = 0.40)

        assertEquals(engine.requiredCapitalAt(0.0), points.first().requiredCapital, 0.001)
        assertEquals(engine.requiredCapitalAt(5.0, fixedTaxFactor = 1.0 / 0.60), points[5].requiredCapital, 0.001)
        assertTrue(points.first().requiredCapital != points[5].requiredCapital)
    }

    @Test
    fun testRetirementStatuses() {
        val common = ProjectionParams(
            currentAge = 40,
            lifeExpectancy = 80,
            startCapital = 100_000.0,
            annualCashFlow = -600_000.0,
            annualExpenses = 800_000.0,
            realReturnRate = -0.05,
            financialAssets = 0.0,
            liquidAssets = 100_000.0
        )
        val unreachable = ProjectionEngine(common).findYearsToRetirement()
        assertEquals(FireStatus.UNREACHABLE, unreachable.status)
        assertEquals(40.0, unreachable.years, 0.001)

        val exhausted = ProjectionEngine(common.copy(lifeExpectancy = 40)).findYearsToRetirement()
        assertEquals(FireStatus.HORIZON_EXHAUSTED, exhausted.status)
        assertEquals(0.0, exhausted.years, 0.001)

        val invalidAge = ProjectionEngine(common.copy(isAgeValid = false)).findYearsToRetirement()
        assertEquals(FireStatus.INVALID_AGE, invalidAge.status)
        assertEquals(0.0, invalidAge.years, 0.001)

        val reachedNow = ProjectionEngine(common.copy(startCapital = 200_000_000.0)).findYearsToRetirement()
        assertEquals(FireStatus.REACHED_NOW, reachedNow.status)
        assertEquals(0.0, reachedNow.years, 0.001)
    }

    @Test
    fun testDeficitBudgetMatchesBruteForce() {
        val currentAge = 35
        val lifeExpectancy = 75
        val annualExpenses = 1_000_000.0
        val annualCashFlow = -150_000.0
        val r = 0.06
        val proto = ProjectionEngine(ProjectionParams(
            currentAge = currentAge,
            lifeExpectancy = lifeExpectancy,
            startCapital = 0.0,
            annualCashFlow = annualCashFlow,
            annualExpenses = annualExpenses,
            realReturnRate = r,
            financialAssets = 0.0,
            liquidAssets = 0.0
        ))
        val req0 = proto.requiredCapitalAt(0.0)
        val startCapital = req0 * 0.92
        val params = ProjectionParams(
            currentAge = currentAge,
            lifeExpectancy = lifeExpectancy,
            startCapital = startCapital,
            annualCashFlow = annualCashFlow,
            annualExpenses = annualExpenses,
            realReturnRate = r,
            financialAssets = startCapital,
            liquidAssets = 0.0
        )
        val engine = ProjectionEngine(params)
        val res = engine.findYearsToRetirement()

        assertEquals(FireStatus.REACHABLE, res.status)
        assertTrue("years must be positive", res.years > 0.0)

        val bruteForceT = referenceFirstFeasibleNode(engine)
        assertTrue("Brute force must find crossing", bruteForceT != null)
        assertEquals(bruteForceT!!, res.years, 0.0)
        val precedingNode = (Math.round(bruteForceT * 100) - 1) / 100.0
        assertFalse(engine.isFireFeasibleAt(precedingNode))
    }

    @Test
    fun testRandomProfilesAgainstBruteForce() {
        val rng = Random(42)
        val annualExpenses = 1_200_000.0

        for (iteration in 1..300) {
            val currentAge = rng.nextInt(22, 71)
            val horizon = rng.nextInt(3, 61)
            val lifeExpectancy = currentAge + horizon
            val r = rng.nextDouble(-0.03, 0.09)
            val income = annualExpenses * rng.nextDouble(0.0, 1.6)
            val annualCashFlow = income - annualExpenses
            val taxPercent = listOf(0.0, 20.0, 50.0).random(rng)

            val tempCount = rng.nextInt(3)
            val temporaryExpenses = (0 until tempCount).map {
                TemporaryExpense(
                    annualAmount = rng.nextDouble(10_000.0, 150_000.0),
                    durationYears = rng.nextInt(1, 10).toDouble()
                )
            }

            val hasDeferred = rng.nextBoolean()
            val deferredReduction = if (hasDeferred) rng.nextDouble(10_000.0, annualExpenses * 0.3) else 0.0
            val deferredStartYears = rng.nextDouble(1.0, horizon.toDouble())

            val proto = ProjectionEngine(ProjectionParams(
                currentAge = currentAge,
                lifeExpectancy = lifeExpectancy,
                startCapital = 0.0,
                annualCashFlow = annualCashFlow,
                annualExpenses = annualExpenses,
                realReturnRate = r,
                temporaryExpenses = temporaryExpenses,
                deferredAnnualExpenseReduction = deferredReduction,
                deferredStartYears = deferredStartYears,
                financialAssets = 100_000.0,
                capitalGainsTaxPercent = taxPercent
            ))
            val req0 = proto.requiredCapitalAt(0.0)
            val startCapital = req0 * rng.nextDouble(0.10, 0.99)
            val finShare = rng.nextDouble(0.0, 1.0)
            val financialAssets = startCapital * finShare
            val liquidAssets = startCapital - financialAssets

            val params = ProjectionParams(
                currentAge = currentAge,
                lifeExpectancy = lifeExpectancy,
                startCapital = startCapital,
                annualCashFlow = annualCashFlow,
                annualExpenses = annualExpenses,
                realReturnRate = r,
                temporaryExpenses = temporaryExpenses,
                deferredAnnualExpenseReduction = deferredReduction,
                deferredStartYears = deferredStartYears,
                financialAssets = financialAssets,
                liquidAssets = liquidAssets,
                capitalGainsTaxPercent = taxPercent
            )
            val engine = ProjectionEngine(params)
            val result = engine.findYearsToRetirement()

            val bruteForceT = referenceFirstFeasibleNode(engine)

            if (bruteForceT != null) {
                val expectedStatus = if (bruteForceT == 0.0) FireStatus.REACHED_NOW else FireStatus.REACHABLE
                assertEquals(
                    "Profile $iteration: brute force found first node $bruteForceT",
                    expectedStatus,
                    result.status
                )
                assertEquals(
                    "Profile $iteration: engine years ${result.years} vs brute force $bruteForceT",
                    bruteForceT,
                    result.years,
                    0.0
                )
            } else {
                assertEquals(
                    "Profile $iteration: UNREACHABLE only if brute force found no crossing",
                    FireStatus.UNREACHABLE,
                    result.status
                )
                assertEquals(
                    "Profile $iteration: unreachable keeps the technical maxYears",
                    engine.maxYears,
                    result.years,
                    0.0
                )
            }
        }
    }

    @Test
    fun testEdgeReturnRatesHaveNoNaNAndStatusDefined() {
        val rates = listOf(-0.5, 0.0001, 0.0)
        for (r in rates) {
            val params = ProjectionParams(
                currentAge = 35,
                lifeExpectancy = 75,
                startCapital = 500_000.0,
                annualCashFlow = 100_000.0,
                annualExpenses = 600_000.0,
                realReturnRate = r,
                financialAssets = 300_000.0,
                liquidAssets = 200_000.0,
                capitalGainsTaxPercent = 13.0
            )
            val engine = ProjectionEngine(params)
            val res = engine.findYearsToRetirement()
            assertTrue("years should not be NaN for r=$r", !res.years.isNaN())
            assertTrue("years should not be infinite for r=$r", !res.years.isInfinite())
            assertTrue(
                "Status should be valid for r=$r",
                res.status in setOf(
                    FireStatus.REACHABLE,
                    FireStatus.REACHED_NOW,
                    FireStatus.UNREACHABLE,
                    FireStatus.HORIZON_EXHAUSTED,
                    FireStatus.INVALID_AGE
                )
            )
        }
    }

    @Test
    fun testTrajectoryForDeficitAndBaseProfiles() {
        val baseParams = ProjectionParams(
            currentAge = 35,
            lifeExpectancy = 80,
            startCapital = 500_000.0,
            annualCashFlow = 600_000.0,
            annualExpenses = 600_000.0,
            realReturnRate = 0.05,
            financialAssets = 300_000.0,
            liquidAssets = 200_000.0,
            capitalGainsTaxPercent = 0.0
        )

        val protoDeficit = ProjectionEngine(ProjectionParams(
            currentAge = 35,
            lifeExpectancy = 75,
            startCapital = 0.0,
            annualCashFlow = -150_000.0,
            annualExpenses = 1_000_000.0,
            realReturnRate = 0.06,
            financialAssets = 0.0,
            liquidAssets = 0.0
        ))
        val req0 = protoDeficit.requiredCapitalAt(0.0)
        val deficitStartCapital = req0 * 0.92
        val deficitParams = ProjectionParams(
            currentAge = 35,
            lifeExpectancy = 75,
            startCapital = deficitStartCapital,
            annualCashFlow = -150_000.0,
            annualExpenses = 1_000_000.0,
            realReturnRate = 0.06,
            financialAssets = deficitStartCapital,
            liquidAssets = 0.0,
            capitalGainsTaxPercent = 0.0
        )

        val profiles = listOf(baseParams, deficitParams)
        for (params in profiles) {
            val engine = ProjectionEngine(params)
            val res = engine.findYearsToRetirement()
            val taxInfo = engine.taxInfo(res.years)
            val retirementTargetCapital = engine.requiredCapitalAt(res.years, fixedTaxFactor = taxInfo.factor)

            val trajectory = engine.buildTrajectory(
                precomputedRetirement = res,
                effectiveTaxRate = taxInfo.effectiveRate
            )

            assertTrue(trajectory.isNotEmpty())
            assertTrue("Trajectory should have no NaN", trajectory.none { it.accumulatedCapital.isNaN() || it.requiredCapital.isNaN() })
            assertTrue("Last accumulated capital should be non-negative", trajectory.last().accumulatedCapital >= 0.0)

            val retirementAge = params.currentAge + res.years
            val interpolatedAcc = interpolateAccumulatedCapital(trajectory, retirementAge)
            assertTrue("Interpolated capital at retirement age should not be null", interpolatedAcc != null)

            val relDiff = abs(interpolatedAcc!! - retirementTargetCapital) / retirementTargetCapital
            assertTrue("Interpolated accumulated capital vs target difference should be <= 6%, was $relDiff", relDiff <= 0.06)
        }
    }
}
