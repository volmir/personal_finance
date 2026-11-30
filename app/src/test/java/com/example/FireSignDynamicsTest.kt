package com.example

import com.example.domain.ProjectionEngine
import com.example.domain.ProjectionParams
import com.example.domain.TemporaryExpense
import com.example.domain.advanceBalance
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * FIRE-M04: постоянные регрессии знаковой динамики позиции по п.2
 * docs/fire-model-methodology.md. Эталон ниже намеренно записан независимо:
 * через (1+r)^dt и явные точки перехода, без bisection из production-кода.
 */
class FireSignDynamicsTest {

    private fun tolerance(expected: Double, factor: Double = 1e-9): Double =
        factor * maxOf(1.0, abs(expected))

    private fun positiveBranchFormula(balance: Double, flow: Double, dt: Double, r: Double): Double {
        if (dt == 0.0) return balance
        if (abs(r) <= 0.0001) return balance + flow * dt
        val growth = (1.0 + r).pow(dt)
        return balance * growth + flow * (growth - 1.0) / r
    }

    private fun referenceAdvance(balance: Double, flow: Double, dt: Double, r: Double): Double {
        if (dt == 0.0) return balance
        if (abs(r) <= 0.0001) return balance + flow * dt
        if (balance < 0.0) {
            if (flow <= 0.0) return balance + flow * dt
            val payoff = -balance / flow
            return if (dt <= payoff) {
                balance + flow * dt
            } else {
                flow * ((1.0 + r).pow(dt - payoff) - 1.0) / r
            }
        }
        val endBalance = positiveBranchFormula(balance, flow, dt, r)
        if (flow >= 0.0 || endBalance >= 0.0) return endBalance
        val denominator = flow + balance * r
        if (denominator == 0.0) return endBalance
        val crossing = ln(flow / denominator) / ln(1.0 + r)
        return if (dt <= crossing) endBalance else flow * (dt - crossing)
    }

    private fun engine(
        startCapital: Double,
        annualCashFlow: Double,
        annualExpenses: Double = 1_000.0,
        r: Double = 0.05,
        temporaryExpenses: List<TemporaryExpense> = emptyList(),
        deferredReduction: Double = 0.0,
        deferredStartYears: Double = 18.0,
        maxYears: Int = 20
    ) = ProjectionEngine(
        ProjectionParams(
            currentAge = 30,
            lifeExpectancy = 30 + maxYears,
            startCapital = startCapital,
            annualCashFlow = annualCashFlow,
            annualExpenses = annualExpenses,
            realReturnRate = r,
            temporaryExpenses = temporaryExpenses,
            deferredAnnualExpenseReduction = deferredReduction,
            deferredStartYears = deferredStartYears
        )
    )

