package com.example.domain

import com.example.domain.model.AuditIndicatorStatus
import com.example.util.localization.AppLanguage
import java.math.BigDecimal
import kotlin.math.abs

/**
 * Единый источник истины (Single Source of Truth) для расчета показателей
 * и определения их статуса (ПОЗИТИВНЫЙ / НЕЙТРАЛЬНЫЙ / НЕГАТИВНЫЙ).
 * Не содержит зависимостей от UI и Compose Color.
 */
object FinancialMetricEvaluator {

    // =========================================================================
    // 1. Денежный поток (Cash Flow)
    // =========================================================================

    /**
     * Статус значения денежного потока. Неположительный поток негативен.
     * При положительном потоке статус позитивен только при конечной норме сбережений > 20%.
     * Для неконечного потока негативный статус служит защитным значением, оценка недоступна.
     */
    fun getCashFlowStatus(cashFlow: Double, savingsRate: Double): AuditIndicatorStatus = when {
        !cashFlow.isFinite() || cashFlow <= CASH_FLOW_SCORE_ZERO_THRESHOLD -> AuditIndicatorStatus.NEGATIVE
        savingsRate.isFinite() && savingsRate > SAVINGS_RATE_POSITIVE_THRESHOLD -> AuditIndicatorStatus.POSITIVE
        else -> AuditIndicatorStatus.NEUTRAL
    }

    const val CASH_FLOW_SCORE_ZERO_THRESHOLD = 0.0

    /**
     * Балл денежного потока. Нулевой и отрицательный поток получают 0.
     * При положительном потоке применяется шкала нормы сбережений с минимумом в 5 баллов.
     * Для этой оценки нужны конечный положительный доход и конечная норма сбережений.
     */
    fun getCashFlowScore(cashFlow: Double, savingsRate: Double, monthlyIncome: Double): Int? {
        if (!cashFlow.isFinite()) return null
        if (cashFlow <= CASH_FLOW_SCORE_ZERO_THRESHOLD) return 0
        if (!monthlyIncome.isFinite() || monthlyIncome <= 0.0) return null
        if (!savingsRate.isFinite()) return null
        return getSavingsRateScore(savingsRate).coerceAtLeast(5)
    }

    // =========================================================================
    // 2. Норма сбережений (Savings Rate)
    // <= 0%: негативный (0 баллов)
    // (0..20%]: нейтральный
    // > 20%: позитивный
    // =========================================================================

    const val SAVINGS_RATE_POSITIVE_THRESHOLD = 20.0
    const val SAVINGS_RATE_NEUTRAL_THRESHOLD = 0.0

    const val SAVINGS_RATE_TIER_LOW = 8.0
    const val SAVINGS_RATE_TIER_MEDIUM = 15.0
    const val SAVINGS_RATE_TIER_HIGH = 35.0
    const val SAVINGS_RATE_TIER_EXCELLENT = 50.0

    fun getSavingsRateStatus(savingsRate: Double): AuditIndicatorStatus = when {
        savingsRate <= SAVINGS_RATE_NEUTRAL_THRESHOLD -> AuditIndicatorStatus.NEGATIVE
        savingsRate > SAVINGS_RATE_POSITIVE_THRESHOLD -> AuditIndicatorStatus.POSITIVE
        else -> AuditIndicatorStatus.NEUTRAL
    }

    fun getSavingsRateScore(savingsRate: Double): Int = when {
        savingsRate <= SAVINGS_RATE_NEUTRAL_THRESHOLD -> 0
        savingsRate < SAVINGS_RATE_TIER_LOW -> 5
        savingsRate < SAVINGS_RATE_TIER_MEDIUM -> 6
        savingsRate <= SAVINGS_RATE_POSITIVE_THRESHOLD -> 7
        savingsRate < SAVINGS_RATE_TIER_HIGH -> 8
        savingsRate < SAVINGS_RATE_TIER_EXCELLENT -> 9
        else -> 10
    }

    // =========================================================================
    // 3 & 4. Запас месячных расходов / Подушка безопасности (Safety Months)
    // >= 6.0 мес.: позитивный (баллы 9..10)
    // 3.0 .. < 6.0 мес.: нейтральный (балл 7)
    // < 3.0 мес.: негативный (баллы 0..4)
    // =========================================================================

