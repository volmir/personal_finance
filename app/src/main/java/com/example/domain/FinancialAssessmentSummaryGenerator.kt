package com.example.domain

import com.example.data.model.CalculatedMetrics
import com.example.data.model.FinancialInputData
import com.example.domain.model.FinancialAssessmentGroup
import com.example.domain.model.FinancialAssessmentId
import com.example.domain.model.FinancialAssessmentResult
import com.example.util.localization.AppLanguage
import com.example.util.localization.AppStrings
import com.example.util.localization.getAppStrings

/**
 * Факты, не входящие в индивидуальные баллы, но нужные краткому итогу:
 * знак денежного потока и денежные суммы для проверки отрицательного капитала.
 * Суммы сравниваются с нулём в точности валюты через
 * [FinancialAssessmentAggregationInput], без сырого равенства Double.
 */
data class FinancialAssessmentSummaryFacts(
    val cashFlow: Double,
    val aggregation: FinancialAssessmentAggregationInput
) {
    companion object {
        fun from(input: FinancialAssessmentInput): FinancialAssessmentSummaryFacts =
            FinancialAssessmentSummaryFacts(
                cashFlow = input.cashFlow,
                aggregation = FinancialAssessmentAggregationInput.from(input)
            )

        fun from(
            source: FinancialInputData,
            metrics: CalculatedMetrics
        ): FinancialAssessmentSummaryFacts = from(FinancialAssessmentInput.from(source, metrics))
    }
}

enum class FinancialAssessmentSummaryRole {
    STRENGTH,
    RISK
}

/** Один локализованный факт краткого итога со стабильным ID показателя. */
data class FinancialAssessmentSummaryFactor(
    val id: FinancialAssessmentId,
    val role: FinancialAssessmentSummaryRole,
    val text: String
)

/**
 * Детерминированный краткий итог: статус, до двух сильных сторон, до двух рисков
 * и короткие оговорки. Один источник для UI и текстовых экспортов; баллы, веса
 * и числовое покрытие сюда не входят.
 */
data class FinancialAssessmentSummary(
    val isAvailable: Boolean,
    val isIncomplete: Boolean,
    val statusText: String,
    val strengths: List<FinancialAssessmentSummaryFactor>,
    val risks: List<FinancialAssessmentSummaryFactor>,
    val strengthsText: String?,
    val risksText: String?,
    val notes: List<String>
) {
    /** Предложения в порядке чтения; пустые части опущены. */
    val sentences: List<String>
        get() = buildList {
            add(statusText)
            strengthsText?.let(::add)
            risksText?.let(::add)
            addAll(notes)
        }

    val text: String
        get() = sentences.joinToString(" ")
}

/**
 * Собирает краткий итог из уже рассчитанной комплексной оценки и фактов.
 *
 * Правила закреплены в docs/financial-assessment-methodology.md (FA-05):
 * - статус берётся только по округлённому общему баллу; при недоступном итоге
 *   сильные стороны и риски не генерируются;
 * - кандидаты — только доступные взвешенные показатели, кроме real_return;
 *   сильная сторона — балл >= 8, риск — балл <= 4, нейтральные 5..7 не являются риском;
 * - одна группа даёт не более одного кандидата в каждой роли; сортировка
 *   сильных сторон по weight*score, рисков по weight*(10-score), при равенстве —
 *   по порядку ID. Поэтому при равных баллах safety_months и savings_rate
 *   (больший вес) предпочтительнее emergency_fund и cash_flow, и один и тот же
 *   бюджетный факт не повторяется;
 * - отрицательный чистый капитал (включая сработавший cap) и дефицит бюджета
 *   добавляются принудительно; отрицательный капитал идёт первым. Дефицит
 *   представлен CASH_FLOW, нулевой поток — бюджетным показателем с большим весом;
 * - риск CFS, означающий тот же недостаток капитала, что и отрицательный
 *   чистый капитал, не дублируется;
 * - недоступные показатели не считаются негативными; пенсионный статус
 *   по возрасту или FIRE не определяется.
 *
 * Генератор не использует Compose, сеть, ИИ, случайность и разбор уже
 * локализованных текстов аудита.
 */
