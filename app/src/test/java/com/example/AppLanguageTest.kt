package com.example

import com.example.domain.FinancialMetricEvaluator
import com.example.domain.ScenarioConstants
import com.example.domain.calculateScenarioAmounts
import com.example.util.Formatters
import com.example.util.localization.AppLanguage
import com.example.util.localization.getAppStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLanguageTest {
    @Test
    fun jobLossCopyDescribesIncomeRecoveryAndShowsLostIncomeInEveryLanguage() {
        val expected = mapOf(
            AppLanguage.RU to ("затем восстанавливается" to "Возможная потеря дохода за весь период:"),
            AppLanguage.EN to ("then resumes" to "Income at risk over the full period:"),
            AppLanguage.DE to ("danach setzt es wieder ein" to "Möglicher Einkommensausfall über den gesamten Zeitraum:"),
            AppLanguage.FR to ("puis rétabli" to "Perte de revenu possible sur toute la période :"),
            AppLanguage.IT to ("poi ripristinato" to "Possibile perdita di reddito nell’intero periodo:"),
            AppLanguage.ES to ("luego restablecidos" to "Posible pérdida de ingresos en todo el periodo:")
        )
        val lostIncome = calculateScenarioAmounts(6_000.0, 0.0, salaryIncrease20 = true).jobLoss
        assertEquals(86_400.0, lostIncome, 0.0)
        for (language in AppLanguage.entries) {
            val strings = getAppStrings(language)
            val (recovery, label) = expected.getValue(language)
            val months = strings.formatThreshold(ScenarioConstants.JOB_LOSS_MONTHS)
            val amount = Formatters.formatMoney(lostIncome, "$", language)
            val parameter = strings.scenarioJobLossParam(months)
            assertTrue(parameter.contains("12"))
            assertTrue(parameter.contains("FIRE"))
            assertTrue(parameter.endsWith(recovery))
            assertEquals("$label $amount", strings.scenarioJobLossDesc(amount))
        }
    }

    @Test
    fun oneOffExpenseCopyDescribesImmediateDebtForUncoveredAmountInEveryLanguage() {
        val debtDescriptions = mapOf(
            AppLanguage.RU to "Непокрытый остаток становится долгом.",
            AppLanguage.EN to "Any shortfall becomes debt.",
            AppLanguage.DE to "Der ungedeckte Rest wird zu Schulden.",
            AppLanguage.FR to "Le solde non couvert devient une dette.",
            AppLanguage.IT to "La parte scoperta diventa debito.",
            AppLanguage.ES to "La parte no cubierta se convierte en deuda."
        )
        val expense = calculateScenarioAmounts(6_000.0, 0.0, salaryIncrease20 = true).largeOneOffExpense
        assertEquals(30_000.0, expense, 0.0)
        for ((language, debtDescription) in debtDescriptions) {
            val strings = getAppStrings(language)
            val amount = Formatters.formatMoney(expense, "$", language)
            val description = strings.scenarioLargeExpenseDesc(amount)
            assertTrue("$language: $description", description.contains(amount))
            assertTrue("$language: $description", description.endsWith(debtDescription))
        }
    }

    @Test
    fun assessmentMethodologyAndExpenseAvailabilityAreLocalized() {
        val expected = mapOf(
            AppLanguage.RU to listOf("Методика расчёта", "взвешенного среднего", "доля исходных весов", "отрицательном чистом капитале", "плановом расходовании накоплений", "нулевых расходах"),
            AppLanguage.EN to listOf("Scoring methodology", "weighted average", "share of original weights", "negative net worth", "drawing down savings is planned", "zero"),
            AppLanguage.DE to listOf("Berechnungsmethode", "gewichteten Gruppendurchschnitt", "Anteil der ursprünglichen Gewichte", "negativem Nettovermögen", "geplantem Verbrauch von Ersparnissen", "null Ausgaben"),
            AppLanguage.FR to listOf("Méthode de calcul", "moyenne pondérée", "part des poids initiaux", "patrimoine net négatif", "recours à l’épargne est prévu", "dépenses sont nulles"),
            AppLanguage.IT to listOf("Metodo di calcolo", "media ponderata", "quota dei pesi originali", "patrimonio netto negativo", "uso dei risparmi è pianificato", "spese pari a zero"),
            AppLanguage.ES to listOf("Método de cálculo", "media ponderada", "proporción de los pesos originales", "patrimonio neto negativo", "recurrir a los ahorros", "gastos son cero")
        )
        for (language in AppLanguage.entries) {
            val fragments = expected.getValue(language)
            val strings = getAppStrings(language)
            assertEquals(fragments.first(), strings.assessmentMethodologyTitle)
            val groups = listOf(
                strings.assessmentGroupBudget, strings.assessmentGroupReserve,
                strings.assessmentGroupDebt, strings.assessmentGroupCapital
            )
            assertEquals(4, groups.filter { it.isNotBlank() }.toSet().size)

            val cap = Formatters.formatScore(FinancialMetricEvaluator.ASSESSMENT_SCORE_CAP, language)
            val body = strings.assessmentMethodologyBody(cap, FinancialMetricEvaluator.MIN_ASSESSMENT_COVERAGE_PERCENT)
            for (fragment in fragments.subList(1, 5) + listOf("0", "10", cap, "Fidelity", "FIRE")) {
                assertTrue("$language methodology must contain '$fragment'", body.contains(fragment))
            }
            val zeroExpenses = fragments.last()
            assertTrue(strings.metricUnavailableWithoutExpenses.contains(zeroExpenses))
            assertTrue(strings.metricEmergencyFundNotAssessed.contains(zeroExpenses))
        }
    }

    @Test
    fun assessmentCoverageThresholdIsLocalized() {
        val expected = mapOf(
            AppLanguage.RU to ("Покрытие: 50%. Минимально необходимое — 75%." to "от 75% включительно"),
            AppLanguage.EN to ("Coverage: 50%. Minimum required: 75%." to "at least 75% coverage"),
            AppLanguage.DE to ("Abdeckung: 50 %. Erforderliches Minimum: 75 %." to "mindestens 75 %"),
            AppLanguage.FR to ("Couverture : 50 %. Minimum requis : 75 %." to "au moins 75 %"),
            AppLanguage.IT to ("Copertura: 50%. Minimo richiesto: 75%." to "almeno il 75%"),
            AppLanguage.ES to ("Cobertura: 50 %. Mínimo necesario: 75 %." to "al menos el 75 %")
        )
        val minimum = FinancialMetricEvaluator.MIN_ASSESSMENT_COVERAGE_PERCENT
        for ((language, messages) in expected) {
            val (coverage, methodology) = messages
            val strings = getAppStrings(language)
            val cap = Formatters.formatScore(FinancialMetricEvaluator.ASSESSMENT_SCORE_CAP, language)
            assertEquals(language.name, coverage, strings.auditInsufficientAssessmentCoverage(50, minimum))
            assertTrue(language.name, strings.assessmentMethodologyBody(cap, minimum).contains(methodology))
        }
    }

    @Test
    fun assessmentTableColumnLabelsAreLocalized() {
        val expected = mapOf(
            AppLanguage.RU to ("Показатель" to "Вес"),
            AppLanguage.EN to ("Indicator" to "Weight"),
            AppLanguage.DE to ("Kennzahl" to "Gewicht"),
            AppLanguage.FR to ("Indicateur" to "Poids"),
            AppLanguage.IT to ("Indicatore" to "Peso"),
            AppLanguage.ES to ("Indicador" to "Peso")
        )
        for (language in AppLanguage.entries) {
            val strings = getAppStrings(language)
            assertEquals(expected.getValue(language), strings.assessmentMethodologyIndicatorLabel to strings.assessmentMethodologyWeightLabel)
        }
    }

    @Test
    fun fromLocaleCodePreservesAllSupportedLanguagesAndEnglishFallback() {
        assertEquals(AppLanguage.RU, AppLanguage.fromLocaleCode("ru"))
        assertEquals(AppLanguage.RU, AppLanguage.fromLocaleCode("be"))
        assertEquals(AppLanguage.RU, AppLanguage.fromLocaleCode(" RU "))
        assertEquals(AppLanguage.EN, AppLanguage.fromLocaleCode("en"))
        assertEquals(AppLanguage.DE, AppLanguage.fromLocaleCode("de"))
        assertEquals(AppLanguage.DE, AppLanguage.fromLocaleCode("de-DE"))
        assertEquals(AppLanguage.FR, AppLanguage.fromLocaleCode("fr"))
        assertEquals(AppLanguage.FR, AppLanguage.fromLocaleCode("fr_FR"))
        assertEquals(AppLanguage.IT, AppLanguage.fromLocaleCode("it"))
        assertEquals(AppLanguage.IT, AppLanguage.fromLocaleCode("it-IT"))
        assertEquals(AppLanguage.ES, AppLanguage.fromLocaleCode("es"))
        assertEquals(AppLanguage.ES, AppLanguage.fromLocaleCode("es_ES"))
        // Unsupported languages fall back to default English
        listOf("ja", "zh", "pt", "uk", "uk-UA", "uk_UA").forEach { languageCode ->
            assertEquals(languageCode, AppLanguage.EN, AppLanguage.fromLocaleCode(languageCode))
        }
    }
}
