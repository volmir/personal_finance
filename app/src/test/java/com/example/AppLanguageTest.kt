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
            AppLanguage.RU to ("затем восстанавливается" to "Недополученный доход:"),
            AppLanguage.EN to ("then income resumes" to "Lost income:"),
            AppLanguage.DE to ("danach wird es wieder bezogen" to "Entgangenes Einkommen:"),
            AppLanguage.FR to ("puis reprise des revenus" to "Revenus perdus :"),
            AppLanguage.IT to ("poi il reddito riprende" to "Reddito perso:"),
            AppLanguage.ES to ("luego se recuperan" to "Ingresos perdidos:")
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
            assertTrue(parameter.endsWith(recovery))
            assertEquals("$label $amount", strings.scenarioJobLossDesc(amount))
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
            val body = strings.assessmentMethodologyBody(cap)
            for (fragment in fragments.subList(1, 5) + listOf("0", "10", cap, "Fidelity", "FIRE")) {
                assertTrue("$language methodology must contain '$fragment'", body.contains(fragment))
            }
            val zeroExpenses = fragments.last()
            assertTrue(strings.metricUnavailableWithoutExpenses.contains(zeroExpenses))
            assertTrue(strings.metricEmergencyFundNotAssessed.contains(zeroExpenses))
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
