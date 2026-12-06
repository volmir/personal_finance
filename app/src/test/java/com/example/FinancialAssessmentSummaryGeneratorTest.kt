package com.example

import com.example.domain.FinancialAssessmentAggregationInput
import com.example.domain.FinancialAssessmentSummaryFacts
import com.example.domain.FinancialAssessmentSummaryGenerator
import com.example.domain.FinancialAssessmentSummaryRole
import com.example.domain.model.FinancialAssessmentCapReason
import com.example.domain.model.FinancialAssessmentComponents
import com.example.domain.model.FinancialAssessmentGroup
import com.example.domain.model.FinancialAssessmentGroupScore
import com.example.domain.model.FinancialAssessmentId
import com.example.domain.model.FinancialAssessmentResult
import com.example.domain.model.FinancialAssessmentUnavailableReason
import com.example.util.localization.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * FA-05: детерминированный краткий итог. Проверяются смысл через ID и группы,
 * реальные локализованные фразы всех шести языков, приоритеты, отсутствие
 * дублей и ложных советов, а не только непустота строк.
 */
class FinancialAssessmentSummaryGeneratorTest {

    private fun components(
        cashFlow: Int? = 5,
        savingsRate: Int? = 5,
        emergencyFund: Int? = 5,
        safetyMonths: Int? = 5,
        debtRatio: Int? = 5,
        netWorth: Int? = 5,
        fidelity: Int? = 5,
        cfs: Int? = 5,
        realReturn: Int? = 6
    ): FinancialAssessmentComponents = FinancialAssessmentComponents.of(
        mapOf(
            FinancialAssessmentId.CASH_FLOW to cashFlow,
            FinancialAssessmentId.SAVINGS_RATE to savingsRate,
            FinancialAssessmentId.EMERGENCY_FUND to emergencyFund,
            FinancialAssessmentId.SAFETY_MONTHS to safetyMonths,
            FinancialAssessmentId.DEBT_RATIO to debtRatio,
            FinancialAssessmentId.NET_WORTH to netWorth,
            FinancialAssessmentId.FIDELITY to fidelity,
            FinancialAssessmentId.CFS to cfs,
            FinancialAssessmentId.REAL_RETURN to realReturn
        )
    )

    private fun result(
        components: FinancialAssessmentComponents = components(),
        totalScore: Double? = 6.0,
        coveragePercent: Int = 100,
        capReasons: Set<FinancialAssessmentCapReason> = emptySet(),
        unavailableReason: FinancialAssessmentUnavailableReason? = null
    ): FinancialAssessmentResult = FinancialAssessmentResult(
        components = components,
        groups = FinancialAssessmentGroup.values().map { FinancialAssessmentGroupScore(it, 5.0) },
        rawScore = totalScore,
        totalScore = totalScore,
        coveragePercent = coveragePercent,
        capReasons = capReasons,
        unavailableReason = unavailableReason
    )

    private fun facts(
        cashFlow: Double = 1_000.0,
        netWorth: Double = 100_000.0,
        totalAssets: Double = 200_000.0,
        liabilities: Double = 100_000.0,
        monthlyIncome: Double = 6_000.0,
        monthlyExpenses: Double = 5_000.0,
        currencyFractionDigits: Int = 2
    ): FinancialAssessmentSummaryFacts = FinancialAssessmentSummaryFacts(
        cashFlow = cashFlow,
        aggregation = FinancialAssessmentAggregationInput(
            netWorth = netWorth,
            totalAssets = totalAssets,
            liabilities = liabilities,
            monthlyIncome = monthlyIncome,
            monthlyExpenses = monthlyExpenses,
            currencyFractionDigits = currencyFractionDigits
        )
    )

    private fun summary(
        result: FinancialAssessmentResult,
        facts: FinancialAssessmentSummaryFacts = facts(),
        lang: AppLanguage = AppLanguage.RU
    ) = FinancialAssessmentSummaryGenerator.generate(result, facts, lang)

    @Test
    fun `status text follows rounded total score boundaries`() {
        val cases = listOf(
            3.4 to "Финансовое состояние требует внимания.",
            3.5 to "Умеренная финансовая устойчивость.",
            6.9 to "Умеренная финансовая устойчивость.",
            7.0 to "Хорошее финансовое состояние.",
            8.4 to "Хорошее финансовое состояние.",
            8.5 to "Отличная финансовая устойчивость по оценённым показателям."
        )

        for ((score, expected) in cases) {
            val generated = summary(result(totalScore = score))
            assertEquals("score=$score", expected, generated.statusText)
        }
    }

