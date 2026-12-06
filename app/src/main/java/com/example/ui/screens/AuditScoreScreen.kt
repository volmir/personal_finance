package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.CalculatedMetrics
import com.example.data.model.FinancialInputData
import com.example.domain.AuditIndicatorAnalysis
import com.example.domain.AuditorAnalysisGenerator
import com.example.domain.FinancialAssessmentSummaryGenerator
import com.example.domain.FinancialMetricEvaluator
import com.example.domain.model.AuditIndicatorStatus
import com.example.domain.model.FinancialAssessmentGroup
import com.example.domain.model.FinancialAssessmentId
import com.example.ui.components.CollapsibleInfoCard
import com.example.ui.components.ScoreGauge
import com.example.ui.components.SecondaryActionButton
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ScoreColorEvaluator
import com.example.ui.theme.StatusColors
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningYellowBg
import com.example.util.Formatters
import com.example.util.localization.LocalAppLanguage
import com.example.util.localization.LocalAppStrings
import com.example.util.localization.assessmentCoverageExplanation
import java.text.NumberFormat

@Composable
fun AuditScoreScreen(
    inputData: FinancialInputData,
    metrics: CalculatedMetrics,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    val scores = metrics.scores
    val totalScore = scores.totalScore
    val summary = FinancialAssessmentSummaryGenerator.generate(scores, inputData, metrics, lang)
    val coverageExplanation = strings.assessmentCoverageExplanation(scores)
    var methodologyExpanded by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // Big Score Header Card
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("audit_score_header_card")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.scoresHeaderTitle,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = {
                                val reportText = AuditorAnalysisGenerator.generateScoreReport(inputData, metrics, lang)
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, reportText)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, strings.scoresShareReportChooser))
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("share_audit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = strings.scoresShareReportChooser,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (totalScore != null) {
                        ScoreGauge(
                            score = totalScore,
                            maxScore = 10.0,
                            size = 170.dp,
                            strokeWidth = 16.dp
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Text(
                        text = if (totalScore != null) {
                            strings.scoresTotalResult(Formatters.formatScore(totalScore, lang = lang))
                        } else {
                            strings.scoreUnavailable
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (totalScore != null) {
                                ScoreColorEvaluator.getTotalScoreTextColor(totalScore)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = summary.copy(notes = summary.notes - strings.assessmentSummaryNoteIncomplete).text,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    if (coverageExplanation != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = coverageExplanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("audit_assessment_coverage")
                        )
                    }
                    AssessmentMethodology(
                        expanded = methodologyExpanded,
                        onToggle = { methodologyExpanded = !methodologyExpanded }
                    )
                }
            }
        }

        // Recommendations Card (Аудиторское заключение по всем показателям)
        item {
            val opinion = AuditorAnalysisGenerator.generate(inputData, metrics, lang)

            val shareFullOpinion: () -> Unit = {
                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, opinion.toFormattedShareText(inputData, metrics, lang))
                    type = "text/plain"
                }
                context.startActivity(Intent.createChooser(sendIntent, strings.shareAuditorOpinionChooser))
            }

            val positiveTextColor = StatusColors.getTextColor(AuditIndicatorStatus.POSITIVE)
            val neutralTextColor = StatusColors.getTextColor(AuditIndicatorStatus.NEUTRAL)
            val negativeTextColor = StatusColors.getTextColor(AuditIndicatorStatus.NEGATIVE)

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auditor_opinion_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = strings.auditorOpinionTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = strings.auditorOpinionSubtitle(opinion.totalCount),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Быстрые плашки-счетчики по трем группам
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SuccessGreen.copy(alpha = 0.12f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = strings.positiveBadgeText(opinion.positive.size),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = positiveTextColor
                                    )
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = WarningYellowBg,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = strings.neutralBadgeText(opinion.neutral.size),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = neutralTextColor
                                    )
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AlertRed.copy(alpha = 0.12f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = strings.negativeBadgeText(opinion.negative.size),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = negativeTextColor
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 1. Позитивные показатели
                    Text(
                        text = strings.positiveSectionTitle(opinion.positive.size),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = positiveTextColor
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (opinion.positive.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.positiveEmptyText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            opinion.positive.forEach { item ->
                                AuditOpinionIndicatorItem(item)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. Нейтральные показатели
                    Text(
                        text = strings.neutralSectionTitle(opinion.neutral.size),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = neutralTextColor
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (opinion.neutral.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.neutralEmptyText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            opinion.neutral.forEach { item ->
                                AuditOpinionIndicatorItem(item)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3. Негативные показатели
                    Text(
                        text = strings.negativeSectionTitle(opinion.negative.size),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = negativeTextColor
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (opinion.negative.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SuccessGreen.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.20f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.negativeEmptyText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = positiveTextColor,
                                    fontWeight = FontWeight.Medium
                                ),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            opinion.negative.forEach { item ->
                                AuditOpinionIndicatorItem(item)
                            }
                        }
                    }

                    if (opinion.unavailable.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = strings.auditUnavailableSection(opinion.unavailable.size),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            opinion.unavailable.forEach { item -> AuditOpinionIndicatorItem(item) }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    SecondaryActionButton(
                        text = strings.exportAuditorOpinionButtonText,
                        onClick = shareFullOpinion,
                        icon = Icons.Default.Share,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("export_auditor_opinion_button")
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                CollapsibleInfoCard(
                    title = strings.fireAssumptionsTitle,
                    body = strings.fireAssumptionsBody(
                        Formatters.formatPercent(inputData.nominalReturnPercent, lang),
                        Formatters.formatPercent(inputData.inflationPercent, lang)
                    ),
                    leadingIcon = Icons.Outlined.Analytics,
                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                    testTag = "audit_assumptions_card"
                )

                CollapsibleInfoCard(
                    title = strings.disclaimerTitle,
                    body = strings.disclaimerText,
                    leadingIcon = Icons.Default.Info,
                    iconTint = MaterialTheme.colorScheme.primary,
                    testTag = "developer_disclaimer_card"
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AssessmentMethodology(expanded: Boolean, onToggle: () -> Unit) {
    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("assessment_methodology")
            .clickable(
                role = Role.Button,
                onClickLabel = if (expanded) strings.metricCardCollapse else strings.metricCardExpand,
                onClick = onToggle
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = strings.assessmentMethodologyTitle,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp)
        )
        Icon(
            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
    }

    if (expanded) {
        val percentFormat = NumberFormat.getPercentInstance(lang.locale)

        Column(
            modifier = Modifier.fillMaxWidth().testTag("assessment_methodology_body"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("assessment_methodology_table"),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    AssessmentWeightRow(
                        name = strings.assessmentMethodologyIndicatorLabel,
                        weight = strings.assessmentMethodologyWeightLabel,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .semantics { heading() }
                    )
                    for (group in FinancialAssessmentGroup.entries) {
                        val groupName = when (group) {
                            FinancialAssessmentGroup.BUDGET -> strings.assessmentGroupBudget
                            FinancialAssessmentGroup.RESERVE -> strings.assessmentGroupReserve
                            FinancialAssessmentGroup.DEBT -> strings.assessmentGroupDebt
                            FinancialAssessmentGroup.CAPITAL -> strings.assessmentGroupCapital
                        }
                        HorizontalDivider()
                        AssessmentWeightRow(
                            name = groupName,
                            weight = percentFormat.format(group.weightPercent / 100.0),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .semantics { heading() }
                        )
                        for (id in FinancialAssessmentId.entries.filter { it.group == group }) {
                            HorizontalDivider()
                            AssessmentWeightRow(
                                name = strings.assessmentIndicatorTitle(id),
                                weight = percentFormat.format(id.weightPercent / 100.0),
                                style = MaterialTheme.typography.bodySmall,
                                nameIndent = 8.dp
                            )
                        }
                    }
                }
            }
            Text(
                text = "${strings.auditRealReturnTitle} · ${strings.auditForecastOnly}",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = strings.assessmentMethodologyBody(
                    Formatters.formatScore(FinancialMetricEvaluator.ASSESSMENT_SCORE_CAP, lang),
                    FinancialMetricEvaluator.MIN_ASSESSMENT_COVERAGE_PERCENT
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AssessmentWeightRow(
    name: String,
    weight: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    nameIndent: Dp = 0.dp
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(name, style = style, modifier = Modifier.weight(1f).padding(start = nameIndent).alignByBaseline())
        Text(weight, style = style, modifier = Modifier.alignByBaseline())
    }
}

private val KNOWN_AUDIT_ICONS = listOf("✅", "ℹ️", "ℹ", "⚠️", "⚠", "🚨", "🎉", "📈", "⭐️", "📊", "💡", "📋")

@Composable
internal fun AuditOpinionIndicatorItem(item: AuditIndicatorAnalysis) {
    val strings = LocalAppStrings.current
    val (bgColor, borderColor) = when (item.status) {
        AuditIndicatorStatus.POSITIVE -> SuccessGreen.copy(alpha = 0.08f) to SuccessGreen.copy(alpha = 0.22f)
        AuditIndicatorStatus.NEUTRAL -> WarningYellowBg to AccentGold.copy(alpha = 0.28f)
        AuditIndicatorStatus.NEGATIVE -> AlertRed.copy(alpha = 0.08f) to AlertRed.copy(alpha = 0.25f)
        null -> MaterialTheme.colorScheme.surface to MaterialTheme.colorScheme.outlineVariant
    }

    val text = item.text.trimStart()
    val leadingIcon = KNOWN_AUDIT_ICONS.firstOrNull { text.startsWith(it) }
    val icon = leadingIcon ?: when (item.status) {
        AuditIndicatorStatus.POSITIVE -> "✅"
        AuditIndicatorStatus.NEUTRAL -> "ℹ️"
        AuditIndicatorStatus.NEGATIVE -> "⚠️"
        null -> ""
    }
    val body = if (leadingIcon != null) text.removePrefix(leadingIcon).trimStart() else text
    val afterTitle = body.removePrefix(item.title).trimStart()
    val description = if (afterTitle.startsWith("(") || afterTitle.startsWith(":")) {
        afterTitle.removePrefix(":").trimStart()
    } else {
        body.replaceFirst("(${item.title}: ", "(")
            .replaceFirst("(${item.title} : ", "(")
            .replaceFirst(" (${item.title})", "")
    }
    val score = item.component.score
    val scoreColor = if (score != null) StatusColors.getComponentScoreTextColor(score)
        else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audit_indicator_${item.id}")
            .semantics(mergeDescendants = true) {}
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (icon.isEmpty()) item.title else "$icon ${item.title}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f).alignByBaseline().testTag("audit_item_title")
                )
                Text(
                    text = score?.let { strings.scoreSlashOutOfTen(it.toString()) } ?: strings.auditNoScore,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = scoreColor,
                    modifier = Modifier.alignByBaseline().testTag("audit_item_score")
                )
            }
            Text(
                text = item.displayValue?.let { "$it · $description" } ?: description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (item.component.isForecastOnly) {
                Text(
                    text = strings.auditForecastOnly,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
