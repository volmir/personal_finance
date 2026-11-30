package com.example.domain

import com.example.data.model.CalculatedMetrics
import com.example.data.model.FinancialInputData
import com.example.data.model.FireStatus
import com.example.data.model.TrajectoryPoint
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.expm1
import kotlin.math.ln1p
import kotlin.math.pow

data class AnnualIncomeReduction(
    val annualAmount: Double,
    val durationYears: Double
)

data class ProjectionParams(
    val currentAge: Int,
    val lifeExpectancy: Int,
    val startCapital: Double,
    val annualCashFlow: Double,
    val annualExpenses: Double,
    val realReturnRate: Double,
    val temporaryExpenses: List<TemporaryExpense> = emptyList(),
    val deferredAnnualExpenseReduction: Double = 0.0,
    val deferredStartYears: Double = 18.0,
    val financialAssets: Double = 0.0,
    val liquidAssets: Double = 0.0,
    val capitalGainsTaxPercent: Double = 0.0,
    val isAgeValid: Boolean = true,
    val annualIncomeReduction: AnnualIncomeReduction? = null
) {
    companion object {
        internal fun fireStartCapital(input: FinancialInputData, uncoveredScenarioDebt: Double = 0.0): Double {
            require(uncoveredScenarioDebt >= 0.0 && uncoveredScenarioDebt <= input.liabilities) {
                "Uncovered scenario debt must be between zero and total liabilities"
            }
            // Имуществом условно покрываются только исходные обязательства.
            val originalDebt = input.liabilities - uncoveredScenarioDebt
            return input.liquidAssets + input.financialAssets -
                maxOf(0.0, originalDebt - input.propertyAssets) - uncoveredScenarioDebt
        }

        fun from(
            input: FinancialInputData,
            temporaryExpenses: List<TemporaryExpense> = emptyList(),
            deferredAnnualExpenseReduction: Double = 0.0,
            deferredStartYears: Double = 18.0,
            extraMonthlyCashFlow: Double = 0.0,
            today: LocalDate = LocalDate.now(),
            uncoveredScenarioDebt: Double = 0.0,
            annualIncomeReduction: AnnualIncomeReduction? = null
        ): ProjectionParams {
            val computedAge = FinanceCalculator.calculateAge(input.birthDate, today)
            val isAgeValid = computedAge != null
            val currentAge = computedAge ?: 0
            val startCapital = fireStartCapital(input, uncoveredScenarioDebt)
            val cashFlow = input.monthlyIncome - input.monthlyExpenses + extraMonthlyCashFlow
            val realReturnPercent = FinanceCalculator.calculateRealReturnPercent(
                input.nominalReturnPercent,
                input.inflationPercent
            )

            return ProjectionParams(
                currentAge = currentAge,
                lifeExpectancy = input.lifeExpectancy,
                startCapital = startCapital,
                annualCashFlow = cashFlow * 12.0,
                annualExpenses = input.monthlyExpenses * 12.0,
                realReturnRate = realReturnPercent / 100.0,
                temporaryExpenses = temporaryExpenses,
                deferredAnnualExpenseReduction = deferredAnnualExpenseReduction,
                deferredStartYears = deferredStartYears,
                financialAssets = input.financialAssets,
                liquidAssets = input.liquidAssets,
                capitalGainsTaxPercent = FinancialInputLimits.clampTaxPercent(input.capitalGainsTaxPercent),
                isAgeValid = isAgeValid,
                annualIncomeReduction = annualIncomeReduction
            )
        }
    }
}

internal data class TaxInfo(
    val gainShare: Double,
    val effectiveRate: Double,
    val factor: Double
)