    @Test
    fun `unavailable assessment has only neutral status and no factors`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = null,
                    savingsRate = null,
                    emergencyFund = null,
                    safetyMonths = null,
                    debtRatio = null,
                    netWorth = null,
                    fidelity = null,
                    cfs = null
                ),
                totalScore = null,
                coveragePercent = 0,
                unavailableReason = FinancialAssessmentUnavailableReason.NO_AVAILABLE_GROUPS
            )
        )

        assertFalse(generated.isAvailable)
        assertEquals("Недостаточно данных для комплексной оценки.", generated.statusText)
        assertTrue(generated.strengths.isEmpty())
        assertTrue(generated.risks.isEmpty())
        assertNull(generated.strengthsText)
        assertNull(generated.risksText)
        assertTrue(generated.notes.isEmpty())
        assertEquals("Недостаточно данных для комплексной оценки.", generated.text)
    }

    @Test
    fun `all zero input never produces strengths or risks`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = null,
                    savingsRate = null,
                    emergencyFund = null,
                    safetyMonths = null,
                    debtRatio = 10,
                    netWorth = 5,
                    fidelity = null,
                    cfs = null
                ),
                totalScore = null,
                coveragePercent = 15,
                unavailableReason = FinancialAssessmentUnavailableReason.ALL_ZERO_INPUT
            ),
            facts = facts(
                cashFlow = 0.0,
                netWorth = 0.0,
                totalAssets = 0.0,
                liabilities = 0.0,
                monthlyIncome = 0.0,
                monthlyExpenses = 0.0
            )
        )

        assertFalse(generated.isAvailable)
        assertTrue(generated.strengths.isEmpty())
        assertTrue(generated.risks.isEmpty())
        assertNull(generated.strengthsText)
        assertNull(generated.risksText)
        assertTrue(generated.notes.isEmpty())
        assertEquals("Недостаточно данных для комплексной оценки.", generated.text)
        assertFalse(generated.text.contains("задолженность отсутствует"))
        assertFalse(generated.text.contains("рекоменд", ignoreCase = true))
        assertFalse(generated.text.contains("риск", ignoreCase = true))
    }

    @Test
    fun `strengths and risks pick at most one candidate per group by weighted rank`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 9,
                    savingsRate = 9,
                    emergencyFund = 9,
                    safetyMonths = 9,
                    debtRatio = 3,
                    netWorth = 7,
                    fidelity = 3,
                    cfs = 7,
                    realReturn = 10
                ),
                totalScore = 6.0
            )
        )

        assertEquals(
            listOf(FinancialAssessmentId.SAVINGS_RATE, FinancialAssessmentId.SAFETY_MONTHS),
            generated.strengths.map { it.id }
        )
        assertEquals(
            listOf(FinancialAssessmentId.DEBT_RATIO, FinancialAssessmentId.FIDELITY),
            generated.risks.map { it.id }
        )
        assertEquals(
            generated.strengths.size,
            generated.strengths.mapNotNull { it.id.group }.distinct().size
        )
        assertEquals(
            generated.risks.size,
            generated.risks.mapNotNull { it.id.group }.distinct().size
        )
        assertFalse(generated.strengths.any { it.id == FinancialAssessmentId.CASH_FLOW })
        assertFalse(generated.strengths.any { it.id == FinancialAssessmentId.EMERGENCY_FUND })
        assertFalse(generated.risks.any { it.id == FinancialAssessmentId.REAL_RETURN })
        assertEquals(
            "Умеренная финансовая устойчивость. " +
                "Сильные стороны: норма сбережений находится на высоком уровне; " +
                "резервного фонда достаточно для покрытия расходов. " +
                "Риски: долговая нагрузка высокая относительно активов; " +
                "ликвидный и финансовый капитал ниже возрастного ориентира.",
            generated.text
        )
    }

    @Test
    fun `negative net worth is the first risk and suppresses the duplicate CFS risk`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 9,
                    savingsRate = 9,
                    emergencyFund = 9,
                    safetyMonths = 9,
                    debtRatio = 5,
                    netWorth = 0,
                    fidelity = 2,
                    cfs = 0
                ),
                totalScore = 6.0,
                capReasons = setOf(FinancialAssessmentCapReason.NEGATIVE_NET_WORTH)
            ),
            facts = facts(
                cashFlow = 1_000.0,
                netWorth = -10_000.0,
                totalAssets = 50_000.0,
                liabilities = 60_000.0
            )
        )

        assertEquals(FinancialAssessmentId.NET_WORTH, generated.risks.first().id)
        assertEquals(
            "обязательства превышают активы, чистый капитал отрицательный",
            generated.risks.first().text
        )
        assertEquals(
            listOf(FinancialAssessmentId.NET_WORTH, FinancialAssessmentId.FIDELITY),
            generated.risks.map { it.id }
        )
        assertFalse(generated.risks.any { it.id == FinancialAssessmentId.CFS })
    }

    @Test
    fun `liabilities without assets also forces the negative capital risk`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 9,
                    savingsRate = 9,
                    emergencyFund = 9,
                    safetyMonths = 9,
                    debtRatio = 5,
                    netWorth = 0,
                    fidelity = 9,
                    cfs = null
                ),
                totalScore = 6.0,
                capReasons = setOf(FinancialAssessmentCapReason.LIABILITIES_WITHOUT_ASSETS)
            ),
            facts = facts(
                cashFlow = 1_000.0,
                netWorth = -50_000.0,
                totalAssets = 0.0,
                liabilities = 50_000.0
            )
        )

        assertEquals(FinancialAssessmentId.NET_WORTH, generated.risks.first().id)
        assertEquals(
            "обязательства превышают активы, чистый капитал отрицательный",
            generated.risks.first().text
        )
    }

    @Test
    fun `budget deficit is mandatory and includes the planned drawdown caveat`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 0,
                    savingsRate = 0,
                    emergencyFund = 9,
                    safetyMonths = 9,
                    debtRatio = 9,
                    netWorth = 9,
                    fidelity = 9,
                    cfs = 9
                ),
                totalScore = 6.0
            ),
            facts = facts(
                cashFlow = -500.0,
                netWorth = 100_000.0,
                totalAssets = 200_000.0,
                liabilities = 100_000.0,
                monthlyIncome = 6_000.0,
                monthlyExpenses = 6_500.0
            )
        )

        assertEquals(1, generated.risks.size)
        assertEquals(FinancialAssessmentId.CASH_FLOW, generated.risks.first().id)
        assertEquals("расходы превышают указанный доход", generated.risks.first().text)
        assertEquals(
            listOf("Если накопления расходуются планово, дефицит не обязательно означает проблему."),
            generated.notes
        )
        assertTrue(generated.risksText!!.contains("расходы превышают указанный доход"))
        assertFalse(generated.risksText!!.contains("текущий бюджет не создаёт излишка"))
    }

    @Test
    fun `critical capital goes before the budget deficit when both are present`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 0,
                    savingsRate = 0,
                    emergencyFund = 9,
                    safetyMonths = 9,
                    debtRatio = 9,
                    netWorth = 0,
                    fidelity = 9,
                    cfs = 0
                ),
                totalScore = 6.0,
                capReasons = setOf(FinancialAssessmentCapReason.NEGATIVE_NET_WORTH)
            ),
            facts = facts(
                cashFlow = -500.0,
                netWorth = -10_000.0,
                totalAssets = 50_000.0,
                liabilities = 60_000.0,
                monthlyIncome = 6_000.0,
                monthlyExpenses = 6_500.0
            )
        )

        assertEquals(
            listOf(FinancialAssessmentId.NET_WORTH, FinancialAssessmentId.CASH_FLOW),
            generated.risks.map { it.id }
        )
        assertEquals("обязательства превышают активы, чистый капитал отрицательный", generated.risks[0].text)
        assertEquals("расходы превышают указанный доход", generated.risks[1].text)
        assertEquals(
            listOf("Если накопления расходуются планово, дефицит не обязательно означает проблему."),
            generated.notes
        )
    }

    @Test
    fun `zero cash flow uses the no-surplus wording without the deficit caveat`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 0,
                    savingsRate = 0,
                    emergencyFund = 9,
                    safetyMonths = 9,
                    debtRatio = 9,
                    netWorth = 9,
                    fidelity = 9,
                    cfs = 9
                ),
                totalScore = 6.0
            ),
            facts = facts(
                cashFlow = 0.0,
                netWorth = 100_000.0,
                totalAssets = 200_000.0,
                liabilities = 100_000.0,
                monthlyIncome = 6_000.0,
                monthlyExpenses = 6_000.0
            )
        )

        assertEquals(listOf(FinancialAssessmentId.SAVINGS_RATE), generated.risks.map { it.id })
        assertEquals("текущий бюджет не создаёт излишка", generated.risks.first().text)
        assertFalse(generated.text.contains("расходы превышают указанный доход"))
        assertTrue(generated.notes.isEmpty())
    }

    @Test
    fun `reserve risk prefers safety months over emergency fund at equal score`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 5,
                    savingsRate = 5,
                    emergencyFund = 2,
                    safetyMonths = 2,
                    debtRatio = 5,
                    netWorth = 5,
                    fidelity = 5,
                    cfs = 5
                ),
                totalScore = 6.0
            )
        )

        assertEquals(listOf(FinancialAssessmentId.SAFETY_MONTHS), generated.risks.map { it.id })
        assertEquals("запас месяцев расходов недостаточен", generated.risks.single().text)
        assertFalse(generated.risks.any { it.id == FinancialAssessmentId.EMERGENCY_FUND })
    }

    @Test
    fun `same total score can produce different strengths and risks`() {
        val capitalHeavy = summary(
            result(
                components = components(
                    cashFlow = 5,
                    savingsRate = 5,
                    emergencyFund = 5,
                    safetyMonths = 5,
                    debtRatio = 5,
                    netWorth = 5,
                    fidelity = 3,
                    cfs = 9
                ),
                totalScore = 6.0
            )
        )
        val fidelityHeavy = summary(
            result(
                components = components(
                    cashFlow = 5,
                    savingsRate = 5,
                    emergencyFund = 5,
                    safetyMonths = 5,
                    debtRatio = 5,
                    netWorth = 5,
                    fidelity = 9,
                    cfs = 3
                ),
                totalScore = 6.0
            )
        )

        assertEquals(listOf(FinancialAssessmentId.CFS), capitalHeavy.strengths.map { it.id })
        assertEquals(listOf(FinancialAssessmentId.FIDELITY), capitalHeavy.risks.map { it.id })
        assertEquals(listOf(FinancialAssessmentId.FIDELITY), fidelityHeavy.strengths.map { it.id })
        assertEquals(listOf(FinancialAssessmentId.CFS), fidelityHeavy.risks.map { it.id })
        assertFalse(capitalHeavy.text == fidelityHeavy.text)
    }

    @Test
    fun `a capital strength and a different capital risk can coexist`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 5,
                    savingsRate = 5,
                    emergencyFund = 5,
                    safetyMonths = 5,
                    debtRatio = 5,
                    netWorth = 5,
                    fidelity = 3,
                    cfs = 9
                ),
                totalScore = 6.0
            )
        )

        assertEquals(FinancialAssessmentGroup.CAPITAL, generated.strengths.single().id.group)
        assertEquals(FinancialAssessmentGroup.CAPITAL, generated.risks.single().id.group)
        assertEquals(
            "чистый капитал, включая имущество, покрывает несколько лет расходов",
            generated.strengths.single().text
        )
        assertEquals(
            "ликвидный и финансовый капитал ниже возрастного ориентира",
            generated.risks.single().text
        )
    }

    @Test
    fun `neutral scores are not risks and use the no-critical-deviations wording`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 5,
                    savingsRate = 7,
                    emergencyFund = 7,
                    safetyMonths = 7,
                    debtRatio = 6,
                    netWorth = 7,
                    fidelity = 5,
                    cfs = 6
                ),
                totalScore = 6.0
            )
        )

        assertTrue(generated.strengths.isEmpty())
        assertNull(generated.strengthsText)
        assertTrue(generated.risks.isEmpty())
        assertEquals(
            "Среди оценённых показателей критические отклонения не выявлены.",
            generated.risksText
        )
        assertFalse(generated.text.contains("Риск:"))
    }

    @Test
    fun `unavailable capital indicators are not candidates in an otherwise available assessment`() {
        val cases = listOf(
            components(debtRatio = 9, netWorth = 7, fidelity = null) to 90,
            components(debtRatio = 9, netWorth = 7, cfs = null) to 75
        )
        for ((components, coverage) in cases) {
            val generated = summary(
                result(components = components, totalScore = 6.0, coveragePercent = coverage),
                facts = facts(netWorth = 100_000.0, totalAssets = 100_000.0, liabilities = 0.0)
            )

            assertEquals(listOf(FinancialAssessmentId.DEBT_RATIO), generated.strengths.map { it.id })
            assertEquals("задолженность отсутствует", generated.strengths.single().text)
            assertTrue(generated.risks.isEmpty())
            assertFalse(generated.strengths.any { it.id == FinancialAssessmentId.FIDELITY })
            assertFalse(generated.risks.any { it.id == FinancialAssessmentId.FIDELITY })
            assertFalse(generated.risks.any { it.id == FinancialAssessmentId.CFS })
        }
    }

    @Test
    fun `zero expenses and insufficient coverage do not yield strengths or risks`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 10,
                    savingsRate = 10,
                    emergencyFund = null,
                    safetyMonths = null,
                    debtRatio = 9,
                    netWorth = 7,
                    fidelity = 5,
                    cfs = null
                ),
                totalScore = null,
                coveragePercent = 50,
                unavailableReason = FinancialAssessmentUnavailableReason.INSUFFICIENT_COVERAGE
            ),
            facts = facts(
                cashFlow = 6_000.0,
                netWorth = 100_000.0,
                totalAssets = 100_000.0,
                liabilities = 0.0,
                monthlyIncome = 6_000.0,
                monthlyExpenses = 0.0
            )
        )

        assertFalse(generated.isAvailable)
        assertTrue(generated.strengths.isEmpty())
        assertTrue(generated.risks.isEmpty())
    }

    @Test
    fun `real return never becomes a strength or a risk`() {
        val neutral = summary(
            result(
                components = components(
                    cashFlow = 5,
                    savingsRate = 5,
                    emergencyFund = 5,
                    safetyMonths = 5,
                    debtRatio = 5,
                    netWorth = 5,
                    fidelity = 5,
                    cfs = 5,
                    realReturn = 10
                ),
                totalScore = 6.0
            )
        )
        val good = summary(
            result(
                components = components(
                    cashFlow = 9,
                    savingsRate = 9,
                    emergencyFund = 9,
                    safetyMonths = 9,
                    debtRatio = 9,
                    netWorth = 9,
                    fidelity = 9,
                    cfs = 9,
                    realReturn = 0
                ),
                totalScore = 9.0
            )
        )

        assertTrue(neutral.strengths.isEmpty())
        assertTrue(neutral.risks.isEmpty())
        assertTrue(good.strengths.isNotEmpty())
        assertFalse(good.strengths.any { it.id == FinancialAssessmentId.REAL_RETURN })
        assertFalse(good.risks.any { it.id == FinancialAssessmentId.REAL_RETURN })
    }

    @Test
    fun `zero debt and zero assets report no debt but not significant capital`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 5,
                    savingsRate = 5,
                    emergencyFund = 5,
                    safetyMonths = 5,
                    debtRatio = 10,
                    netWorth = 5,
                    fidelity = 5,
                    cfs = 5
                ),
                totalScore = 5.0
            ),
            facts = facts(
                cashFlow = 1_000.0,
                netWorth = 0.0,
                totalAssets = 0.0,
                liabilities = 0.0,
                monthlyIncome = 6_000.0,
                monthlyExpenses = 5_000.0
            )
        )

        assertEquals(listOf(FinancialAssessmentId.DEBT_RATIO), generated.strengths.map { it.id })
        assertEquals("задолженность отсутствует", generated.strengths.single().text)
        assertFalse(generated.text.contains("не менее 70% активов"))
        assertFalse(generated.strengths.any { it.id == FinancialAssessmentId.NET_WORTH })
    }

    @Test
    fun `pension drawdown scenario reports the deficit without a pensioner status`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 0,
                    savingsRate = 0,
                    emergencyFund = 9,
                    safetyMonths = 9,
                    debtRatio = 9,
                    netWorth = 9,
                    fidelity = null,
                    cfs = 9
                ),
                totalScore = 6.0
            ),
            facts = facts(
                cashFlow = -3_000.0,
                netWorth = 500_000.0,
                totalAssets = 600_000.0,
                liabilities = 100_000.0,
                monthlyIncome = 0.0,
                monthlyExpenses = 3_000.0
            )
        )

        assertEquals(listOf(FinancialAssessmentId.CASH_FLOW), generated.risks.map { it.id })
        assertEquals("расходы превышают указанный доход", generated.risks.single().text)
        assertEquals(
            listOf("Если накопления расходуются планово, дефицит не обязательно означает проблему."),
            generated.notes
        )
        assertFalse(generated.risks.any { it.id == FinancialAssessmentId.FIDELITY })
        assertFalse(generated.text.contains("FIRE"))
        assertFalse(generated.text.contains("пенсион"))
    }

    @Test
    fun `factor order is stable and ties follow the catalog order`() {
        val input = result(
            components = components(
                cashFlow = 8,
                savingsRate = 8,
                emergencyFund = 8,
                safetyMonths = 8,
                debtRatio = 8,
                netWorth = 8,
                fidelity = 8,
                cfs = 8
            ),
            totalScore = 8.0
        )

        val first = summary(input)
        val second = summary(input)

        assertEquals(first, second)
        assertEquals(
            listOf(FinancialAssessmentId.CFS, FinancialAssessmentId.SAVINGS_RATE),
            first.strengths.map { it.id }
        )
        assertEquals(first.strengths, second.strengths)
        assertEquals(first.risks, second.risks)
    }

    @Test
    fun `missing strengths are omitted and a real risk remains`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 5,
                    savingsRate = 5,
                    emergencyFund = 5,
                    safetyMonths = 5,
                    debtRatio = 3,
                    netWorth = 5,
                    fidelity = 5,
                    cfs = 5
                ),
                totalScore = 6.0
            )
        )

        assertTrue(generated.strengths.isEmpty())
        assertNull(generated.strengthsText)
        assertEquals(listOf(FinancialAssessmentId.DEBT_RATIO), generated.risks.map { it.id })
        assertTrue(generated.risksText!!.startsWith("Риск:"))
    }

    @Test
    fun `incomplete assessment is stated without numeric coverage`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 9,
                    savingsRate = 9,
                    emergencyFund = 9,
                    safetyMonths = 9,
                    debtRatio = 3,
                    netWorth = 7,
                    fidelity = null,
                    cfs = 7
                ),
                totalScore = 6.0,
                coveragePercent = 90
            )
        )

        assertTrue(generated.isIncomplete)
        assertEquals(
            listOf("Оценка неполная: часть показателей недоступна."),
            generated.notes
        )
        assertTrue(generated.text.contains("Оценка неполная"))
        assertFalse(generated.text.contains("90"))
        assertFalse(generated.text.any { it.isDigit() })
    }

    @Test
    fun `summary stays short and uses one strengths and one risks sentence`() {
        val generated = summary(
            result(
                components = components(
                    cashFlow = 9,
                    savingsRate = 9,
                    emergencyFund = 9,
                    safetyMonths = 9,
                    debtRatio = 3,
                    netWorth = 7,
                    fidelity = 3,
                    cfs = 7
                ),
                totalScore = 6.0
            )
        )

        assertTrue(generated.strengths.size <= 2)
        assertTrue(generated.risks.size <= 2)
        assertEquals(3, generated.sentences.size)
        assertFalse(generated.text.contains("\n"))
        assertTrue(generated.sentences.none { it.isBlank() })
    }

    @Test
    fun `all six locales use real localized phrases`() {
        val oneStrengthOneRisk = result(
            components = components(
                cashFlow = 5,
                savingsRate = 5,
                emergencyFund = 5,
                safetyMonths = 5,
                debtRatio = 3,
                netWorth = 5,
                fidelity = 5,
                cfs = 9
            ),
            totalScore = 8.5
        )
        val twoStrengthsTwoRisks = result(
            components = components(
                cashFlow = 9,
                savingsRate = 9,
                emergencyFund = 9,
                safetyMonths = 9,
                debtRatio = 3,
                netWorth = 7,
                fidelity = 3,
                cfs = 7,
                realReturn = 10
            ),
            totalScore = 6.0
        )

        val expectedOne = mapOf(
            AppLanguage.RU to
                "Отличная финансовая устойчивость по оценённым показателям. " +
                "Сильная сторона: чистый капитал, включая имущество, покрывает несколько лет расходов. " +
                "Риск: долговая нагрузка высокая относительно активов.",
            AppLanguage.EN to
                "Excellent financial stability across the assessed indicators. " +
                "Strength: net capital, including property, covers several years of expenses. " +
                "Risk: debt load is high relative to assets.",
            AppLanguage.DE to
                "Ausgezeichnete finanzielle Stabilität bei den bewerteten Kennzahlen. " +
                "Stärke: das Reinvermögen einschließlich Immobilien deckt mehrere Jahresausgaben ab. " +
                "Risiko: die Schuldenlast ist im Verhältnis zum Vermögen hoch.",
            AppLanguage.FR to
                "Excellente stabilité financière selon les indicateurs évalués. " +
                "Point fort : le patrimoine net, immobilier inclus, couvre plusieurs années de dépenses. " +
                "Risque : la charge de la dette est élevée par rapport au patrimoine.",
            AppLanguage.IT to
                "Ottima stabilità finanziaria secondo gli indicatori valutati. " +
                "Punto di forza: il patrimonio netto, immobili inclusi, copre diversi anni di spese. " +
                "Rischio: il carico del debito è elevato rispetto al patrimonio.",
            AppLanguage.ES to
                "Excelente estabilidad financiera según los indicadores evaluados. " +
                "Fortaleza: el patrimonio neto, incluida la vivienda, cubre varios años de gastos. " +
                "Riesgo: la carga de la deuda es alta respecto al patrimonio."
        )
        val expectedTwo = mapOf(
            AppLanguage.RU to
                "Умеренная финансовая устойчивость. " +
                "Сильные стороны: норма сбережений находится на высоком уровне; " +
                "резервного фонда достаточно для покрытия расходов. " +
                "Риски: долговая нагрузка высокая относительно активов; " +
                "ликвидный и финансовый капитал ниже возрастного ориентира.",
            AppLanguage.EN to
                "Moderate financial stability. " +
                "Strengths: the savings rate is at a high level; the reserve covers expenses adequately. " +
                "Risks: debt load is high relative to assets; liquid and financial capital is below the age benchmark.",
            AppLanguage.DE to
                "Mäßige finanzielle Stabilität. " +
                "Stärken: die Sparquote ist hoch; die Rücklage deckt die Ausgaben ausreichend ab. " +
                "Risiken: die Schuldenlast ist im Verhältnis zum Vermögen hoch; " +
                "das liquide und finanzielle Kapital liegt unter dem Altersrichtwert.",
            AppLanguage.FR to
                "Stabilité financière modérée. " +
                "Points forts : le taux d'épargne est élevé ; la réserve couvre suffisamment les dépenses. " +
                "Risques : la charge de la dette est élevée par rapport au patrimoine ; " +
                "le capital liquide et financier est inférieur au repère d'âge.",
            AppLanguage.IT to
                "Stabilità finanziaria moderata. " +
                "Punti di forza: il tasso di risparmio è elevato; la riserva copre adeguatamente le spese. " +
                "Rischi: il carico del debito è elevato rispetto al patrimonio; " +
                "il capitale liquido e finanziario è inferiore al riferimento per età.",
            AppLanguage.ES to
                "Estabilidad financiera moderada. " +
                "Fortalezas: la tasa de ahorro es elevada; la reserva cubre los gastos de forma suficiente. " +
                "Riesgos: la carga de la deuda es alta respecto al patrimonio; " +
                "el capital líquido y financiero está por debajo de la referencia por edad."
        )

        for (lang in AppLanguage.values()) {
            val one = summary(oneStrengthOneRisk, lang = lang)
            assertEquals("one factor, $lang", expectedOne.getValue(lang), one.text)
            assertEquals(
                listOf(FinancialAssessmentSummaryRole.STRENGTH),
                one.strengths.map { it.role }
            )
            assertEquals(
                listOf(FinancialAssessmentSummaryRole.RISK),
                one.risks.map { it.role }
            )

            val two = summary(twoStrengthsTwoRisks, lang = lang)
            assertEquals("two factors, $lang", expectedTwo.getValue(lang), two.text)
            assertFalse("placeholder, $lang", two.text.contains("null"))
            assertFalse("empty sentence, $lang", two.sentences.any { it.isBlank() })
        }
    }
}