    const val SAFETY_MONTHS_POSITIVE_THRESHOLD = 6.0
    const val SAFETY_MONTHS_NEUTRAL_THRESHOLD = 3.0

    const val SAFETY_MONTHS_TIER_CRITICAL = 0.5
    const val SAFETY_MONTHS_TIER_LOW = 1.0
    const val SAFETY_MONTHS_TIER_EXCELLENT = 12.0

    fun getSafetyMonthsStatus(safetyMonths: Double): AuditIndicatorStatus = when {
        safetyMonths >= SAFETY_MONTHS_POSITIVE_THRESHOLD -> AuditIndicatorStatus.POSITIVE
        safetyMonths >= SAFETY_MONTHS_NEUTRAL_THRESHOLD -> AuditIndicatorStatus.NEUTRAL
        else -> AuditIndicatorStatus.NEGATIVE
    }

    fun getSafetyMonthsScore(safetyMonths: Double): Int = when {
        safetyMonths < SAFETY_MONTHS_TIER_CRITICAL -> 0
        safetyMonths < SAFETY_MONTHS_TIER_LOW -> 2
        safetyMonths < SAFETY_MONTHS_NEUTRAL_THRESHOLD -> 4
        safetyMonths < SAFETY_MONTHS_POSITIVE_THRESHOLD -> 7
        safetyMonths < SAFETY_MONTHS_TIER_EXCELLENT -> 9
        else -> 10
    }

    // =========================================================================
    // 5. Коэффициент задолженности (Debt Ratio)
    // <= 0.30: позитивный (баллы 8..10)
    // 0.30 .. 0.60: нейтральный (баллы 6..7)
    // > 0.60: негативный (баллы 0..4)
    // =========================================================================

    const val DEBT_RATIO_POSITIVE_THRESHOLD = 0.30
    const val DEBT_RATIO_NEUTRAL_THRESHOLD = 0.60
    const val DEBT_RATIO_ZERO_THRESHOLD = 0.0

    const val DEBT_RATIO_TIER_EXCELLENT = 0.05
    const val DEBT_RATIO_TIER_VERY_GOOD = 0.15
    const val DEBT_RATIO_TIER_MODERATE = 0.45
    const val DEBT_RATIO_TIER_HIGH = 0.80
    const val DEBT_RATIO_TIER_CRITICAL = 1.0

    fun getDebtRatioStatus(
        debtRatio: Double,
        totalAssets: Double = Double.NaN,
        liabilities: Double = Double.NaN
    ): AuditIndicatorStatus = when {
        debtRatio.isInfinite() -> AuditIndicatorStatus.NEGATIVE
        isDebtRatioPositive(debtRatio, totalAssets, liabilities) -> AuditIndicatorStatus.POSITIVE
        debtRatio <= DEBT_RATIO_NEUTRAL_THRESHOLD -> AuditIndicatorStatus.NEUTRAL
        else -> AuditIndicatorStatus.NEGATIVE
    }

    fun getDebtRatioScore(
        debtRatio: Double,
        totalAssets: Double = Double.NaN,
        liabilities: Double = Double.NaN
    ): Int = when {
        debtRatio.isInfinite() -> 0
        debtRatio <= DEBT_RATIO_TIER_EXCELLENT -> 10
        debtRatio <= DEBT_RATIO_TIER_VERY_GOOD -> 9
        isDebtRatioPositive(debtRatio, totalAssets, liabilities) -> 8
        debtRatio <= DEBT_RATIO_TIER_MODERATE -> 7
        debtRatio <= DEBT_RATIO_NEUTRAL_THRESHOLD -> 6
        debtRatio <= DEBT_RATIO_TIER_HIGH -> 4
        debtRatio <= DEBT_RATIO_TIER_CRITICAL -> 2
        else -> 0
    }