internal fun advanceBalance(balance: Double, annualCashFlow: Double, dt: Double, r: Double): Double {
    if (dt == 0.0) return balance
    if (abs(r) <= 0.0001 || (balance <= 0.0 && annualCashFlow <= 0.0)) {
        return balance + annualCashFlow * dt
    }

    val logGrowth = ln1p(r)
    fun investedBalance(initialBalance: Double, years: Double): Double {
        val growth = logGrowth * years
        return initialBalance * exp(growth) + annualCashFlow * expm1(growth) / r
    }

    if (balance < 0.0) {
        val yearsToZero = -balance / annualCashFlow
        if (dt < yearsToZero) return balance + annualCashFlow * dt
        return investedBalance(0.0, dt - yearsToZero)
    }

    val endBalance = investedBalance(balance, dt)
    if (annualCashFlow >= 0.0 || endBalance >= 0.0) return endBalance

    // При постоянном потоке капитал исчерпывается один раз, дальше долг меняется линейно.
    var low = 0.0
    var high = dt
    repeat(60) {
        val mid = (low + high) / 2.0
        if (investedBalance(balance, mid) > 0.0) low = mid else high = mid
    }
    return annualCashFlow * (dt - high)
}

class ProjectionEngine(val params: ProjectionParams) {

    data class RetirementResult(val years: Double, val status: FireStatus)

    val maxYears: Double = (params.lifeExpectancy - params.currentAge).toDouble().coerceAtLeast(0.0)
    val r: Double = params.realReturnRate.coerceAtLeast(FinancialInputLimits.MIN_REAL_RETURN_RATE)
    // Платёж нулевой (и отрицательной) длительности не действует ни на одном интервале.
    private val effectiveTemp: Double = minOf(
        params.temporaryExpenses.filter { it.durationYears > 0.0 }.sumOf { it.annualAmount },
        params.annualExpenses
    )
    val ongoingAnnualExpenses: Double = (params.annualExpenses - effectiveTemp).coerceAtLeast(0.0)
    val ongoingAnnualCashFlow: Double = params.annualCashFlow + effectiveTemp
    val deferredReduction: Double = params.deferredAnnualExpenseReduction.coerceAtMost(ongoingAnnualExpenses)
    val deferredStartYears: Double = params.deferredStartYears
    private val cashFlowBoundaries = (
        params.temporaryExpenses.map { it.durationYears } + deferredStartYears +
            listOfNotNull(params.annualIncomeReduction?.durationYears)
        )
        .filter { it > 0.0 }.distinct().sorted()

    internal fun taxInfo(t: Double): TaxInfo = taxInfo(t, retirementPresentValue(t))

    private fun taxInfo(t: Double, presentValue: Double): TaxInfo {
        if (!params.isAgeValid || t >= maxYears || r <= 0.0001) {
            return TaxInfo(gainShare = 0.0, effectiveRate = 0.0, factor = 1.0)
        }

        val yearsAfterReduction = (maxYears - maxOf(t, deferredStartYears)).coerceAtLeast(0.0)
        val totalRetirementSpend = ongoingAnnualExpenses * (maxYears - t) -
            deferredReduction * yearsAfterReduction +
            params.temporaryExpenses.sumOf { it.annualAmount * remainingTemporaryYears(it, t) }
        val gainShare = if (totalRetirementSpend > 0.0) {
            (1.0 - presentValue / totalRetirementSpend).coerceIn(0.0, 0.95)
        } else 0.0
        val effectiveRate = (FinancialInputLimits.clampTaxPercent(params.capitalGainsTaxPercent) / 100.0 * gainShare)
            .coerceIn(0.0, FinancialInputLimits.MAX_EFFECTIVE_TAX_RATE)
        return TaxInfo(gainShare, effectiveRate, 1.0 / (1.0 - effectiveRate))
    }

    fun getTaxFactorAt(t: Double): Double = taxInfo(t).factor

    fun getEffectiveTaxRateAt(t: Double): Double = taxInfo(t).effectiveRate * 100.0

    fun getGainShareAt(t: Double): Double = taxInfo(t).gainShare * 100.0

    fun computeBaseRequirement(t: Double, yearsInRetirement: Double): Double {
        if (yearsInRetirement <= 0.0) return 0.0
        return if (t >= deferredStartYears) {
            val exp = (ongoingAnnualExpenses - deferredReduction).coerceAtLeast(0.0)
            FinanceCalculator.annuityPv(exp, r, yearsInRetirement)
        } else {
            val reqFull = FinanceCalculator.annuityPv(ongoingAnnualExpenses, r, yearsInRetirement)
            val remAfterDef = (maxYears - deferredStartYears).coerceAtLeast(0.0)
            val savingsAtDef = if (remAfterDef > 0.0 && deferredReduction > 0.0) {
                FinanceCalculator.annuityPv(deferredReduction, r, remAfterDef)
            } else 0.0
            val discountedSavings = if (abs(r) > 0.0001) {
                savingsAtDef * (1.0 + r).pow(-(deferredStartYears - t))
            } else {
                savingsAtDef
            }
            (reqFull - discountedSavings).coerceAtLeast(0.0)
        }
    }

