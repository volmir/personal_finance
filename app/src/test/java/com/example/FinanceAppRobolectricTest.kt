package com.example

import android.app.Application
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.FinancialInputData
import com.example.data.repository.LocalPreferencesManager
import com.example.ui.AppTab
import com.example.ui.FinanceApp
import com.example.ui.MainViewModel
import com.example.ui.theme.ScoreColorEvaluator
import com.example.util.Formatters
import com.example.util.localization.getAppStrings
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.Config(qualifiers = "ru-w360dp-h800dp")
class FinanceAppRobolectricTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun createNewInstallViewModel(today: LocalDate = LocalDate.of(2026, 11, 6)): MainViewModel {
        val app = ApplicationProvider.getApplicationContext<Application>()
        app.getSharedPreferences("user_finance_data", Context.MODE_PRIVATE).edit().clear().commit()
        return MainViewModel(app) { today }
    }

    private fun createViewModel(today: LocalDate = LocalDate.of(2026, 11, 6)): MainViewModel =
        createNewInstallViewModel(today).also {
            it.dismissSampleDataNotice()
        }

    @Test
    @Config(qualifiers = "ru-rRU-w360dp-h800dp")
    fun `new install shows the sample data notice once over input`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = createNewInstallViewModel()
        val initialInput = viewModel.inputData.value
        val rawPrefs = app.getSharedPreferences("user_finance_data", Context.MODE_PRIVATE)
        assertEquals(FinancialInputData.usAverageData(), initialInput)
        assertFalse(rawPrefs.getBoolean("sample_data_notice_shown", false))
        composeRule.setContent { FinanceApp(viewModel) }

        composeRule.onNodeWithTag("sample_data_notice_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("При первом запуске указаны примерные значения — проверьте и замените их своими")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Понятно").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_item_input").assertIsSelected()
        composeRule.runOnIdle {
            assertEquals(initialInput, viewModel.inputData.value)
            assertTrue(rawPrefs.getBoolean("sample_data_notice_shown", false))
            assertFalse(LocalPreferencesManager(app).shouldShowSampleDataNotice())
        }

        composeRule.onNodeWithTag("sample_data_notice_confirm").performClick()
        composeRule.onNodeWithTag("sample_data_notice_dialog").assertDoesNotExist()

        composeRule.onNodeWithTag("nav_item_metrics").performClick()
        composeRule.onNodeWithTag("nav_item_input").performClick()
        composeRule.onNodeWithTag("sample_data_notice_dialog").assertDoesNotExist()

        composeRule.activityRule.scenario.recreate()
        composeRule.onNodeWithTag("sample_data_notice_dialog").assertDoesNotExist()
        composeRule.activityRule.scenario.recreate()
        composeRule.onNodeWithTag("sample_data_notice_dialog").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(initialInput, viewModel.inputData.value) }
    }

    @Test
    fun `existing install has no sample data notice`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val rawPrefs = app.getSharedPreferences("user_finance_data", Context.MODE_PRIVATE)
        rawPrefs.edit().clear().commit()
        val input = FinancialInputData.usAverageData().copy(monthlyIncome = 12_345.0)
        LocalPreferencesManager(app).saveData(input)
        // Update from a version that saved data but had no one-time notice marker.
        assertTrue(rawPrefs.getBoolean("initialized", false))
        assertFalse(rawPrefs.getBoolean("sample_data_notice_shown", false))
        val viewModel = MainViewModel(app) { LocalDate.of(2026, 11, 6) }

        composeRule.setContent { FinanceApp(viewModel) }

        composeRule.onNodeWithTag("sample_data_notice_dialog").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(input, viewModel.inputData.value) }

        composeRule.activityRule.scenario.recreate()
        composeRule.onNodeWithTag("sample_data_notice_dialog").assertDoesNotExist()
        composeRule.runOnIdle {
            assertEquals(input, viewModel.inputData.value)
            assertEquals(input, LocalPreferencesManager(app).loadData())
        }
    }

    @Test
    fun `topbar score badge uses readable status text color`() {
        val viewModel = createViewModel()
        composeRule.setContent { FinanceApp(viewModel) }

        composeRule.runOnIdle {
            val score = requireNotNull(viewModel.metrics.value.scores.totalScore)
            val lang = viewModel.appLanguage.value
            val badgeText = getAppStrings(lang).scoreSlashOutOfTen(
                Formatters.formatScore(score, lang = lang)
            )
            val layouts = mutableListOf<TextLayoutResult>()
            composeRule.onAllNodes(
                hasText(badgeText) and hasAnyAncestor(hasTestTag("topbar_score_badge")),
                useUnmergedTree = true
            ).onFirst().performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }

            assertEquals(1, layouts.size)
            assertEquals(
                ScoreColorEvaluator.getTotalScoreTextColor(score, darkTheme = false),
                layouts.single().layoutInput.style.color
            )
        }
    }

    @Test
    fun `resuming FinanceApp recalculates age after birthday without editing input`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        app.getSharedPreferences("user_finance_data", Context.MODE_PRIVATE).edit().clear().commit()
        var currentDate = LocalDate.of(2026, 10, 31)
        val viewModel = MainViewModel(app) { currentDate }
        viewModel.dismissSampleDataNotice()
        viewModel.updateInputData { it.copy(birthDate = "1988-11-01") }
        viewModel.flushPendingSave()
        val input = viewModel.inputData.value
        composeRule.setContent { FinanceApp(viewModel) }
        composeRule.runOnIdle { assertEquals(37, viewModel.metrics.value.currentAge) }

        composeRule.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        currentDate = currentDate.plusDays(1)
        composeRule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)

        composeRule.runOnIdle {
            assertEquals(38, viewModel.metrics.value.currentAge)
            assertEquals(38, viewModel.simulatedMetrics.value.currentAge)
            assertEquals(input, viewModel.inputData.value)
        }
    }

    @Test
    fun `bottom navigation exposes exactly four tabs and opens FIRE on its base subtab`() {
        val viewModel = createViewModel()
        composeRule.setContent { FinanceApp(viewModel) }

        val strings = getAppStrings(viewModel.appLanguage.value)
        assertEquals(4, AppTab.values().size)
        composeRule.onAllNodes(
            hasAnyAncestor(hasTestTag("bottom_nav_bar")) and hasClickAction(),
            useUnmergedTree = true
        ).assertCountEquals(4)
        for (tab in AppTab.values()) {
            composeRule.onNodeWithTag("nav_item_${tab.name.lowercase()}")
                .assertIsDisplayed()
                .assert(hasText(tab.localizedShortTitle(strings)))
        }
        composeRule.runOnIdle { assertEquals(AppTab.INPUT, viewModel.currentTab.value) }
        composeRule.onNodeWithTag("nav_item_input").assertIsSelected()

        composeRule.onNodeWithTag("nav_item_fire").performClick()
        composeRule.runOnIdle { assertEquals(AppTab.FIRE, viewModel.currentTab.value) }
        composeRule.onNodeWithTag("nav_item_fire").assertIsSelected()
        composeRule.onNodeWithTag("nav_item_input").assertIsNotSelected()
        composeRule.onNodeWithTag("fire_subtab_selector").assertIsDisplayed()
        composeRule.onNodeWithTag("fire_subtab_base").assertIsSelected()
        composeRule.onNodeWithTag("fire_subtab_simulation").assertIsNotSelected()
        composeRule.onNodeWithTag("fire_subtab_content_base").assertIsDisplayed()
        composeRule.onNodeWithTag("fire_subtab_content_simulation").assertDoesNotExist()
    }

    @Test
    fun `active scenario keeps base values and chart in FIRE and moves the comparison to Simulation`() {
        val viewModel = createViewModel()
        viewModel.toggleScenario("pos_expense_optimization")
        composeRule.setContent { FinanceApp(viewModel) }

        val base = viewModel.metrics.value
        val simulated = viewModel.simulatedMetrics.value
        val lang = viewModel.appLanguage.value
        val currency = viewModel.inputData.value.currencySymbol
        val baseYears = Formatters.formatFireYearsToRetirement(base.yearsToRetirement, base.fireStatus, lang)
        val simulatedYears = Formatters.formatFireYearsToRetirement(simulated.yearsToRetirement, simulated.fireStatus, lang)
        val baseTarget = Formatters.formatFireTargetCapital(base.retirementTargetCapital, currency, base.fireStatus, lang)
        val simulatedTarget = Formatters.formatFireTargetCapital(simulated.retirementTargetCapital, currency, simulated.fireStatus, lang)
        assertNotEquals("scenario must change the displayed years", baseYears, simulatedYears)
        assertNotEquals("scenario must change the displayed target capital", baseTarget, simulatedTarget)

        composeRule.onNodeWithTag("nav_item_fire").performClick()

        // FIRE: только базовые значения и базовый график, без бейджа, резюме и управления.
        composeRule.onNodeWithTag("fire_hero_card").assertIsDisplayed()
        composeRule.onAllNodes(hasTestTag("fire_hero_simulation_badge"), useUnmergedTree = true)
            .assertCountEquals(0)
        val badgeText = Formatters.formatSimulationBadge(1, hasSliders = false, lang).replace('\u00A0', ' ')
        composeRule.onAllNodes(
            hasText(badgeText) and hasAnyAncestor(hasTestTag("fire_hero_card")),
            useUnmergedTree = true
        ).assertCountEquals(0)
        composeRule.onAllNodes(
            hasText(baseYears) and hasAnyAncestor(hasTestTag("fire_hero_card")),
            useUnmergedTree = true
        ).assertCountEquals(1)
        composeRule.onAllNodes(
            hasText(simulatedYears) and hasAnyAncestor(hasTestTag("fire_hero_card")),
            useUnmergedTree = true
        ).assertCountEquals(0)
        composeRule.onAllNodes(
            hasText(baseTarget) and hasAnyAncestor(hasTestTag("fire_hero_card")),
            useUnmergedTree = true
        ).assertCountEquals(1)
        composeRule.onAllNodes(
            hasText(simulatedTarget) and hasAnyAncestor(hasTestTag("fire_hero_card")),
            useUnmergedTree = true
        ).assertCountEquals(0)

        val list = composeRule.onNode(hasScrollAction())
        list.performScrollToNode(hasTestTag("fire_trajectory_card"))
        composeRule.onNodeWithTag("fire_trajectory_card").assertIsDisplayed()
        composeRule.onAllNodes(hasTestTag("fire_sim_sticky_summary"), useUnmergedTree = true)
            .assertCountEquals(0)

        // «Симуляция»: графика нет, есть резюме сравнения и управление.
        list.performScrollToNode(hasTestTag("fire_subtab_selector"))
        composeRule.onNodeWithTag("fire_subtab_simulation").performClick()
        list.performScrollToNode(hasTestTag("fire_sim_sticky_summary"))
        composeRule.onNodeWithTag("fire_sim_sticky_summary").assertIsDisplayed()
        // Закреплённое резюме доступно при прокрутке, поэтому проверка отсутствия графика
        // не зависит от того, какие элементы LazyColumn успела скомпоновать.
        composeRule.onAllNodes(hasTestTag("fire_trajectory_card"), useUnmergedTree = true)
            .assertCountEquals(0)
        composeRule.onAllNodes(
            hasText(Formatters.formatFireSimulationComparison(base, simulated, 1, lang).delta) and
                hasAnyAncestor(hasTestTag("fire_sim_sticky_summary")),
            useUnmergedTree = true
        ).assertCountEquals(1)
        list.performScrollToNode(hasTestTag("fire_simulator_card"))
        composeRule.onNodeWithTag("fire_simulator_card").assertIsDisplayed()
        composeRule.onNodeWithTag("fire_slider_savings").assertExists()
        composeRule.onNodeWithTag("fire_slider_expenses").assertExists()
        composeRule.onNodeWithTag("fire_slider_return").assertExists()
        composeRule.onNodeWithTag("switch_pos_expense_optimization").assertIsOn()

        // Сравнение закреплено, второй суммарной карточки в «Симуляции» нет.
        composeRule.onNodeWithTag("fire_hero_card").assertDoesNotExist()
        composeRule.onNodeWithTag("fire_sim_sticky_summary").assertIsDisplayed()
        composeRule.onNodeWithTag("fire_sim_years_value", useUnmergedTree = true)
            .assertTextEquals(Formatters.formatFireSimulationComparison(base, simulated, 1, lang).years)

        val score = Formatters.formatScore(requireNotNull(base.scores.totalScore), lang)
        assertNotEquals(base.scores.totalScore, simulated.scores.totalScore)
        val strings = getAppStrings(lang)
        val badge = hasAnyAncestor(hasTestTag("topbar_score_badge"))
        composeRule.onNode(badge and hasText(strings.scoreSlashOutOfTen(score)), useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithTag("nav_item_scores").performClick()
        composeRule.onNode(badge and hasText(strings.scoreSlashOutOfTen(score)), useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNode(hasAnyAncestor(hasTestTag("score_gauge")) and hasText(score), useUnmergedTree = true)
            .assertIsDisplayed()

        val changedComponent = base.scores.components.components.first {
            it.score != simulated.scores.components.scoreOf(it.id)
        }
        val indicator = "audit_indicator_${changedComponent.id.stableId}"
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(indicator))
        val componentScore = changedComponent.score?.let { strings.scoreSlashOutOfTen(it.toString()) }
            ?: strings.auditNoScore
        composeRule.onNode(hasAnyAncestor(hasTestTag(indicator)) and hasText(componentScore), useUnmergedTree = true)
            .assertExists()
    }

    @Test
    fun `unavailable base total uses the neutral badge and explains insufficient coverage`() {
        val viewModel = createViewModel()
        viewModel.updateInputData {
            it.copy(
                monthlyIncome = 0.0,
                monthlyExpenses = 0.0,
                liquidAssets = 0.0,
                financialAssets = 0.0,
                propertyAssets = 0.0,
                liabilities = 0.0
            )
        }
        composeRule.setContent { FinanceApp(viewModel) }
        composeRule.onNodeWithTag("nav_item_scores").performClick()

        val strings = getAppStrings(viewModel.appLanguage.value)
        composeRule.onNodeWithTag("topbar_score_badge")
            .assertIsDisplayed()
            .assertContentDescriptionEquals(strings.scoreUnavailable)
        val badgeValue = composeRule.onNode(
            hasAnyAncestor(hasTestTag("topbar_score_badge")) and hasText(strings.metricUnavailableValue),
            useUnmergedTree = true
        )
        badgeValue.assertIsDisplayed()
        val allZeroBadgeLayout = mutableListOf<TextLayoutResult>()
        badgeValue.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(allZeroBadgeLayout) }
        composeRule.onNode(
            hasAnyAncestor(hasTestTag("audit_score_header_card")) and hasText(strings.scoreUnavailable),
            useUnmergedTree = true
        ).assertIsDisplayed()
        composeRule.onNodeWithTag("score_gauge").assertDoesNotExist()
        composeRule.onNodeWithText(strings.scoresTotalResult(Formatters.formatScore(0.0, viewModel.appLanguage.value)))
            .assertDoesNotExist()

        composeRule.onNodeWithTag("audit_assessment_coverage").assertDoesNotExist()
        val list = composeRule.onNode(hasScrollAction())
        list.performScrollToNode(hasTestTag("auditor_opinion_card"))
        for (id in listOf("cash_flow", "savings_rate", "emergency_fund", "safety_months", "fidelity", "cfs")) {
            composeRule.onNode(
                hasAnyAncestor(hasTestTag("audit_indicator_$id")) and hasText(strings.auditNoScore),
                useUnmergedTree = true
            ).assertExists()
        }
        composeRule.onNode(
            hasAnyAncestor(hasTestTag("audit_indicator_debt_ratio")) and hasText(strings.scoreSlashOutOfTen("10")),
            useUnmergedTree = true
        ).assertExists()

        composeRule.runOnIdle {
            viewModel.updateInputData { it.copy(monthlyIncome = 6_000.0, liquidAssets = 1_000_000.0) }
        }
        list.performScrollToNode(hasTestTag("audit_score_header_card"))
        composeRule.onNodeWithTag("topbar_score_badge").assertContentDescriptionEquals(strings.scoreUnavailable)
        val insufficientCoverageBadgeLayout = mutableListOf<TextLayoutResult>()
        badgeValue.assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(insufficientCoverageBadgeLayout) }
        assertEquals(
            allZeroBadgeLayout.single().layoutInput.style.color,
            insufficientCoverageBadgeLayout.single().layoutInput.style.color
        )
        composeRule.onNodeWithTag("score_gauge").assertDoesNotExist()
        composeRule.onNodeWithTag("audit_assessment_coverage")
            .assertIsDisplayed()
            .assertTextEquals(strings.auditInsufficientAssessmentCoverage(50, 75))
        composeRule.onNodeWithText(strings.assessmentSummaryStatusUnavailable).assertIsDisplayed()
        list.performScrollToNode(hasTestTag("audit_indicator_fidelity"))
        composeRule.onNode(
            hasAnyAncestor(hasTestTag("audit_indicator_fidelity")) and hasText(strings.scoreSlashOutOfTen("10")),
            useUnmergedTree = true
        ).assertExists()
    }

    @Test
    fun `subtab switching and re-entering FIRE keep scenario state and base input`() {
        val viewModel = createViewModel()
        viewModel.toggleScenario("pos_salary_increase")
        viewModel.toggleScenario("job_loss")
        composeRule.setContent { FinanceApp(viewModel) }
        composeRule.onNodeWithTag("nav_item_fire").performClick()

        val inputBefore = viewModel.inputData.value
        val baseMetricsBefore = viewModel.metrics.value
        val list = composeRule.onNode(hasScrollAction())

        // «Симуляция» рисует сохраненное состояние сценариев.
        list.performScrollToNode(hasTestTag("fire_subtab_selector"))
        composeRule.onNodeWithTag("fire_subtab_simulation").performClick()
        list.performScrollToNode(hasTestTag("switch_pos_salary_increase"))
        composeRule.onNodeWithTag("switch_pos_salary_increase").assertIsOn()
        list.performScrollToNode(hasTestTag("switch_job_loss"))
        composeRule.onNodeWithTag("switch_job_loss").assertIsOn()

        // Включаем еще один сценарий через реальный UI и запоминаем состояние.
        list.performScrollToNode(hasTestTag("switch_pos_expense_optimization"))
        composeRule.onNodeWithTag("switch_pos_expense_optimization").performScrollTo()
        composeRule.onNodeWithTag("switch_pos_expense_optimization").assertIsDisplayed()
        composeRule.onNodeWithTag("switch_pos_expense_optimization").performClick()
        composeRule.onNodeWithTag("switch_pos_expense_optimization").assertIsOn()
        composeRule.runOnIdle {
            assertTrue(viewModel.fireSimulation.value.scenarios.expenseOptimization15)
        }
        val simulationBefore = viewModel.fireSimulation.value
        val simulatedBefore = viewModel.simulatedMetrics.value

        // Переключение туда-обратно не сбрасывает сценарии.
        list.performScrollToNode(hasTestTag("fire_subtab_selector"))
        composeRule.onNodeWithTag("fire_subtab_base").performClick()
        composeRule.onNodeWithTag("fire_subtab_content_base").assertIsDisplayed()
        list.performScrollToNode(hasTestTag("fire_subtab_selector"))
        composeRule.onNodeWithTag("fire_subtab_simulation").performClick()
        composeRule.onNodeWithTag("fire_subtab_content_simulation").assertIsDisplayed()

        composeRule.runOnIdle {
            assertEquals(simulationBefore, viewModel.fireSimulation.value)
            assertEquals(simulatedBefore, viewModel.simulatedMetrics.value)
            assertEquals(inputBefore, viewModel.inputData.value)
            assertEquals(baseMetricsBefore, viewModel.metrics.value)
        }
        list.performScrollToNode(hasTestTag("switch_pos_expense_optimization"))
        composeRule.onNodeWithTag("switch_pos_expense_optimization").assertIsOn()

        // Повторный вход в №4 после другой вкладки сохраняет выбранную подвкладку «Симуляция».
        composeRule.onNodeWithTag("nav_item_metrics").performClick()
        composeRule.onNodeWithTag("metrics_header_card").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_item_fire").performClick()
        // Возвращаемся к селектору из сохранённой позиции списка.
        list.performScrollToNode(hasTestTag("fire_subtab_selector"))
        composeRule.onNodeWithTag("fire_subtab_simulation").assertIsSelected()
        composeRule.onNodeWithTag("fire_subtab_content_simulation").assertIsDisplayed()
        composeRule.onNodeWithTag("fire_subtab_content_base").assertDoesNotExist()
        composeRule.onNodeWithTag("fire_sim_sticky_summary").assertIsDisplayed()
        composeRule.runOnIdle {
            assertEquals(simulationBefore, viewModel.fireSimulation.value)
            assertEquals(inputBefore, viewModel.inputData.value)
        }
    }

    @Test
    fun `selecting Simulation survives short and multiple main tab switches`() {
        val viewModel = createViewModel()
        composeRule.setContent { FinanceApp(viewModel) }

        composeRule.onNodeWithTag("nav_item_input").assertIsSelected()
        composeRule.onNodeWithTag("nav_item_fire").performClick()
        composeRule.onNodeWithTag("fire_subtab_base").assertIsSelected()
        composeRule.onNodeWithTag("fire_subtab_simulation").performClick()
        composeRule.onNodeWithTag("fire_subtab_simulation").assertIsSelected()
        composeRule.onNodeWithTag("fire_subtab_content_simulation").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_item_input").performClick()
        composeRule.onNodeWithTag("nav_item_input").assertIsSelected()

        composeRule.onNodeWithTag("nav_item_fire").performClick()
        composeRule.onNodeWithTag("fire_subtab_simulation").assertIsSelected()
        composeRule.onNodeWithTag("fire_subtab_content_simulation").assertIsDisplayed()
        composeRule.onNodeWithTag("fire_subtab_content_base").assertDoesNotExist()

        composeRule.onNodeWithTag("nav_item_metrics").performClick()
        composeRule.onNodeWithTag("metrics_header_card").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_item_scores").performClick()
        composeRule.onNodeWithTag("nav_item_scores").assertIsSelected()
        composeRule.onNodeWithTag("nav_item_input").performClick()
        composeRule.onNodeWithTag("nav_item_input").assertIsSelected()
        composeRule.onNodeWithTag("nav_item_fire").performClick()
        composeRule.onNodeWithTag("fire_subtab_simulation").assertIsSelected()
        composeRule.onNodeWithTag("fire_subtab_content_simulation").assertIsDisplayed()
        composeRule.onNodeWithTag("fire_subtab_content_base").assertDoesNotExist()
        composeRule.onAllNodes(hasTestTag("fire_trajectory_card"), useUnmergedTree = true)
            .assertCountEquals(0)
    }

    @Test
    fun `selecting FIRE subtab stays selected after visiting other main tabs`() {
        val viewModel = createViewModel()
        composeRule.setContent { FinanceApp(viewModel) }

        composeRule.onNodeWithTag("nav_item_fire").performClick()
        composeRule.onNodeWithTag("fire_subtab_simulation").performClick()
        composeRule.onNodeWithTag("fire_subtab_simulation").assertIsSelected()
        composeRule.onNodeWithTag("fire_subtab_base").performClick()
        composeRule.onNodeWithTag("fire_subtab_base").assertIsSelected()

        composeRule.onNodeWithTag("nav_item_metrics").performClick()
        composeRule.onNodeWithTag("metrics_header_card").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_item_fire").performClick()

        composeRule.onNodeWithTag("fire_subtab_base").assertIsSelected()
        composeRule.onNodeWithTag("fire_subtab_content_base").assertIsDisplayed()
        composeRule.onNodeWithTag("fire_subtab_content_simulation").assertDoesNotExist()
        val list = composeRule.onNode(hasScrollAction())
        list.performScrollToNode(hasTestTag("fire_trajectory_card"))
        composeRule.onNodeWithTag("fire_trajectory_card").assertIsDisplayed()
    }

    @Test
    fun `simulator sliders and scenario state survive main tab switches with Simulation active`() {
        val viewModel = createViewModel()
        composeRule.setContent { FinanceApp(viewModel) }

        val baseMetricsBefore = viewModel.metrics.value
        composeRule.onNodeWithTag("nav_item_fire").performClick()
        composeRule.onNodeWithTag("fire_subtab_simulation").performClick()

        val list = composeRule.onNode(hasScrollAction())
        list.performScrollToNode(hasTestTag("fire_slider_savings"))
        val savingsRangeBefore = composeRule.onNodeWithTag("fire_slider_savings")
            .fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.ProgressBarRangeInfo]
        val targetSavings = (savingsRangeBefore.current + savingsRangeBefore.range.endInclusive) / 2f
        composeRule.onNodeWithTag("fire_slider_savings")
            .performSemanticsAction(SemanticsActions.SetProgress) { it(targetSavings) }

        list.performScrollToNode(hasTestTag("switch_pos_salary_increase"))
        composeRule.onNodeWithTag("switch_pos_salary_increase").performScrollTo()
        composeRule.onNodeWithTag("switch_pos_salary_increase").performClick()
        composeRule.onNodeWithTag("switch_pos_salary_increase").assertIsOn()

        val simulationBefore = viewModel.fireSimulation.value
        val simulatedBefore = viewModel.simulatedMetrics.value
        assertTrue(simulationBefore.isSimulating)
        assertTrue(simulationBefore.extraMonthlySavings > 0.0)
        assertTrue(simulationBefore.scenarios.salaryIncrease20)

        composeRule.onNodeWithTag("nav_item_scores").performClick()
        composeRule.onNodeWithTag("nav_item_metrics").performClick()
        composeRule.onNodeWithTag("nav_item_fire").performClick()
        // Возвращаемся к селектору из сохранённой позиции списка.
        list.performScrollToNode(hasTestTag("fire_subtab_selector"))

        composeRule.onNodeWithTag("fire_subtab_simulation").assertIsSelected()
        composeRule.onNodeWithTag("fire_subtab_content_simulation").assertIsDisplayed()
        composeRule.runOnIdle {
            assertEquals(simulationBefore, viewModel.fireSimulation.value)
            assertEquals(simulatedBefore, viewModel.simulatedMetrics.value)
            assertEquals(baseMetricsBefore, viewModel.metrics.value)
        }

        val listAfter = composeRule.onNode(hasScrollAction())
        listAfter.performScrollToNode(hasTestTag("fire_slider_savings"))
        val savingsRangeAfter = composeRule.onNodeWithTag("fire_slider_savings")
            .fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(simulationBefore.extraMonthlySavings.toFloat(), savingsRangeAfter.current, 1f)
        listAfter.performScrollToNode(hasTestTag("switch_pos_salary_increase"))
        composeRule.onNodeWithTag("switch_pos_salary_increase").assertIsOn()
    }
}