    private fun isDebtRatioPositive(debtRatio: Double, totalAssets: Double, liabilities: Double): Boolean {
        val threshold = DEBT_RATIO_POSITIVE_THRESHOLD
        // Уточняем только результат деления исходных сумм около границы 30%.
        if (abs(debtRatio - threshold) <= 2 * Math.ulp(threshold) &&
            totalAssets.isFinite() && totalAssets > 0.0 && liabilities.isFinite() &&
            liabilities / totalAssets == debtRatio
        ) {
            return compareAssetShare(liabilities, totalAssets, threshold) <= 0
        }
        return debtRatio <= threshold
    }

    // =========================================================================
    // 6. Чистый капитал (Net Worth)
    // > 0 и не менее 70% активов (либо активы == 0): позитивный
    // == 0 или положительный, но менее 70% активов: нейтральный
    // < 0: негативный
    // =========================================================================

    const val NET_WORTH_POSITIVE_SHARE_THRESHOLD = 0.7
    const val NET_WORTH_SCORE_ZERO_THRESHOLD = 0.0
    const val NET_WORTH_SCORE_SHARE_MODERATE = 0.55
    const val NET_WORTH_SCORE_SHARE_VERY_GOOD = 0.85
    const val NET_WORTH_SCORE_SHARE_EXCELLENT = 0.95

    /** Положительный статус от 70% активов соответствует долгу не выше 30%. */
    fun getNetWorthStatus(netWorth: Double, totalAssets: Double): AuditIndicatorStatus = when {
        netWorth < 0.0 -> AuditIndicatorStatus.NEGATIVE
        netWorth == 0.0 -> AuditIndicatorStatus.NEUTRAL
        netWorth > 0.0 && (totalAssets == 0.0 || hasNetWorthShareAtLeast(netWorth, totalAssets, NET_WORTH_POSITIVE_SHARE_THRESHOLD)) ->
            AuditIndicatorStatus.POSITIVE
        else -> AuditIndicatorStatus.NEUTRAL
    }

    /**
     * Балл чистого капитала:
     * < 0 — 0, == 0 — 5, положительный — по доле в активах:
     * < 0.55 — 6, [0.55, 0.70) — 7, [0.70, 0.85) — 8, [0.85, 0.95) — 9, >= 0.95 — 10.
     * Положительный капитал при неположительных или неконечных активах не оценивается.
     */
    fun getNetWorthScore(netWorth: Double, totalAssets: Double): Int? {
        if (!netWorth.isFinite()) return null
        if (netWorth < NET_WORTH_SCORE_ZERO_THRESHOLD) return 0
        if (netWorth == NET_WORTH_SCORE_ZERO_THRESHOLD) return 5
        if (!totalAssets.isFinite() || totalAssets <= 0.0) return null
        return when {
            hasNetWorthShareAtLeast(netWorth, totalAssets, NET_WORTH_SCORE_SHARE_EXCELLENT) -> 10
            hasNetWorthShareAtLeast(netWorth, totalAssets, NET_WORTH_SCORE_SHARE_VERY_GOOD) -> 9
            hasNetWorthShareAtLeast(netWorth, totalAssets, NET_WORTH_POSITIVE_SHARE_THRESHOLD) -> 8
            hasNetWorthShareAtLeast(netWorth, totalAssets, NET_WORTH_SCORE_SHARE_MODERATE) -> 7
            else -> 6
        }
    }

    private fun hasNetWorthShareAtLeast(netWorth: Double, totalAssets: Double, threshold: Double): Boolean =
        if (netWorth.isFinite() && totalAssets.isFinite() && totalAssets > 0.0) {
            compareAssetShare(netWorth, totalAssets, threshold) >= 0
        } else {
            netWorth / totalAssets >= threshold
        }

    // Сравниваем денежные суммы напрямую, чтобы деление Double не смещало пороги.
    private fun compareAssetShare(amount: Double, totalAssets: Double, threshold: Double): Int =
        BigDecimal.valueOf(amount).compareTo(BigDecimal.valueOf(totalAssets).multiply(BigDecimal.valueOf(threshold)))

    // =========================================================================
    // 7. Бенчмарк Fidelity (Fidelity Ratio)
    // >= 1.0 (>= 100% от цели): позитивный
    // 0.7 .. < 1.0 (70%..99% от цели): нейтральный
    // < 0.7 (< 70% от цели): негативный
    // =========================================================================