    private fun remainingTemporaryYears(expense: TemporaryExpense, t: Double): Double =
        (minOf(expense.durationYears, maxYears) - t).coerceAtLeast(0.0)

    private fun retirementPresentValue(t: Double): Double {
        if (t >= maxYears) return 0.0
        val baseRequirement = computeBaseRequirement(t, maxYears - t)
        val temporaryRequirement = params.temporaryExpenses.sumOf {
            FinanceCalculator.annuityPv(it.annualAmount, r, remainingTemporaryYears(it, t))
        }
        return baseRequirement + temporaryRequirement
    }

    fun requiredCapitalAt(t: Double, fixedTaxFactor: Double? = null): Double {
        if (t >= maxYears) return 0.0
        val presentValue = retirementPresentValue(t)
        val taxFactor = fixedTaxFactor ?: taxInfo(t, presentValue).factor
        return (presentValue * taxFactor).coerceAtLeast(0.0)
    }

    fun accumulatedCapitalAt(t: Double): Double {
        if (t == 0.0) return params.startCapital
        var balance = params.startCapital
        var start = 0.0
        for (boundary in cashFlowBoundaries) {
            if (boundary >= t) break
            balance = advanceBalance(balance, annualCashFlowAt(start), boundary - start, r)
            start = boundary
        }
        return advanceBalance(balance, annualCashFlowAt(start), t - start, r)
    }

    private fun annualCashFlowAt(t: Double): Double {
        val temporaryExpenses = params.temporaryExpenses.sumOf {
            if (t < it.durationYears) it.annualAmount else 0.0
        }
        val reduction = if (t >= deferredStartYears) deferredReduction else 0.0
        val lostIncome = params.annualIncomeReduction?.takeIf { t < it.durationYears }?.annualAmount ?: 0.0
        return ongoingAnnualCashFlow - temporaryExpenses + reduction - lostIncome
    }

    /**
     * Проверяет, что в момент [t] капитал неотрицателен и покрывает пенсионную цель.
     */
    fun isFireFeasibleAt(t: Double): Boolean {
        val capital = accumulatedCapitalAt(t)
        return capital >= 0.0 && capital >= requiredCapitalAt(t)
    }

    /**
     * Ищет первый допустимый узел целочисленной сетки сотых года.
     *
     * Позиция FIRE кусочно-нелинейна: меняются знак капитала, временные расходы,
     * отложенное снижение расходов и налоговый коэффициент. Поэтому проверка только
     * последней точки и бисекция с предположением единственного корня могли пропустить
     * раннее достижение. Округление срока вверх могло выбрать недопустимую точку. Здесь
     * последовательно проверяются узлы `t = i / 100` от `0` до `H * 100 - 1`;
     * сам конец горизонта исключён, так как при нём не остаётся лет пенсии и требуемый
     * капитал вырождается в ноль. Возвращается первый узел, где одновременно
     * `B >= 0` и `B >= requiredCapitalAt(t)`, без дополнительного округления.
     *
     * Точность результата — `0.01` года; пересечение, целиком лежащее между узлами,
     * модель не гарантирует. Если допустимого узла нет, возвращается техническое
     * значение `maxYears` со статусом [FireStatus.UNREACHABLE].
     */
    fun findYearsToRetirement(): RetirementResult {
        if (!params.isAgeValid) return RetirementResult(0.0, FireStatus.INVALID_AGE)
        if (params.lifeExpectancy <= params.currentAge) {
            return RetirementResult(0.0, FireStatus.HORIZON_EXHAUSTED)
        }

        val nodeCount = maxYears.toInt() * 100
        for (index in 0 until nodeCount) {
            val years = index / 100.0
            if (isFireFeasibleAt(years)) {
                return RetirementResult(
                    years,
                    if (index == 0) FireStatus.REACHED_NOW else FireStatus.REACHABLE
                )
            }
        }
        return RetirementResult(maxYears, FireStatus.UNREACHABLE)
    }