object FinancialAssessmentSummaryGenerator {

    private const val MAX_FACTORS_PER_ROLE = 2

    private enum class Meaning {
        BUDGET,
        RESERVE,
        DEBT_LOAD,
        CAPITAL_SHORTFALL,
        AGE_BENCHMARK
    }

    private data class Candidate(
        val id: FinancialAssessmentId,
        val role: FinancialAssessmentSummaryRole,
        val text: String,
        val rank: Double,
        val meaning: Meaning?
    )

    private val candidateOrder =
        compareByDescending<Candidate> { it.rank }.thenBy { it.id.ordinal }

    /** Удобная точка входа для UI и экспортов: факты берутся из исходных данных и метрик. */
    fun generate(
        result: FinancialAssessmentResult,
        source: FinancialInputData,
        metrics: CalculatedMetrics,
        lang: AppLanguage
    ): FinancialAssessmentSummary = generate(
        result = result,
        facts = FinancialAssessmentSummaryFacts.from(source, metrics),
        lang = lang
    )

    fun generate(
        result: FinancialAssessmentResult,
        facts: FinancialAssessmentSummaryFacts,
        lang: AppLanguage
    ): FinancialAssessmentSummary {
        val strings = getAppStrings(lang)
        val statusText = statusText(result.totalScore, strings)

        if (result.totalScore == null) {
            return FinancialAssessmentSummary(
                isAvailable = false,
                isIncomplete = result.isIncomplete,
                statusText = statusText,
                strengths = emptyList(),
                risks = emptyList(),
                strengthsText = null,
                risksText = null,
                notes = emptyList()
            )
        }

        val strengths = selectStrengths(result, facts, strings)
        val risksResult = selectRisks(result, facts, strings)
        val risks = risksResult.factors

        val strengthsText = compose(
            strengths,
            strings.assessmentSummaryStrengthsOne,
            strings.assessmentSummaryStrengthsTwo
        )
        val risksText = if (risks.isEmpty()) {
            strings.assessmentSummaryNoCriticalDeviations
        } else {
            compose(
                risks,
                strings.assessmentSummaryRisksOne,
                strings.assessmentSummaryRisksTwo
            )
        }

        val notes = buildList {
            if (risksResult.deficitIncluded) {
                add(strings.assessmentSummaryNotePlannedDrawdown)
            }
            if (result.isIncomplete) {
                add(strings.assessmentSummaryNoteIncomplete)
            }
        }

        return FinancialAssessmentSummary(
            isAvailable = true,
            isIncomplete = result.isIncomplete,
            statusText = statusText,
            strengths = strengths.map { it.toFactor() },
            risks = risks.map { it.toFactor() },
            strengthsText = strengthsText,
            risksText = risksText,
            notes = notes
        )
    }

    private fun statusText(totalScore: Double?, strings: AppStrings): String = when {
        totalScore == null -> strings.assessmentSummaryStatusUnavailable
        totalScore < FinancialMetricEvaluator.TOTAL_SCORE_YELLOW_MIN ->
            strings.assessmentSummaryStatusAttention
        totalScore < FinancialMetricEvaluator.TOTAL_SCORE_GREEN_MIN ->
            strings.assessmentSummaryStatusModerate
        totalScore < FinancialMetricEvaluator.TOTAL_SCORE_EXCELLENT_MIN ->
            strings.assessmentSummaryStatusGood
        else -> strings.assessmentSummaryStatusExcellent
    }