    const val FIDELITY_POSITIVE_THRESHOLD = 1.0
    const val FIDELITY_NEUTRAL_THRESHOLD = 0.7

    const val FIDELITY_SCORE_ZERO_THRESHOLD = 0.0
    const val FIDELITY_SCORE_TIER_MINIMAL = 0.2
    const val FIDELITY_SCORE_TIER_LOW = 0.4
    const val FIDELITY_SCORE_TIER_NEAR_TARGET = 0.8
    const val FIDELITY_SCORE_TIER_ALMOST_TARGET = 0.9
    const val FIDELITY_SCORE_TIER_ABOVE_TARGET = 1.2
    const val FIDELITY_SCORE_TIER_STRONG = 1.5

    fun fidelityCapital(liquid: Double, financial: Double, property: Double, liabilities: Double): Double {
        return liquid + financial - maxOf(0.0, liabilities - property)
    }

    /**
     * Вызывать только при CalculatedMetrics.isFidelityAvailable == true.
     * При target <= 0 ориентир недоступен; возвращается 0.0, а не достижение цели.
     */
    fun calculateFidelityRatio(capital: Double, target: Double): Double {
        return if (target > 0.0) {
            capital / target
        } else {
            0.0
        }
    }

    fun calculateFidelityPercent(capital: Double, target: Double): Double {
        return calculateFidelityRatio(capital, target) * 100.0
    }

    fun getFidelityStatus(ratio: Double): AuditIndicatorStatus = when {
        ratio >= FIDELITY_POSITIVE_THRESHOLD -> AuditIndicatorStatus.POSITIVE
        ratio >= FIDELITY_NEUTRAL_THRESHOLD -> AuditIndicatorStatus.NEUTRAL
        else -> AuditIndicatorStatus.NEGATIVE
    }

    /**
     * Вызывать только при CalculatedMetrics.isFidelityAvailable == true.
     * При target <= 0 ориентир недоступен; возвращается NEUTRAL независимо от капитала.
     */
    fun getFidelityStatus(capital: Double, target: Double): AuditIndicatorStatus {
        if (target <= 0.0) {
            return AuditIndicatorStatus.NEUTRAL
        }
        val ratio = capital / target
        return getFidelityStatus(ratio)
    }

    /**
     * Балл Fidelity по точному отношению капитала к ориентиру:
     * <= 0 — 0; (0, 0.2) — 2; [0.2, 0.4) — 3; [0.4, 0.7) — 4; [0.7, 0.8) — 5;
     * [0.8, 0.9) — 6; [0.9, 1.0) — 7; [1.0, 1.2) — 8; [1.2, 1.5) — 9; >= 1.5 — 10.
     * Используются значения ratio, а не проценты и не округлённый отображаемый текст.
     */
    fun getFidelityScore(ratio: Double): Int? {
        if (!ratio.isFinite()) return null
        return when {
            ratio <= FIDELITY_SCORE_ZERO_THRESHOLD -> 0
            ratio < FIDELITY_SCORE_TIER_MINIMAL -> 2
            ratio < FIDELITY_SCORE_TIER_LOW -> 3
            ratio < FIDELITY_NEUTRAL_THRESHOLD -> 4
            ratio < FIDELITY_SCORE_TIER_NEAR_TARGET -> 5
            ratio < FIDELITY_SCORE_TIER_ALMOST_TARGET -> 6
            ratio < FIDELITY_POSITIVE_THRESHOLD -> 7
            ratio < FIDELITY_SCORE_TIER_ABOVE_TARGET -> 8
            ratio < FIDELITY_SCORE_TIER_STRONG -> 9
            else -> 10
        }
    }

    /**
     * Балл Fidelity доступен только при валидном возрасте и положительном ориентире.
     * При target <= 0 ориентир недоступен; возвращается null, а не достижение цели.
     */
    fun getFidelityScore(capital: Double, target: Double, isAgeValid: Boolean): Int? {
        if (!isAgeValid) return null
        if (!capital.isFinite() || !target.isFinite() || target <= 0.0) return null
        return getFidelityScore(calculateFidelityRatio(capital, target))
    }

