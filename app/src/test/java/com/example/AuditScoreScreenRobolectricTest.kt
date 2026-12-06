package com.example

import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyChild
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasParent
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.FinancialInputData
import com.example.domain.AuditIndicatorAnalysis
import com.example.domain.AuditorAnalysisGenerator
import com.example.domain.FinanceCalculator
import com.example.domain.model.AuditIndicatorStatus
import com.example.ui.AppTab
import com.example.ui.FinanceApp
import com.example.ui.MainViewModel
import com.example.ui.screens.AuditOpinionIndicatorItem
import com.example.ui.screens.AuditScoreScreen
import com.example.domain.FinancialAssessmentSummaryGenerator
import com.example.domain.FinancialMetricEvaluator
import com.example.domain.model.FinancialAssessmentComponent
import com.example.domain.model.FinancialAssessmentGroup
import com.example.domain.model.FinancialAssessmentId
import com.example.ui.theme.MyApplicationTheme
import com.example.util.Formatters
import com.example.util.localization.AppLanguage
import com.example.util.localization.LocalAppLanguage
import com.example.util.localization.LocalAppStrings
import com.example.util.localization.StringsRu
import com.example.util.localization.getAppStrings
import java.text.NumberFormat
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.Config(qualifiers = "ru-w360dp-h800dp")
class AuditScoreScreenRobolectricTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `info cards collapse independently with accessible toggles`() {
        val input = FinancialInputData.defaultData()
        val metrics = FinanceCalculator.calculate(input, today = LocalDate.of(2025, 1, 1))
        val language = mutableStateOf(AppLanguage.RU)
        val dark = mutableStateOf(false)
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAppLanguage provides language.value,
                LocalAppStrings provides getAppStrings(language.value)
            ) {
                MyApplicationTheme(darkTheme = dark.value) {
                    Box(Modifier.width(360.dp)) {
                        AuditScoreScreen(inputData = input, metrics = metrics)
                    }
                }
            }
        }
        for (lang in listOf(AppLanguage.RU)) {
            composeRule.runOnIdle {
                language.value = lang
            }
            val strings = getAppStrings(lang)
            val cards = listOf(
                Triple("audit_assumptions_card", strings.fireAssumptionsTitle,
                    strings.fireAssumptionsBody(
                        Formatters.formatPercent(input.nominalReturnPercent, lang),
                        Formatters.formatPercent(input.inflationPercent, lang)
                    )),
                Triple("developer_disclaimer_card", strings.disclaimerTitle, strings.disclaimerText)
            )
            for ((tag, title, body) in cards) {
                composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(tag))
                composeRule.onNodeWithTag("${tag}_icon", useUnmergedTree = true).assertIsDisplayed()
                composeRule.onNode(hasText(title) and hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true)
                    .assertIsDisplayed()
                composeRule.onNodeWithTag("${tag}_body").assertDoesNotExist()
                composeRule.onNodeWithTag("${tag}_toggle")
                    .assert(hasClickAction()).assertHeightIsAtLeast(48.dp)
                    .assertContentDescriptionEquals(strings.metricCardExpand).performClick()
                composeRule.onNodeWithTag("${tag}_body").assertTextEquals(body)
                val otherTag = cards.first { it.first != tag }.first
                composeRule.onNodeWithTag("${otherTag}_body").assertDoesNotExist()
                composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("${tag}_toggle"))
                composeRule.onNodeWithTag("${tag}_toggle")
                    .assertContentDescriptionEquals(strings.metricCardCollapse).performClick()
                composeRule.onNodeWithTag("${tag}_body").assertDoesNotExist()
            }
        }
    }

    @Test
    fun `info card states survive tab disposal and saved instance restoration`() {
        val input = FinancialInputData.defaultData()
        val metrics = FinanceCalculator.calculate(input, today = LocalDate.of(2025, 1, 1))
        val showAudit = mutableStateOf(true)
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent {
            val tabs = rememberSaveableStateHolder()
            MaterialTheme {
                CompositionLocalProvider(LocalAppStrings provides StringsRu) {
                    if (showAudit.value) {
                        tabs.SaveableStateProvider("scores") {
                            AuditScoreScreen(inputData = input, metrics = metrics)
                        }
                    }
                }
            }
        }
        fun toggle(tag: String) {
            val toggleTag = if (tag == "assessment_methodology") tag else "${tag}_toggle"
            composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(toggleTag))
            composeRule.onNodeWithTag(toggleTag).performClick()
        }
        fun assertState(assumptionsExpanded: Boolean, disclaimerExpanded: Boolean, methodologyExpanded: Boolean) {
            composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("assessment_methodology"))
            assertEquals(
                if (methodologyExpanded) StringsRu.metricCardCollapse else StringsRu.metricCardExpand,
                composeRule.onNodeWithTag("assessment_methodology")
                    .fetchSemanticsNode().config[SemanticsActions.OnClick].label
            )
            val body = composeRule.onNodeWithTag("assessment_methodology_body")
            if (methodologyExpanded) body.assertExists() else body.assertDoesNotExist()
            for ((tag, expanded) in listOf(
                "audit_assumptions_card" to assumptionsExpanded,
                "developer_disclaimer_card" to disclaimerExpanded
            )) {
                composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("${tag}_toggle"))
                composeRule.onNodeWithTag("${tag}_toggle").assertContentDescriptionEquals(
                    if (expanded) StringsRu.metricCardCollapse else StringsRu.metricCardExpand
                )
                if (expanded) composeRule.onNodeWithTag("${tag}_body").assertExists()
                else composeRule.onNodeWithTag("${tag}_body").assertDoesNotExist()
            }
        }
        toggle("assessment_methodology")
        toggle("audit_assumptions_card")
        composeRule.runOnIdle { showAudit.value = false }
        composeRule.runOnIdle { showAudit.value = true }
        assertState(true, false, true)
        restoration.emulateSavedInstanceStateRestore()
        assertState(true, false, true)
        toggle("developer_disclaimer_card")
        assertState(true, true, true)
        toggle("assessment_methodology")
        toggle("audit_assumptions_card")
        restoration.emulateSavedInstanceStateRestore()
        assertState(false, true, false)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `methodology discloses catalog weights in the score card without clipping`() {
        val input = FinancialInputData.defaultData()
        val metrics = FinanceCalculator.calculate(input, today = LocalDate.of(2026, 11, 30))
        val lang = AppLanguage.RU
        val strings = StringsRu
        val percentFormat = NumberFormat.getPercentInstance(lang.locale)
        val weightedLabels = listOf(
            strings.assessmentGroupBudget to FinancialAssessmentGroup.BUDGET.weightPercent,
            strings.auditCashFlowTitle to FinancialAssessmentId.CASH_FLOW.weightPercent,
            strings.auditSavingsRateTitle to FinancialAssessmentId.SAVINGS_RATE.weightPercent,
            strings.assessmentGroupReserve to FinancialAssessmentGroup.RESERVE.weightPercent,
            strings.auditEmergencyFundTitle to FinancialAssessmentId.EMERGENCY_FUND.weightPercent,
            strings.auditSafetyMonthsTitle to FinancialAssessmentId.SAFETY_MONTHS.weightPercent,
            strings.assessmentGroupDebt to FinancialAssessmentGroup.DEBT.weightPercent,
            strings.auditDebtRatioTitle to FinancialAssessmentId.DEBT_RATIO.weightPercent,
            strings.auditNetWorthTitle to FinancialAssessmentId.NET_WORTH.weightPercent,
            strings.assessmentGroupCapital to FinancialAssessmentGroup.CAPITAL.weightPercent,
            strings.auditFidelityTitle to FinancialAssessmentId.FIDELITY.weightPercent,
            strings.auditCfsTitle to FinancialAssessmentId.CFS.weightPercent
        )
        val tableRows = listOf("Показатель" to "Вес") + weightedLabels.map { (name, weight) ->
            name to percentFormat.format(weight / 100.0)
        }
        val notes = listOf(
            "${strings.auditRealReturnTitle} · ${strings.auditForecastOnly}",
            strings.assessmentMethodologyBody(
                Formatters.formatScore(FinancialMetricEvaluator.ASSESSMENT_SCORE_CAP, lang),
                FinancialMetricEvaluator.MIN_ASSESSMENT_COVERAGE_PERCENT
            )
        )
        composeRule.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalAppLanguage provides lang, LocalAppStrings provides strings) {
                    AuditScoreScreen(inputData = input, metrics = metrics)
                }
            }
        }

        val headerTag = "audit_score_header_card"
        composeRule.onNode(
            hasAnyAncestor(hasTestTag(headerTag)) and hasText(strings.scoresTotalResult(Formatters.formatScore(6.2, lang))),
            useUnmergedTree = true
        ).assertIsDisplayed()
        val toggle = composeRule.onNodeWithTag("assessment_methodology")
        val body = composeRule.onNodeWithTag("assessment_methodology_body")
        body.assertDoesNotExist()
        toggle.assert(hasAnyAncestor(hasTestTag(headerTag)))
            .assertTextEquals(strings.assessmentMethodologyTitle)
            .assert(hasClickAction())
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHeightIsAtLeast(48.dp)
            .assertIsDisplayed()
        val summaryText = FinancialAssessmentSummaryGenerator.generate(metrics.scores, input, metrics, lang).text
        fun textStart(node: androidx.compose.ui.test.SemanticsNodeInteraction): Float {
            val layouts = mutableListOf<TextLayoutResult>()
            val action = node.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action
            checkNotNull(action).invoke(layouts)
            val bounds = node.getUnclippedBoundsInRoot()
            return bounds.left.value + checkNotNull(layouts.firstOrNull()).getLineLeft(0) /
                composeRule.density.density
        }
        val methodologyTextStart = textStart(toggle) + 8f
        val summaryTextStart = textStart(
            composeRule.onNode(hasAnyAncestor(hasTestTag(headerTag)) and hasText(summaryText), useUnmergedTree = true)
        )
        assertTrue(
            "Methodology and summary text should start within 1dp: $methodologyTextStart vs $summaryTextStart",
            kotlin.math.abs(methodologyTextStart - summaryTextStart) <= 1f
        )
        assertEquals(strings.metricCardExpand, toggle.fetchSemanticsNode().config[SemanticsActions.OnClick].label)
        toggle.performClick()
        assertEquals(strings.metricCardCollapse, toggle.fetchSemanticsNode().config[SemanticsActions.OnClick].label)

        val contents = hasAnyAncestor(hasTestTag("assessment_methodology_body"))
        val table = hasAnyAncestor(hasTestTag("assessment_methodology_table"))
        val textNodes = contents and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text)
        composeRule.onAllNodes(textNodes, useUnmergedTree = true).assertCountEquals(tableRows.size * 2 + notes.size)
        composeRule.onAllNodes(table and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .assertCountEquals(tableRows.size * 2)
        val headerBounds = composeRule.onNodeWithTag(headerTag).getUnclippedBoundsInRoot()
        val weightRight = composeRule.onNode(table and hasText("Вес"), useUnmergedTree = true)
            .getUnclippedBoundsInRoot().right
        var previousBottom = toggle.getUnclippedBoundsInRoot().bottom
        for ((name, weight) in tableRows) {
            val nameNode = composeRule.onNode(table and hasText(name), useUnmergedTree = true)
            val weightNode = composeRule.onNode(
                table and hasText(weight) and hasParent(hasAnyChild(hasText(name))), useUnmergedTree = true
            )
            assertTextFits(nameNode)
            assertTextFits(weightNode)
            val nameBounds = nameNode.getUnclippedBoundsInRoot()
            val weightBounds = weightNode.getUnclippedBoundsInRoot()
            assertTrue(nameBounds.top >= previousBottom && weightBounds.top >= previousBottom)
            assertTrue(nameBounds.left >= headerBounds.left && nameBounds.right <= weightBounds.left)
            assertTrue(weightBounds.top < nameBounds.bottom && nameBounds.top < weightBounds.bottom)
            assertEquals(weightRight, weightBounds.right)
            assertTrue(weightBounds.right <= headerBounds.right)
            previousBottom = maxOf(nameBounds.bottom, weightBounds.bottom)
        }
        for (text in notes) {
            val node = composeRule.onNode(contents and !table and hasText(text), useUnmergedTree = true)
            assertTextFits(node)
            val bounds = node.getUnclippedBoundsInRoot()
            assertTrue(bounds.top >= previousBottom)
            assertTrue(bounds.left >= headerBounds.left && bounds.right <= headerBounds.right)
            previousBottom = bounds.bottom
        }
        val footnote = composeRule.onNode(contents and !table and hasText(notes.first()), useUnmergedTree = true)
        val footnoteLayouts = mutableListOf<TextLayoutResult>()
        val readFootnoteLayout = footnote.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult]
        assertTrue(requireNotNull(readFootnoteLayout.action)(footnoteLayouts))
        assertEquals(FontStyle.Italic, footnoteLayouts.single().layoutInput.style.fontStyle)
        assertTrue(previousBottom <= headerBounds.bottom)
        toggle.performClick()
        body.assertDoesNotExist()
        assertEquals(strings.metricCardExpand, toggle.fetchSemanticsNode().config[SemanticsActions.OnClick].label)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `audit shows nine ordered indicator cards with base scores and no separate breakdown`() {
        val input = FinancialInputData.defaultData().copy(birthDate = "invalid-date")
        val today = LocalDate.of(2025, 1, 1)
        val metrics = FinanceCalculator.calculate(input, today = today)
        val lowerReturn = FinanceCalculator.calculate(input.copy(nominalReturnPercent = 0.0), today = today)
        assertNotEquals(
            metrics.scores.components.scoreOf(FinancialAssessmentId.REAL_RETURN),
            lowerReturn.scores.components.scoreOf(FinancialAssessmentId.REAL_RETURN)
        )
        assertEquals(metrics.scores.totalScore, lowerReturn.scores.totalScore)
        val lang = AppLanguage.RU
        val strings = StringsRu
        val opinion = AuditorAnalysisGenerator.generate(input, metrics, lang)
        val groups = listOf(opinion.positive, opinion.neutral, opinion.negative, opinion.unavailable)
        val reserveValues = mapOf(
            "emergency_fund" to Formatters.formatMoney(15_000.0, "$", lang),
            "safety_months" to Formatters.formatRatio(3.125, lang)
        )
        assertEquals(reserveValues.keys, opinion.neutral.filter { it.id in reserveValues }.map { it.id }.toSet())
        val sections = listOf(
            strings.positiveSectionTitle(opinion.positive.size),
            strings.neutralSectionTitle(opinion.neutral.size),
            strings.negativeSectionTitle(opinion.negative.size),
            strings.auditUnavailableSection(opinion.unavailable.size)
        )
        val items = groups.flatten()
        assertEquals(FinancialAssessmentId.values().map { it.stableId }.toSet(), items.map { it.id }.toSet())

        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides lang, LocalAppStrings provides strings) {
                MyApplicationTheme(darkTheme = false) {
                    Box(Modifier.width(360.dp)) {
                        AuditScoreScreen(inputData = input, metrics = metrics)
                    }
                }
            }
        }

        val list = composeRule.onNode(hasScrollAction())
        val header = hasAnyAncestor(hasTestTag("audit_score_header_card"))
        val title = composeRule.onNode(header and hasText(strings.scoresHeaderTitle), useUnmergedTree = true)
        val share = composeRule.onNodeWithTag("share_audit_button")
        title.assertIsDisplayed()
        share.assertIsDisplayed().assert(hasClickAction())
        assertTrue(title.getUnclippedBoundsInRoot().right <= share.getUnclippedBoundsInRoot().left)
        assertTextFits(title)
        composeRule.onNodeWithTag("score_gauge").assertIsDisplayed()
        composeRule.onNodeWithTag("audit_assessment_coverage")
            .assertTextEquals(strings.auditAssessmentCoverage(metrics.scores.coveragePercent))

        list.performScrollToIndex(1)
        composeRule.onNodeWithTag("auditor_opinion_card").assertIsDisplayed()
        for (tag in listOf("scores_breakdown_card", "scores_breakdown_title",
            "score_savings_rate", "score_safety_months", "score_debt_ratio", "score_cfs")) {
            composeRule.onNodeWithTag(tag, useUnmergedTree = true).assertDoesNotExist()
            composeRule.onNodeWithTag("${tag}_progress", useUnmergedTree = true).assertDoesNotExist()
        }
        composeRule.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo),
            useUnmergedTree = true
        ).assertCountEquals(0)
        val audit = hasAnyAncestor(hasTestTag("auditor_opinion_card"))
        for (text in listOf(
            strings.auditorOpinionSubtitle(9),
            strings.positiveBadgeText(opinion.positive.size),
            strings.neutralBadgeText(opinion.neutral.size),
            strings.negativeBadgeText(opinion.negative.size)
        )) {
            composeRule.onAllNodes(audit and hasText(text), useUnmergedTree = true).assertCountEquals(1)
        }

        var previousBottom = composeRule.onNodeWithTag("auditor_opinion_card").getUnclippedBoundsInRoot().top
        for ((index, group) in groups.withIndex()) {
            val section = composeRule.onNode(audit and hasText(sections[index]), useUnmergedTree = true)
            val sectionBounds = section.getUnclippedBoundsInRoot()
            assertTrue(sectionBounds.top >= previousBottom)
            previousBottom = sectionBounds.bottom
            for (item in group) {
                val tag = "audit_indicator_${item.id}"
                val card = composeRule.onNodeWithTag(tag, useUnmergedTree = true)
                val cardBounds = card.getUnclippedBoundsInRoot()
                assertTrue("$tag follows its section and previous items", cardBounds.top >= previousBottom)
                previousBottom = cardBounds.bottom
                composeRule.onAllNodes(hasTestTag(tag), useUnmergedTree = true).assertCountEquals(1)

                val expectedScore = metrics.scores.components.scoreOf(item.component.id)
                val scoreText = expectedScore?.let { strings.scoreSlashOutOfTen(it.toString()) } ?: strings.auditNoScore
                val child = hasAnyAncestor(hasTestTag(tag))
                val label = composeRule.onNode(child and hasTestTag("audit_item_title"), useUnmergedTree = true)
                    .assert(hasText(item.title, substring = true))
                val score = composeRule.onNode(child and hasTestTag("audit_item_score"), useUnmergedTree = true)
                    .assertTextEquals(scoreText)
                val labelBounds = label.getUnclippedBoundsInRoot()
                val scoreBounds = score.getUnclippedBoundsInRoot()
                assertTrue("$tag title and score do not overlap", labelBounds.right <= scoreBounds.left)
                assertTrue("$tag score stays inside the card", scoreBounds.right <= cardBounds.right)
                assertTextFits(label)
                assertTextFits(score)
                if (expectedScore == null) {
                    composeRule.onNode(child and hasText(item.text), useUnmergedTree = true).assertExists()
                }
                reserveValues[item.id]?.let { value ->
                    score.assertTextEquals(strings.scoreSlashOutOfTen("7"))
                    composeRule.onNode(child and hasText(value, substring = true), useUnmergedTree = true).assertExists()
                }
            }
        }
        composeRule.onNode(
            hasAnyAncestor(hasTestTag("audit_indicator_real_return")) and hasText(strings.auditForecastOnly),
            useUnmergedTree = true
        ).assertExists()
        list.performScrollToIndex(2)
        composeRule.onNodeWithTag("developer_disclaimer_card").assertIsDisplayed()
    }

    private fun assertTextFits(node: androidx.compose.ui.test.SemanticsNodeInteraction) {
        val semantics = node.fetchSemanticsNode()
        val layouts = mutableListOf<TextLayoutResult>()
        semantics.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts)
        val layout = layouts.single()
        assertTrue(!layout.didOverflowHeight)
        for (index in 0 until layout.lineCount) {
            assertTrue(!layout.isLineEllipsized(index))
            assertTrue(layout.getLineRight(index) - layout.getLineLeft(index) <= semantics.size.width + 0.5f)
        }
    }

    @Composable
    private fun testIndicator(text: String, status: AuditIndicatorStatus, id: FinancialAssessmentId, title: String = id.stableId) {
        val score = when (status) {
            AuditIndicatorStatus.POSITIVE -> 8
            AuditIndicatorStatus.NEUTRAL -> 6
            AuditIndicatorStatus.NEGATIVE -> 2
        }
        CompositionLocalProvider(LocalAppStrings provides StringsRu) {
            AuditOpinionIndicatorItem(AuditIndicatorAnalysis(FinancialAssessmentComponent(id, score), title, status, text))
        }
    }

    @Test
    fun `fallback icon depends only on status and ignores numbers debt words and embedded icons`() {
        val current = mutableStateOf(AuditIndicatorStatus.POSITIVE to "30")
        composeRule.setContent {
            testIndicator(current.value.second, current.value.first, FinancialAssessmentId.CFS)
        }
        for ((status, icon) in listOf(
            AuditIndicatorStatus.POSITIVE to "✅", AuditIndicatorStatus.NEUTRAL to "ℹ️", AuditIndicatorStatus.NEGATIVE to "⚠️"
        )) {
            for (text in listOf("30", "< 0", "долг", "debt", "value 🎉")) {
                composeRule.runOnIdle { current.value = status to text }
                val node = composeRule.onNodeWithTag("audit_indicator_cfs").fetchSemanticsNode()
                val displayed = node.config[SemanticsProperties.Text].joinToString(" ") { it.text }
                assertEquals("$icon cfs ${StringsRu.scoreSlashOutOfTen(when (status) {
                    AuditIndicatorStatus.POSITIVE -> "8"
                    AuditIndicatorStatus.NEUTRAL -> "6"
                    AuditIndicatorStatus.NEGATIVE -> "2"
                })} $text", displayed)
            }
        }
    }

    @Test
    fun `CFS indicator in analytics block displays leading icon on positive status`() {
        composeRule.setContent {
            testIndicator(
                text = "КФС 5..15 — Доходы от капитала могут приносить вам существенную прибавку. Инфляция все более значительно влияет на капитал",
                status = AuditIndicatorStatus.POSITIVE,
                id = FinancialAssessmentId.CFS
            )
        }

        val node = composeRule.onNodeWithTag("audit_indicator_cfs").fetchSemanticsNode()
        val textList = node.config.getOrElse(SemanticsProperties.Text) { emptyList() }
        val displayedText = textList.joinToString(" ") { it.text }

        assertTrue(
            "CFS indicator text '$displayedText' should start with an icon",
            displayedText.startsWith("✅")
        )
    }

    @Test
    fun `CFS indicator in analytics block displays alert icon when CFS is in debt`() {
        composeRule.setContent {
            testIndicator(
                text = "🚨 КФС < 0 — Вы в долгах",
                status = AuditIndicatorStatus.NEGATIVE,
                id = FinancialAssessmentId.CFS
            )
        }

        val node = composeRule.onNodeWithTag("audit_indicator_cfs").fetchSemanticsNode()
        val textList = node.config.getOrElse(SemanticsProperties.Text) { emptyList() }
        val displayedText = textList.joinToString(" ") { it.text }

        assertTrue(
            "CFS indicator text '$displayedText' should start with an alert icon",
            displayedText.startsWith("🚨")
        )
    }

    @Test
    fun `CFS indicator in analytics block displays warning icon when CFS is low capital`() {
        composeRule.setContent {
            testIndicator(
                text = "КФС 0.5..2 — Вы начали формировать свой финансовый капитал",
                status = AuditIndicatorStatus.NEGATIVE,
                id = FinancialAssessmentId.CFS
            )
        }

        val node = composeRule.onNodeWithTag("audit_indicator_cfs").fetchSemanticsNode()
        val textList = node.config.getOrElse(SemanticsProperties.Text) { emptyList() }
        val displayedText = textList.joinToString(" ") { it.text }

        assertTrue(
            "CFS indicator text '$displayedText' should start with a warning icon",
            displayedText.startsWith("⚠️")
        )
    }

    @Test
    fun `CFS indicator in analytics block displays info icon when CFS is neutral investing`() {
        composeRule.setContent {
            testIndicator(
                text = "КФС 2..5 — Вы можете начать заниматься долгосрочными инвестициями",
                status = AuditIndicatorStatus.NEUTRAL,
                id = FinancialAssessmentId.CFS
            )
        }

        val node = composeRule.onNodeWithTag("audit_indicator_cfs").fetchSemanticsNode()
        val textList = node.config.getOrElse(SemanticsProperties.Text) { emptyList() }
        val displayedText = textList.joinToString(" ") { it.text }

        assertTrue(
            "CFS indicator text '$displayedText' should start with info icon",
            displayedText.startsWith("ℹ️")
        )
    }

    @Test
    fun `CFS indicator preserves existing leading icon without duplication`() {
        val originalText = "✅ Чистый капитал (Собственные средства: 187 200,00 ₽): Положительный чистый баланс"
        composeRule.setContent {
            testIndicator(
                text = originalText,
                status = AuditIndicatorStatus.POSITIVE,
                id = FinancialAssessmentId.NET_WORTH,
                title = "Чистый капитал"
            )
        }

        val node = composeRule.onNodeWithTag("audit_indicator_net_worth").fetchSemanticsNode()
        val textList = node.config.getOrElse(SemanticsProperties.Text) { emptyList() }
        val displayedText = textList.joinToString(" ") { it.text }

        assertEquals(
            "✅ Чистый капитал ${StringsRu.scoreSlashOutOfTen("8")} (Собственные средства: 187 200,00 ₽): Положительный чистый баланс",
            displayedText
        )
    }

    @Test
    fun `cash flow indicator with zero cash flow displays warning icon and negative status`() {
        val input = com.example.data.model.FinancialInputData(
            monthlyIncome = 50_000.0,
            monthlyExpenses = 50_000.0
        )
        val metrics = com.example.domain.FinanceCalculator.calculate(input)
        val opinion = com.example.domain.AuditorAnalysisGenerator.generate(input, metrics, com.example.util.localization.AppLanguage.RU)
        val item = opinion.negative.first { it.id == "cash_flow" }

        composeRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides StringsRu) {
                AuditOpinionIndicatorItem(item)
            }
        }

        val node = composeRule.onNodeWithTag("audit_indicator_cash_flow").fetchSemanticsNode()
        val textList = node.config.getOrElse(SemanticsProperties.Text) { emptyList() }
        val displayedText = textList.joinToString(" ") { it.text }

        assertTrue(
            "Cash flow indicator text '$displayedText' should start with warning icon",
            displayedText.startsWith("⚠️")
        )
        assertTrue(
            "Cash flow indicator text should mention income equals expenses",
            displayedText.contains("доходы равны расходам")
        )
    }

    private fun assertOpinionExportAtCardBottom(indicators: List<AuditIndicatorAnalysis>) {
        composeRule.onAllNodes(hasTestTag("share_auditor_opinion_button"), useUnmergedTree = true)
            .assertCountEquals(0)

        composeRule.onAllNodes(hasTestTag("export_auditor_opinion_button"), useUnmergedTree = true)
            .assertCountEquals(1)
        val exportButton = composeRule.onNodeWithTag("export_auditor_opinion_button")
        exportButton
            .assertExists()
            .assert(hasClickAction())
            .assertHeightIsAtLeast(48.dp)
            .assert(hasAnyAncestor(hasTestTag("auditor_opinion_card")))
            .assertTextEquals(StringsRu.exportAuditorOpinionButtonText)

        val buttonBounds = exportButton.getUnclippedBoundsInRoot()
        val cardBounds = composeRule.onNodeWithTag("auditor_opinion_card").getUnclippedBoundsInRoot()
        indicators.forEach { item ->
            val textBounds = composeRule.onNodeWithTag("audit_indicator_${item.id}").getUnclippedBoundsInRoot()
            assertTrue(
                "Audit item '${item.id}' must be above the export button",
                textBounds.bottom <= buttonBounds.top
            )
        }
        assertTrue(
            "The export button must be the last element inside the opinion card",
            cardBounds.bottom >= buttonBounds.bottom && cardBounds.bottom - buttonBounds.bottom <= 17.dp
        )
    }

    @Test
    fun `export buttons retain their locations and share base data during FIRE simulation`() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = MainViewModel(application, LocalDate.of(2025, 1, 1))
        viewModel.dismissSampleDataNotice()
        viewModel.selectTab(AppTab.SCORES)
        val input = viewModel.inputData.value
        val metrics = viewModel.metrics.value
        viewModel.updateSimulation(extraSavings = 0.0, realReturnDelta = 1.0, expReduction = 0.0)
        assertTrue(viewModel.fireSimulation.value.isSimulating)
        assertNotEquals(metrics.realReturnPercent, viewModel.simulatedMetrics.value.realReturnPercent)
        val startedIntents = mutableListOf<Intent>()
        val recordingContext = object : ContextWrapper(ApplicationProvider.getApplicationContext<Context>()) {
            override fun startActivity(intent: Intent) {
                startedIntents += intent
            }
        }

        composeRule.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalContext provides recordingContext) {
                    FinanceApp(viewModel)
                }
            }
        }

        // В карточке оценки доступны раскрытие методики и прежняя иконка «Поделиться отчётом».
        composeRule.onNodeWithTag("audit_score_header_card").assertExists()
        assertTrue(metrics.scores.isComplete)
        composeRule.onNodeWithTag("audit_assessment_coverage").assertDoesNotExist()
        composeRule.onAllNodes(
            hasClickAction() and hasAnyAncestor(hasTestTag("audit_score_header_card")),
            useUnmergedTree = true
        ).assertCountEquals(2)
        composeRule.onNodeWithTag("assessment_methodology").assert(hasClickAction())
        composeRule.onNodeWithTag("share_audit_button")
            .assertExists()
            .assert(hasClickAction())
            .assertContentDescriptionEquals(StringsRu.scoresShareReportChooser)

        // «Экспорт оценки» и общая кнопка экспорта в карточке оценки не появились.
        composeRule.onAllNodes(
            hasText("Экспорт оценки", substring = true),
            useUnmergedTree = true
        ).assertCountEquals(0)
        composeRule.onAllNodes(
            hasTestTag("export_button") and hasAnyAncestor(hasTestTag("audit_score_header_card")),
            useUnmergedTree = true
        ).assertCountEquals(0)
        composeRule.onAllNodes(
            hasTestTag("export_auditor_opinion_button") and hasAnyAncestor(hasTestTag("audit_score_header_card")),
            useUnmergedTree = true
        ).assertCountEquals(0)

        // Действие иконки прежнее: текстовый отчёт об оценке через системный chooser.
        composeRule.onNodeWithTag("share_audit_button").performClick()
        val chooser = startedIntents.single()
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        assertEquals(StringsRu.scoresShareReportChooser, chooser.getStringExtra(Intent.EXTRA_TITLE))
        val sendIntent = requireNotNull(chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT))
        assertEquals(Intent.ACTION_SEND, sendIntent.action)
        assertEquals("text/plain", sendIntent.type)
        val statusDesc = FinancialAssessmentSummaryGenerator.generate(metrics.scores, input, metrics, AppLanguage.RU).text
        val expectedReport = AuditorAnalysisGenerator.generateScoreReport(input, metrics, AppLanguage.RU)
        val actualReport = requireNotNull(sendIntent.getStringExtra(Intent.EXTRA_TEXT))
        assertEquals(expectedReport, actualReport)
        assertEquals(statusDesc, actualReport.lines()[2])
        assertEquals(1, actualReport.windowed(statusDesc.length).count { it == statusDesc })
        assertTrue(actualReport.lines()[3].startsWith("• Денежный поток —"))
        val total = Formatters.formatScore(requireNotNull(metrics.scores.totalScore), AppLanguage.RU)
        val header = hasAnyAncestor(hasTestTag("audit_score_header_card"))
        val scoreBounds = composeRule.onNode(header and hasText(StringsRu.scoresTotalResult(total)), useUnmergedTree = true)
            .assertIsDisplayed().getUnclippedBoundsInRoot()
        val summaryBounds = composeRule.onNode(header and hasText(statusDesc), useUnmergedTree = true)
            .assertIsDisplayed().getUnclippedBoundsInRoot()
        assertEquals(
            "gap between the score and assessment summary",
            12f, (summaryBounds.top - scoreBounds.bottom).value, 0.5f
        )

        val auditList = composeRule.onNode(hasScrollAction())
        auditList.performScrollToNode(hasTestTag("auditor_opinion_card"))
        val opinion = AuditorAnalysisGenerator.generate(input, metrics, AppLanguage.RU)
        assertOpinionExportAtCardBottom(opinion.positive + opinion.neutral + opinion.negative + opinion.unavailable)
        composeRule.onNodeWithTag("export_auditor_opinion_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        val opinionChooser = composeRule.runOnIdle { startedIntents[1] }
        assertEquals(Intent.ACTION_CHOOSER, opinionChooser.action)
        assertEquals(StringsRu.shareAuditorOpinionChooser, opinionChooser.getStringExtra(Intent.EXTRA_TITLE))
        val opinionIntent = requireNotNull(opinionChooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT))
        assertEquals(Intent.ACTION_SEND, opinionIntent.action)
        assertEquals("text/plain", opinionIntent.type)
        val expectedOpinion = opinion.toFormattedShareText(input, metrics, AppLanguage.RU)
        assertEquals(expectedOpinion, opinionIntent.getStringExtra(Intent.EXTRA_TEXT))

        auditList.performScrollToNode(hasTestTag("developer_disclaimer_card"))
        composeRule.onAllNodes(hasTestTag("export_button"), useUnmergedTree = true)
            .assertCountEquals(0)

        composeRule.onNodeWithTag("nav_item_metrics").performClick()
        composeRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
            .performScrollToNode(hasTestTag("export_button"))
        composeRule.onNodeWithTag("export_button").assertIsDisplayed().performClick()
        val resultsChooser = composeRule.runOnIdle { startedIntents[2] }
        assertEquals(Intent.ACTION_CHOOSER, resultsChooser.action)
        assertEquals(StringsRu.exportChooserTitle, resultsChooser.getStringExtra(Intent.EXTRA_TITLE))
        val resultsIntent = requireNotNull(resultsChooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT))
        assertEquals(Intent.ACTION_SEND, resultsIntent.action)
        assertEquals("text/plain", resultsIntent.type)
        assertEquals(
            AuditorAnalysisGenerator.generateExportSummary(input, metrics, AppLanguage.RU),
            resultsIntent.getStringExtra(Intent.EXTRA_TEXT)
        )
    }
}