    @Test
    fun `all sign transitions match the independent piecewise reference`() {
        val rates = listOf(-0.25, 0.0, 0.25)
        val balances = listOf(-1_000.0, -1.0, -0.0, 0.0, 1.0, 1_000.0)
        val flows = listOf(-1_000.0, -250.0, 0.0, 250.0, 1_000.0)
        val times = listOf(0.0, 0.001, 0.25, 0.5, 1.0, 2.0, 7.5)
        for (r in rates) {
            for (balance in balances) {
                for (flow in flows) {
                    for (dt in times) {
                        val expected = referenceAdvance(balance, flow, dt, r)
                        val actual = advanceBalance(balance, flow, dt, r)
                        assertEquals(
                            "balance=$balance flow=$flow dt=$dt r=$r",
                            expected,
                            actual,
                            tolerance(expected)
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `zero balance and zero flow keep their specified branches`() {
        val rates = listOf(-0.5, -0.0001, 0.0, 0.0001, 3.0)
        val times = listOf(0.0, 0.001, 0.5, 1.0, 10.0)
        for (r in rates) {
            for (dt in times) {
                assertEquals("B=0 C=0 dt=$dt r=$r", 0.0, advanceBalance(0.0, 0.0, dt, r), 0.0)
                assertEquals("B=0 C<0 dt=$dt r=$r", -100.0 * dt, advanceBalance(0.0, -100.0, dt, r), 0.0)
                assertEquals("B<0 C=0 dt=$dt r=$r", -100.0, advanceBalance(-100.0, 0.0, dt, r), 0.0)
                assertEquals("B<0 C<0 dt=$dt r=$r", -100.0 - 50.0 * dt, advanceBalance(-100.0, -50.0, dt, r), 0.0)
                assertEquals(
                    "B=0 C>0 dt=$dt r=$r",
                    positiveBranchFormula(0.0, 100.0, dt, r),
                    advanceBalance(0.0, 100.0, dt, r),
                    tolerance(positiveBranchFormula(0.0, 100.0, dt, r))
                )
                assertEquals(
                    "B>0 C=0 dt=$dt r=$r",
                    positiveBranchFormula(100.0, 0.0, dt, r),
                    advanceBalance(100.0, 0.0, dt, r),
                    tolerance(positiveBranchFormula(100.0, 0.0, dt, r))
                )
            }
        }
    }

    @Test
    fun `debt is repaid before any investment return accrues on the remaining time`() {
        for (r in listOf(0.1, 0.0, -0.2)) {
            val balance = -100.0
            val flow = 50.0
            val payoff = 2.0
            assertEquals("payoff r=$r", 0.0, advanceBalance(balance, flow, payoff, r), 1e-12)
            assertEquals(
                "before payoff r=$r",
                -0.05,
                advanceBalance(balance, flow, payoff - 0.001, r),
                1e-12
            )
            assertEquals(
                "one year after payoff r=$r",
                positiveBranchFormula(0.0, flow, 1.0, r),
                advanceBalance(balance, flow, payoff + 1.0, r),
                tolerance(1.0)
            )
            assertEquals(
                "half year after payoff r=$r",
                positiveBranchFormula(0.0, flow, 0.5, r),
                advanceBalance(balance, flow, payoff + 0.5, r),
                tolerance(1.0)
            )
        }
    }

    @Test
    fun `capital depletion switches to linear debt exactly at the computed crossing`() {
        for (r in listOf(0.25, -0.25)) {
            val balance = 100.0
            val flow = -100.0
            val crossing = ln(flow / (flow + balance * r)) / ln(1.0 + r)
            assertEquals("crossing r=$r", 0.0, advanceBalance(balance, flow, crossing, r), 1e-9)
            assertEquals(
                "before crossing r=$r",
                positiveBranchFormula(balance, flow, crossing - 0.01, r),
                advanceBalance(balance, flow, crossing - 0.01, r),
                tolerance(10.0)
            )
            assertEquals(
                "after crossing r=$r",
                flow * 0.75,
                advanceBalance(balance, flow, crossing + 0.75, r),
                1e-9
            )
        }
    }

    @Test
    fun `dynamics are additive on segments without a regime change`() {
        val cases = listOf(
            Triple(1_000.0, 50.0, 0.05),
            Triple(0.0, 50.0, 0.05),
            Triple(-1_000.0, 50.0, 0.05),
            Triple(-1_000.0, -50.0, 0.05),
            Triple(1_000.0, 0.0, -0.2),
            Triple(0.0, -50.0, -0.2)
        )
        for ((balance, flow, r) in cases) {
            for (split in listOf(0.0, 0.25, 0.5, 0.9)) {
                val total = 1.0
                val combined = advanceBalance(balance, flow, total, r)
                val chained = advanceBalance(advanceBalance(balance, flow, split, r), flow, total - split, r)
                assertEquals(
                    "balance=$balance flow=$flow r=$r split=$split",
                    combined,
                    chained,
                    tolerance(combined)
                )
            }
        }

        val withIntervals = engine(
            startCapital = 10_000.0,
            annualCashFlow = 500.0,
            annualExpenses = 1_000.0,
            r = 0.07,
            temporaryExpenses = listOf(TemporaryExpense(100.0, 4.0)),
            deferredReduction = 50.0,
            deferredStartYears = 10.0
        )
        // [0, 4): временный платёж действует; [4, 10): только базовый поток.
        val flowDuringTemporary = withIntervals.ongoingAnnualCashFlow - 100.0
        assertEquals(
            withIntervals.accumulatedCapitalAt(3.0),
            advanceBalance(withIntervals.accumulatedCapitalAt(1.0), flowDuringTemporary, 2.0, 0.07),
            tolerance(withIntervals.accumulatedCapitalAt(3.0))
        )
        assertEquals(
            withIntervals.accumulatedCapitalAt(8.0),
            advanceBalance(withIntervals.accumulatedCapitalAt(6.0), withIntervals.ongoingAnnualCashFlow, 2.0, 0.07),
            tolerance(withIntervals.accumulatedCapitalAt(8.0))
        )
        // [10, ...): действует отложенное снижение расходов.
        val flowAfterReduction = withIntervals.ongoingAnnualCashFlow + withIntervals.deferredReduction
        assertEquals(
            withIntervals.accumulatedCapitalAt(14.0),
            advanceBalance(withIntervals.accumulatedCapitalAt(12.0), flowAfterReduction, 2.0, 0.07),
            tolerance(withIntervals.accumulatedCapitalAt(14.0))
        )
    }

    @Test
    fun `cash flow changes exactly on coincident temporary deferred and horizon boundaries`() {
        val params = ProjectionParams(
            currentAge = 30,
            lifeExpectancy = 50,
            startCapital = -100.0,
            annualCashFlow = 400.0,
            annualExpenses = 1_000.0,
            realReturnRate = 0.1,
            temporaryExpenses = listOf(
                TemporaryExpense(400.0, 2.5),
                TemporaryExpense(200.0, 2.5),
                TemporaryExpense(0.0, 20.0)
            ),
            deferredAnnualExpenseReduction = 300.0,
            deferredStartYears = 2.5
        )
        val engine = ProjectionEngine(params)
        assertEquals(1_000.0, engine.ongoingAnnualCashFlow, 0.0)
        assertEquals(-100.0, engine.accumulatedCapitalAt(0.0), 0.0)

        for (r in listOf(0.1, 0.0, -0.2)) {
            val rateEngine = ProjectionEngine(params.copy(realReturnRate = r))
            // Погашение −100 потоком 400 занимает 0.25 года, затем 2.25 года начисления.
            val atBoundary = positiveBranchFormula(0.0, 400.0, 2.25, r)
            assertEquals("t=2.5 r=$r", atBoundary, rateEngine.accumulatedCapitalAt(2.5), tolerance(atBoundary))
            assertEquals(
                "t=2.5-epsilon r=$r",
                atBoundary,
                rateEngine.accumulatedCapitalAt(Math.nextDown(2.5)),
                1e-6
            )
            assertEquals(
                "t=2.5+epsilon r=$r",
                atBoundary,
                rateEngine.accumulatedCapitalAt(Math.nextUp(2.5)),
                1e-6
            )

            val atHorizon = positiveBranchFormula(atBoundary, 1_300.0, 17.5, r)
            assertEquals("horizon r=$r", atHorizon, rateEngine.accumulatedCapitalAt(20.0), tolerance(atHorizon))
        }
    }

    @Test
    fun `zero duration temporary expenses do not change cash flow or accumulated capital`() {
        val positiveDurations = listOf(TemporaryExpense(400.0, 2.5), TemporaryExpense(200.0, 2.5))
        val withoutZeroDuration = engine(
            startCapital = -100.0,
            annualCashFlow = 400.0,
            annualExpenses = 1_000.0,
            r = 0.1,
            temporaryExpenses = positiveDurations,
            deferredReduction = 300.0,
            deferredStartYears = 2.5
        )
        val withZeroDuration = engine(
            startCapital = -100.0,
            annualCashFlow = 400.0,
            annualExpenses = 1_000.0,
            r = 0.1,
            temporaryExpenses = positiveDurations + TemporaryExpense(123.0, 0.0),
            deferredReduction = 300.0,
            deferredStartYears = 2.5
        )
        assertEquals(withoutZeroDuration.ongoingAnnualExpenses, withZeroDuration.ongoingAnnualExpenses, 0.0)
        assertEquals(withoutZeroDuration.ongoingAnnualCashFlow, withZeroDuration.ongoingAnnualCashFlow, 0.0)
        for (t in listOf(0.0, 0.25, 2.5, 5.0, 20.0)) {
            assertEquals(
                "t=$t",
                withoutZeroDuration.accumulatedCapitalAt(t),
                withZeroDuration.accumulatedCapitalAt(t),
                0.0
            )
        }
    }

    @Test
    fun `a larger initial deficit never improves accumulated capital`() {
        val startCapitals = listOf(
            -2_000_000.0, -1_000_000.0, -100_000.0, -1.0, 0.0, 1.0, 100_000.0, 2_000_000.0
        )
        val times = listOf(0.0, 0.25, 1.0, 2.4, 2.5, 2.6, 5.0, 10.0, 19.99, 20.0)
        for (annualCashFlow in listOf(50_000.0, 0.0, -50_000.0)) {
            for (r in listOf(0.06, 0.0, -0.2)) {
                val engines = startCapitals.map { startCapital ->
                    engine(
                        startCapital = startCapital,
                        annualCashFlow = annualCashFlow,
                        r = r,
                        temporaryExpenses = listOf(TemporaryExpense(100.0, 2.5)),
                        deferredReduction = 50.0,
                        deferredStartYears = 10.0
                    )
                }
                for (t in times) {
                    val values = engines.map { it.accumulatedCapitalAt(t) }
                    for (index in 1 until values.size) {
                        assertTrue(
                            "flow=$annualCashFlow r=$r t=$t " +
                                "start=${startCapitals[index - 1]}->${startCapitals[index]} " +
                                "values=${values[index - 1]}->${values[index]}",
                            values[index] >= values[index - 1] - tolerance(values[index - 1])
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `sign dynamics stay finite across supported amounts and near zero rates`() {
        val balances = listOf(-1e12, -1.0, -0.0, 0.0, 1.0, 1e12)
        val flows = listOf(-1e12, -1.0, 0.0, 1.0, 1e12)
        val times = listOf(0.0, 0.001, 0.5, 1.0, 50.0, 120.0)
        for (r in listOf(-0.5, -0.0001, -0.000099999, 0.0, 0.0001, 0.000100001, 3.0)) {
            for (balance in balances) {
                for (flow in flows) {
                    for (dt in times) {
                        val value = advanceBalance(balance, flow, dt, r)
                        assertTrue(
                            "balance=$balance flow=$flow dt=$dt r=$r produced $value",
                            value.isFinite()
                        )
                    }
                }
            }
        }

        val engines = listOf(
            engine(1e12, 1e12, annualExpenses = 1e12, r = 3.0, maxYears = 120),
            engine(-1e12, -1e12, annualExpenses = 1e12, r = 3.0, maxYears = 120),
            engine(-1e12, 1e12, annualExpenses = 1e12, r = -0.5, maxYears = 120),
            engine(1e12, -1e12, annualExpenses = 1e12, r = 0.0, maxYears = 120),
            engine(-1e12, 1e12, annualExpenses = 1e12, r = 0.000100001, maxYears = 120)
        )
        for (engine in engines) {
            for (t in listOf(0.0, 0.5, 5.0, 20.0, 60.0, 119.99, 120.0)) {
                val value = engine.accumulatedCapitalAt(t)
                assertTrue("engine r=${engine.r} t=$t produced $value", value.isFinite())
            }
        }
    }

    @Test
    fun `positive branches match the legacy compounding formula`() {
        val balanceFlows = listOf(
            1_000.0 to 500.0,
            1_000.0 to 0.0,
            0.0 to 500.0,
            1_000.0 to -10.0,
            1_000_000_000_000.0 to 1_000_000.0
        )
        for (r in listOf(3.0, 0.25, 0.0001, 0.0, -0.0001, -0.25, -0.5)) {
            for ((balance, flow) in balanceFlows) {
                for (dt in listOf(0.0, 0.25, 1.0, 7.5)) {
                    val expected = positiveBranchFormula(balance, flow, dt, r)
                    if (balance == 0.0 && flow < 0.0) continue
                    if (balance > 0.0 && flow < 0.0 && expected < 0.0) continue
                    assertEquals(
                        "balance=$balance flow=$flow dt=$dt r=$r",
                        expected,
                        advanceBalance(balance, flow, dt, r),
                        tolerance(expected)
                    )
                }
            }
        }

        val engine = engine(
            startCapital = 1_000.0,
            annualCashFlow = 500.0,
            annualExpenses = 1_000.0,
            r = 0.07,
            temporaryExpenses = listOf(TemporaryExpense(100.0, 4.0)),
            deferredReduction = 50.0,
            deferredStartYears = 10.0
        )
        val afterTemporary = positiveBranchFormula(1_000.0, 500.0, 4.0, 0.07)
        assertEquals(afterTemporary, engine.accumulatedCapitalAt(4.0), tolerance(afterTemporary))
        val beforeReduction = positiveBranchFormula(afterTemporary, 600.0, 6.0, 0.07)
        assertEquals(beforeReduction, engine.accumulatedCapitalAt(10.0), tolerance(beforeReduction))
        val afterReduction = positiveBranchFormula(beforeReduction, 650.0, 2.0, 0.07)
        assertEquals(afterReduction, engine.accumulatedCapitalAt(12.0), tolerance(afterReduction))
    }
}