    // =========================================================================
    // 8. Коэффициент финансовой свободы (КФС / CFS)
    // Расчет: Чистые активы / Годовые расходы
    // Единые интервалы (нижняя граница включительно, верхняя нет):
    // < 0: долги (балл 0, негативный)
    // [0, 0.5): минимальная подушка (балл 2, негативный)
    // [0.5, 2): начало формирования капитала (балл 4, негативный)
    // [2, 5): долгосрочные инвестиции (балл 6, нейтральный)
    // [5, 15): доходы от капитала (балл 8, позитивный)
    // [15, 30): финансовая стабильность (балл 9, позитивный)
    // 30+: финансовая независимость (балл 10, позитивный)
    // =========================================================================

    const val CFS_THRESHOLD_DEBT = 0.0
    const val CFS_THRESHOLD_BUFFER = 0.5
    const val CFS_NEUTRAL_THRESHOLD = 2.0
    const val CFS_POSITIVE_THRESHOLD = 5.0
    const val CFS_THRESHOLD_STABILITY = 15.0
    const val CFS_THRESHOLD_INDEPENDENCE = 30.0

    const val MIN_ASSESSMENT_COVERAGE_PERCENT = 75

    /**
     * Предел итогового балла при отрицательном чистом капитале или долгах без активов.
     */
    const val ASSESSMENT_SCORE_CAP = 6.0

    fun calculateCfs(netWorth: Double, annualExpenses: Double): Double {
        return when {
            annualExpenses > 0.0 -> netWorth / annualExpenses
            annualExpenses == 0.0 && netWorth > 0.0 -> CFS_THRESHOLD_INDEPENDENCE
            annualExpenses == 0.0 && netWorth < 0.0 -> CFS_THRESHOLD_DEBT - 1.0
            else -> 0.0
        }
    }

    fun getCfsStatus(cfs: Double): AuditIndicatorStatus = when {
        cfs >= CFS_POSITIVE_THRESHOLD -> AuditIndicatorStatus.POSITIVE
        cfs >= CFS_NEUTRAL_THRESHOLD -> AuditIndicatorStatus.NEUTRAL
        else -> AuditIndicatorStatus.NEGATIVE
    }

    fun getCfsScore(cfs: Double): Int = when {
        cfs < CFS_THRESHOLD_DEBT -> 0
        cfs < CFS_THRESHOLD_BUFFER -> 2
        cfs < CFS_NEUTRAL_THRESHOLD -> 4
        cfs < CFS_POSITIVE_THRESHOLD -> 6
        cfs < CFS_THRESHOLD_STABILITY -> 8
        cfs < CFS_THRESHOLD_INDEPENDENCE -> 9
        else -> 10
    }

    fun getCfsStageDescription(cfs: Double, lang: AppLanguage): String {
        val strings = com.example.util.localization.getAppStrings(lang)
        val threshold = strings::formatThreshold
        return when {
            cfs < CFS_THRESHOLD_DEBT -> strings.cfsStageDebt(threshold(CFS_THRESHOLD_DEBT))
            cfs < CFS_THRESHOLD_BUFFER -> strings.cfsStageBuffer(threshold(CFS_THRESHOLD_DEBT), threshold(CFS_THRESHOLD_BUFFER))
            cfs < CFS_NEUTRAL_THRESHOLD -> strings.cfsStageCapital(threshold(CFS_THRESHOLD_BUFFER), threshold(CFS_NEUTRAL_THRESHOLD))
            cfs < CFS_POSITIVE_THRESHOLD -> strings.cfsStageInvesting(threshold(CFS_NEUTRAL_THRESHOLD), threshold(CFS_POSITIVE_THRESHOLD))
            cfs < CFS_THRESHOLD_STABILITY -> strings.cfsStageReturns(threshold(CFS_POSITIVE_THRESHOLD), threshold(CFS_THRESHOLD_STABILITY))
            cfs < CFS_THRESHOLD_INDEPENDENCE -> strings.cfsStageStability(threshold(CFS_THRESHOLD_STABILITY), threshold(CFS_THRESHOLD_INDEPENDENCE))
            else -> strings.cfsStageIndependence(threshold(CFS_THRESHOLD_INDEPENDENCE))
        }
    }