    private fun selectStrengths(
        result: FinancialAssessmentResult,
        facts: FinancialAssessmentSummaryFacts,
        strings: AppStrings
    ): List<Candidate> {
        val aggregation = facts.aggregation
        val positiveBudget = facts.cashFlow.isFinite() && aggregation.isPositiveAmount(facts.cashFlow)
        val debtStrengthText = if (aggregation.isZeroAmount(aggregation.liabilities)) {
            strings.assessmentSummaryStrengthDebtRatioNoDebt
        } else {
            strings.assessmentSummaryStrengthDebtRatioLow
        }

        val candidates = buildList {
            if (positiveBudget) {
                strengthCandidate(result, FinancialAssessmentId.CASH_FLOW, strings.assessmentSummaryStrengthCashFlow, Meaning.BUDGET)?.let(::add)
                strengthCandidate(result, FinancialAssessmentId.SAVINGS_RATE, strings.assessmentSummaryStrengthSavingsRate, Meaning.BUDGET)?.let(::add)
            }
            strengthCandidate(result, FinancialAssessmentId.EMERGENCY_FUND, strings.assessmentSummaryStrengthEmergencyFund, Meaning.RESERVE)?.let(::add)
            strengthCandidate(result, FinancialAssessmentId.SAFETY_MONTHS, strings.assessmentSummaryStrengthSafetyMonths, Meaning.RESERVE)?.let(::add)
            strengthCandidate(result, FinancialAssessmentId.DEBT_RATIO, debtStrengthText, Meaning.DEBT_LOAD)?.let(::add)
            strengthCandidate(
                result, FinancialAssessmentId.NET_WORTH,
                strings.assessmentSummaryStrengthNetWorth(
                    strings.formatThreshold(FinancialMetricEvaluator.NET_WORTH_POSITIVE_SHARE_THRESHOLD * 100)
                ),
                Meaning.CAPITAL_SHORTFALL
            )?.let(::add)
            strengthCandidate(result, FinancialAssessmentId.FIDELITY, strings.assessmentSummaryStrengthFidelity, Meaning.AGE_BENCHMARK)?.let(::add)
            strengthCandidate(result, FinancialAssessmentId.CFS, strings.assessmentSummaryStrengthCfs, Meaning.CAPITAL_SHORTFALL)?.let(::add)
        }

        return select(candidates)
    }

    private fun strengthCandidate(
        result: FinancialAssessmentResult,
        id: FinancialAssessmentId,
        text: String,
        meaning: Meaning
    ): Candidate? {
        val score = result.components.scoreOf(id) ?: return null
        if (score < FinancialMetricEvaluator.COMPONENT_SCORE_POSITIVE_THRESHOLD) return null
        return Candidate(
            id = id,
            role = FinancialAssessmentSummaryRole.STRENGTH,
            text = text,
            rank = id.weightPercent * score.toDouble(),
            meaning = meaning
        )
    }

    private data class RisksSelection(
        val factors: List<Candidate>,
        val deficitIncluded: Boolean
    )