    fun buildTrajectory(
        precomputedYearsToRetire: Double? = null,
        effectiveTaxRate: Double? = null
    ): List<TrajectoryPoint> {
        if (!params.isAgeValid || maxYears <= 0) {
            return emptyList()
        }
        val totalYears = (params.lifeExpectancy - params.currentAge)
        if (totalYears <= 0) {
            return emptyList()
        }

        val yearsToRetire = precomputedYearsToRetire ?: findYearsToRetirement().years
        val capAtRetirement = accumulatedCapitalAt(yearsToRetire)
        val taxFactorAtRetirement = if (effectiveTaxRate != null) {
            val clamped = effectiveTaxRate.coerceIn(0.0, FinancialInputLimits.MAX_EFFECTIVE_TAX_RATE)
            if (clamped > 0.0 && clamped < 0.99) {
                1.0 / (1.0 - clamped)
            } else {
                1.0
            }
        } else {
            getTaxFactorAt(yearsToRetire)
        }

        val list = mutableListOf<TrajectoryPoint>()
        for (i in 0..totalYears) {
            val currentYearOffset = i.toDouble()
            val ageAtYear = params.currentAge + currentYearOffset
            val isRetired = currentYearOffset >= yearsToRetire

            // Использование единого расчета требуемого капитала
            val required = if (isRetired) {
                requiredCapitalAt(currentYearOffset, fixedTaxFactor = taxFactorAtRetirement)
            } else {
                requiredCapitalAt(currentYearOffset)
            }

            val accumulated = if (!isRetired) {
                accumulatedCapitalAt(currentYearOffset)
            } else {
                val yearsSinceRetirement = currentYearOffset - yearsToRetire
                val baseDraw = if (abs(r) > 0.0001) {
                    ongoingAnnualExpenses * ((1.0 + r).pow(yearsSinceRetirement) - 1.0) / r
                } else {
                    ongoingAnnualExpenses * yearsSinceRetirement
                }
                val savingsDraw = if (currentYearOffset > deferredStartYears && deferredReduction > 0.0) {
                    val tauDef = currentYearOffset - maxOf(yearsToRetire, deferredStartYears)
                    if (tauDef > 0.0) {
                        if (abs(r) > 0.0001) {
                            deferredReduction * ((1.0 + r).pow(tauDef) - 1.0) / r
                        } else {
                            deferredReduction * tauDef
                        }
                    } else 0.0
                } else 0.0

                var tempDraw = 0.0
                for (temp in params.temporaryExpenses) {
                    if (yearsToRetire < temp.durationYears) {
                        val tauRet = minOf(currentYearOffset, temp.durationYears) - yearsToRetire
                        if (tauRet > 0.0) {
                            val fvTau = if (abs(r) > 0.0001) {
                                temp.annualAmount * ((1.0 + r).pow(tauRet) - 1.0) / r
                            } else {
                                temp.annualAmount * tauRet
                            }
                            val comp = if (abs(r) > 0.0001) {
                                fvTau * (1.0 + r).pow(currentYearOffset - minOf(currentYearOffset, temp.durationYears))
                            } else {
                                fvTau
                            }
                            tempDraw += comp
                        }
                    }
                }
                val capCompounded = if (capAtRetirement > 0.0 && abs(r) > 0.0001) {
                    capAtRetirement * (1.0 + r).pow(yearsSinceRetirement)
                } else {
                    capAtRetirement
                }

                capCompounded - (baseDraw - savingsDraw + tempDraw) * taxFactorAtRetirement
            }

            list.add(
                TrajectoryPoint(
                    age = ageAtYear,
                    yearOffset = currentYearOffset,
                    accumulatedCapital = accumulated.coerceAtLeast(0.0),
                    requiredCapital = required.coerceAtLeast(0.0),
                    isRetired = isRetired
                )
            )
        }

        return list
    }
}