    // =========================================================================
    // 9. Реальная доходность капитала (Real Return Percent)
    // > 0%: позитивный
    // == 0%: нейтральный
    // < 0%: негативный
    // =========================================================================

    fun getRealReturnStatus(realReturnPercent: Double): AuditIndicatorStatus = when {
        realReturnPercent > 0.0 -> AuditIndicatorStatus.POSITIVE
        realReturnPercent == 0.0 -> AuditIndicatorStatus.NEUTRAL
        else -> AuditIndicatorStatus.NEGATIVE
    }

    const val REAL_RETURN_SCORE_CRITICAL_THRESHOLD = -5.0
    const val REAL_RETURN_SCORE_NEGATIVE_THRESHOLD = -2.0
    const val REAL_RETURN_SCORE_ZERO_THRESHOLD = 0.0
    const val REAL_RETURN_SCORE_POSITIVE_THRESHOLD = 2.0
    const val REAL_RETURN_SCORE_HIGH_THRESHOLD = 4.0

    /**
     * Условный балл реальной доходности (в процентах, не в долях):
     * < -5 — 0; [-5, -2) — 2; [-2, 0) — 4; == 0 — 6; (0, 2) — 8; [2, 4) — 9; >= 4 — 10.
     * Это параметр прогноза; балл не входит в итоговую оценку.
     */
    fun getRealReturnScore(realReturnPercent: Double): Int? {
        if (!realReturnPercent.isFinite()) return null
        return when {
            realReturnPercent < REAL_RETURN_SCORE_CRITICAL_THRESHOLD -> 0
            realReturnPercent < REAL_RETURN_SCORE_NEGATIVE_THRESHOLD -> 2
            realReturnPercent < REAL_RETURN_SCORE_ZERO_THRESHOLD -> 4
            realReturnPercent == REAL_RETURN_SCORE_ZERO_THRESHOLD -> 6
            realReturnPercent < REAL_RETURN_SCORE_POSITIVE_THRESHOLD -> 8
            realReturnPercent < REAL_RETURN_SCORE_HIGH_THRESHOLD -> 9
            else -> 10
        }
    }

    // =========================================================================
    // 10. Общий суммирующий балл (Total Score)
    // >= 7.0: позитивный
    // 3.5 .. < 7.0: нейтральный
    // < 3.5: негативный
    // =========================================================================

    const val TOTAL_SCORE_EXCELLENT_MIN = 8.5
    const val TOTAL_SCORE_GREEN_MIN = 7.0
    const val TOTAL_SCORE_YELLOW_MIN = 3.5

    fun getTotalScoreStatus(totalScore: Double): AuditIndicatorStatus = when {
        totalScore >= TOTAL_SCORE_GREEN_MIN -> AuditIndicatorStatus.POSITIVE
        totalScore >= TOTAL_SCORE_YELLOW_MIN -> AuditIndicatorStatus.NEUTRAL
        else -> AuditIndicatorStatus.NEGATIVE
    }

    const val COMPONENT_SCORE_POSITIVE_THRESHOLD = 8
    const val COMPONENT_SCORE_NEUTRAL_THRESHOLD = 5

    fun getComponentScoreStatus(score: Int): AuditIndicatorStatus = when {
        score >= COMPONENT_SCORE_POSITIVE_THRESHOLD -> AuditIndicatorStatus.POSITIVE
        score >= COMPONENT_SCORE_NEUTRAL_THRESHOLD -> AuditIndicatorStatus.NEUTRAL
        else -> AuditIndicatorStatus.NEGATIVE
    }

    /** Уменьшение срока FIRE позитивно; нулевая или недоступная разница нейтральна. */
    fun getFireTimeChangeStatus(yearsChange: Double?): AuditIndicatorStatus = when {
        yearsChange == null || !yearsChange.isFinite() -> AuditIndicatorStatus.NEUTRAL
        yearsChange < 0.0 -> AuditIndicatorStatus.POSITIVE
        yearsChange > 0.0 -> AuditIndicatorStatus.NEGATIVE
        else -> AuditIndicatorStatus.NEUTRAL
    }
}