    private fun selectRisks(
        result: FinancialAssessmentResult,
        facts: FinancialAssessmentSummaryFacts,
        strings: AppStrings
    ): RisksSelection {
        val aggregation = facts.aggregation
        val negativeNetWorth = aggregation.isNegativeAmount(aggregation.netWorth)
        val liabilitiesWithoutAssets =
            aggregation.isZeroAmount(aggregation.totalAssets) &&
                aggregation.isPositiveAmount(aggregation.liabilities)
        val insolvent = negativeNetWorth || liabilitiesWithoutAssets || result.capReasons.isNotEmpty()
        val deficit = facts.cashFlow.isFinite() && aggregation.isNegativeAmount(facts.cashFlow)

        val selected = mutableListOf<Candidate>()
        val usedGroups = mutableSetOf<FinancialAssessmentGroup>()
        val usedMeanings = mutableSetOf<Meaning>()

        fun tryAdd(candidate: Candidate): Boolean {
            val group = candidate.id.group ?: return false
            if (group in usedGroups) return false
            val meaning = candidate.meaning
            if (meaning != null && meaning in usedMeanings) return false
            selected += candidate
            usedGroups += group
            if (meaning != null) usedMeanings += meaning
            return true
        }

        if (insolvent) {
            tryAdd(
                Candidate(
                    id = FinancialAssessmentId.NET_WORTH,
                    role = FinancialAssessmentSummaryRole.RISK,
                    text = strings.assessmentSummaryRiskNegativeNetWorth,
                    rank = 0.0,
                    meaning = Meaning.CAPITAL_SHORTFALL
                )
            )
        }

        var deficitIncluded = false
        if (deficit) {
            deficitIncluded = tryAdd(
                Candidate(
                    id = FinancialAssessmentId.CASH_FLOW,
                    role = FinancialAssessmentSummaryRole.RISK,
                    text = strings.assessmentSummaryRiskBudgetDeficit,
                    rank = 0.0,
                    meaning = Meaning.BUDGET
                )
            )
        }

        val budgetRiskText = when {
            deficit -> strings.assessmentSummaryRiskBudgetDeficit
            facts.cashFlow.isFinite() && aggregation.isZeroAmount(facts.cashFlow) ->
                strings.assessmentSummaryRiskBudgetNoSurplus
            else -> null
        }
        val candidates = buildList {
            if (budgetRiskText != null) {
                riskCandidate(result, FinancialAssessmentId.CASH_FLOW, budgetRiskText, Meaning.BUDGET)?.let(::add)
                riskCandidate(result, FinancialAssessmentId.SAVINGS_RATE, budgetRiskText, Meaning.BUDGET)?.let(::add)
            }
            riskCandidate(result, FinancialAssessmentId.EMERGENCY_FUND, strings.assessmentSummaryRiskEmergencyFund, Meaning.RESERVE)?.let(::add)
            riskCandidate(result, FinancialAssessmentId.SAFETY_MONTHS, strings.assessmentSummaryRiskSafetyMonths, Meaning.RESERVE)?.let(::add)
            riskCandidate(result, FinancialAssessmentId.DEBT_RATIO, strings.assessmentSummaryRiskDebtRatio, Meaning.DEBT_LOAD)?.let(::add)
            riskCandidate(result, FinancialAssessmentId.FIDELITY, strings.assessmentSummaryRiskFidelity, Meaning.AGE_BENCHMARK)?.let(::add)
            riskCandidate(result, FinancialAssessmentId.CFS, strings.assessmentSummaryRiskCfs, Meaning.CAPITAL_SHORTFALL)?.let(::add)
        }

        for (candidate in candidates.sortedWith(candidateOrder)) {
            if (selected.size >= MAX_FACTORS_PER_ROLE) break
            tryAdd(candidate)
        }

        return RisksSelection(selected, deficitIncluded)
    }

    private fun riskCandidate(
        result: FinancialAssessmentResult,
        id: FinancialAssessmentId,
        text: String,
        meaning: Meaning
    ): Candidate? {
        val score = result.components.scoreOf(id) ?: return null
        if (score >= FinancialMetricEvaluator.COMPONENT_SCORE_NEUTRAL_THRESHOLD) return null
        return Candidate(
            id = id,
            role = FinancialAssessmentSummaryRole.RISK,
            text = text,
            rank = id.weightPercent * (10 - score).toDouble(),
            meaning = meaning
        )
    }

    private fun select(candidates: List<Candidate>): List<Candidate> {
        val selected = mutableListOf<Candidate>()
        val usedGroups = mutableSetOf<FinancialAssessmentGroup>()
        for (candidate in candidates.sortedWith(candidateOrder)) {
            if (selected.size >= MAX_FACTORS_PER_ROLE) break
            val group = candidate.id.group ?: continue
            if (group in usedGroups) continue
            selected += candidate
            usedGroups += group
        }
        return selected
    }

    private fun compose(
        factors: List<Candidate>,
        one: (String) -> String,
        two: (String, String) -> String
    ): String? = when (factors.size) {
        0 -> null
        1 -> one(factors[0].text)
        else -> two(factors[0].text, factors[1].text)
    }

    private fun Candidate.toFactor(): FinancialAssessmentSummaryFactor =
        FinancialAssessmentSummaryFactor(id = id, role = role, text = text)
}
