package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.example.data.model.TrajectoryPoint
import com.example.data.model.FireStatus
import com.example.domain.model.AuditIndicatorStatus
import com.example.ui.theme.AccentGold
import com.example.ui.theme.StatusColors
import com.example.ui.theme.SuccessGreen
import com.example.util.Formatters
import com.example.util.localization.LocalAppLanguage
import com.example.util.localization.LocalAppStrings
import kotlin.math.abs
import kotlin.math.roundToInt

internal class CapitalAxis(trajectory: List<TrajectoryPoint>) {
    val minCapital = minOf(0.0, trajectory.minOf { it.accumulatedCapital })
    val maxCapital = maxOf(0.0, trajectory.maxOf { maxOf(it.accumulatedCapital, it.requiredCapital) })
    private val span = (maxCapital - minCapital).takeIf { it > 0.0 } ?: 1.0

    fun y(capital: Double, height: Float): Float {
        val normalized = (capital - minCapital) / span
        return (height - normalized * (height - 10f).coerceAtLeast(0f)).toFloat()
    }
}

internal fun interpolateAccumulatedCapital(trajectory: List<TrajectoryPoint>, age: Double): Double? {
    if (trajectory.isEmpty()) return null
    val rightIndex = trajectory.indexOfFirst { it.age >= age }
    if (rightIndex == 0) return trajectory.first().accumulatedCapital
    if (rightIndex == -1) return trajectory.last().accumulatedCapital
    val left = trajectory[rightIndex - 1]
    val right = trajectory[rightIndex]
    if (age == right.age) return right.accumulatedCapital
    val fraction = (age - left.age) / (right.age - left.age)
    return left.accumulatedCapital + fraction * (right.accumulatedCapital - left.accumulatedCapital)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FireTrajectoryChart(
    trajectory: List<TrajectoryPoint>,
    yearsToRetire: Double,
    currentAge: Int,
    currencySymbol: String = "$",
    modifier: Modifier = Modifier,
    fireStatus: FireStatus
) {
    if (trajectory.isEmpty()) return

    val lang = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    val hasRetirement = fireStatus == FireStatus.REACHABLE || fireStatus == FireStatus.REACHED_NOW
    val axis = remember(trajectory) { CapitalAxis(trajectory) }
    val minAge = trajectory.first().age
    val maxAge = trajectory.last().age
    val ageRange = (maxAge - minAge).coerceAtLeast(1.0)
    val retireAge = currentAge + yearsToRetire
    var selectedIndex by remember(trajectory) { mutableIntStateOf(-1) }
    val selectedPoint = trajectory.getOrNull(selectedIndex)
    val minCapitalLabel = Formatters.formatMoneyEstimate(axis.minCapital, currencySymbol, lang)
    val maxCapitalLabel = Formatters.formatMoneyEstimate(axis.maxCapital, currencySymbol, lang)
    val zeroLabel = Formatters.formatMoneyEstimate(0.0, currencySymbol, lang)
    val axisLabelStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)

    fun describePoint(point: TrajectoryPoint): String = strings.fireChartDataPoint(
        Formatters.formatRatio(point.age, lang),
        Formatters.formatMoneyEstimate(point.accumulatedCapital, currencySymbol, lang),
        Formatters.formatMoneyEstimate(point.requiredCapital, currencySymbol, lang)
    )

    val selectedDescription = selectedPoint?.let(::describePoint)

    val chartDescription = buildString {
        append(strings.fireChartBaseForecast)
        append(" ")
        if (fireStatus == FireStatus.REACHED_NOW) {
            append(strings.fireReachedBaseText)
            append(". ")
        }
        append(strings.fireRetirementAgeLabel)
        append(" ")
        append(Formatters.formatFireRetirementAge(retireAge, fireStatus, lang).trimEnd('.'))
        append(". ")
        append(strings.fireChartAxes(
            Formatters.formatRatio(minAge, lang),
            Formatters.formatRatio(maxAge, lang),
            minCapitalLabel,
            maxCapitalLabel
        ))
        listOf(trajectory.first(), trajectory.last()).distinct().forEach { point ->
            append(" ")
            append(describePoint(point))
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("fire_trajectory_chart")
            .semantics {
                contentDescription = chartDescription
                selectedDescription?.let { stateDescription = it }
                if (trajectory.size > 1) {
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        selectedIndex.coerceAtLeast(0).toFloat(),
                        0f..trajectory.lastIndex.toFloat(),
                        steps = trajectory.size - 2
                    )
                    setProgress { index ->
                        selectedIndex = index.roundToInt().coerceIn(0, trajectory.lastIndex)
                        true
                    }
                }
            }
    ) {
        // Legend
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(SuccessGreen, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.fireChartAccumulated,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(AccentGold, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.fireChartRequired,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        Text(
            text = maxCapitalLabel,
            style = axisLabelStyle,
            modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
            val markerColor = MaterialTheme.colorScheme.onSurface
            val surfaceColor = MaterialTheme.colorScheme.surface
            val textMeasurer = rememberTextMeasurer()

            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .testTag("fire_trajectory_plot")
                    .pointerInput(trajectory) {
                        detectTapGestures { tap ->
                            val age = minAge + tap.x / size.width.coerceAtLeast(1) * ageRange
                            selectedIndex = trajectory.indices.minBy { abs(trajectory[it].age - age) }
                        }
                    }
            ) {
                val w = size.width
                val h = size.height

                // Draw horizontal grid lines
                for (step in 1..3) {
                    val y = h * (step / 4f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                fun getX(age: Double): Float {
                    return (((age - minAge) / ageRange) * w).toFloat().coerceIn(0f, w)
                }

                fun getY(capital: Double): Float = axis.y(capital, h)
                val zeroY = getY(0.0)

                // Accumulated capital path
                val accPath = Path()
                trajectory.forEachIndexed { index, point ->
                    val x = getX(point.age)
                    val y = getY(point.accumulatedCapital)
                    if (index == 0) accPath.moveTo(x, y) else accPath.lineTo(x, y)
                }

                // Draw filled gradient under accumulated capital
                val fillPath = Path().apply {
                    addPath(accPath)
                    lineTo(getX(maxAge), zeroY)
                    lineTo(0f, zeroY)
                    close()
                }
                drawPath(
                    path = fillPath,
                    color = SuccessGreen.copy(alpha = 0.12f)
                )

                if (axis.minCapital < 0.0) {
                    drawLine(markerColor.copy(alpha = 0.55f), Offset(0f, zeroY), Offset(w, zeroY), 1.dp.toPx())
                }

                // Draw accumulated stroke
                drawPath(
                    path = accPath,
                    color = SuccessGreen,
                    style = Stroke(width = 3.dp.toPx())
                )

                // Required capital path
                val reqPath = Path()
                trajectory.forEachIndexed { index, point ->
                    val x = getX(point.age)
                    val y = getY(point.requiredCapital)
                    if (index == 0) reqPath.moveTo(x, y) else reqPath.lineTo(x, y)
                }
                drawPath(
                    path = reqPath,
                    color = AccentGold,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                )

                // Draw retirement vertical mark if reachable
                if (hasRetirement) {
                    val retX = getX(retireAge)
                    drawLine(
                        color = markerColor.copy(alpha = 0.6f),
                        start = Offset(retX, 0f),
                        end = Offset(retX, h),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    )

                    // Highlight retirement point circle
                    val retirementCapital = interpolateAccumulatedCapital(trajectory, retireAge)
                    if (retirementCapital != null) {
                        val px = getX(retireAge)
                        val py = getY(retirementCapital)
                        drawCircle(
                            color = markerColor,
                            radius = 6.dp.toPx(),
                            center = Offset(px, py)
                        )
                    }
                }

                selectedPoint?.let { point ->
                    drawCircle(
                        color = markerColor,
                        radius = 4.dp.toPx(),
                        center = Offset(getX(point.age), getY(point.accumulatedCapital))
                    )
                }

                if (axis.minCapital < 0.0 && axis.maxCapital > 0.0) {
                    val label = textMeasurer.measure(zeroLabel, axisLabelStyle)
                    val x = (w - label.size.width).coerceAtLeast(0f)
                    val y = (zeroY - label.size.height).coerceIn(0f, (h - label.size.height).coerceAtLeast(0f))
                    val position = Offset(x, y)
                    drawRect(surfaceColor, position, Size(label.size.width.toFloat(), label.size.height.toFloat()))
                    drawText(label, topLeft = position)
                }
            }
        }

        if (axis.minCapital < 0.0) {
            Text(minCapitalLabel, style = axisLabelStyle, modifier = Modifier.padding(start = 16.dp, top = 4.dp))
        }

        // Axis labels
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, start = 4.dp, end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${minAge.toInt()} ${strings.fireChartYearsSuffix}",
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
            Text(
                text = if (hasRetirement) strings.fireChartFirePoint(Formatters.formatYears(retireAge, lang)) else strings.fireUnreachableText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (!hasRetirement) {
                        StatusColors.getTextColor(AuditIndicatorStatus.NEGATIVE)
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                ),
                modifier = Modifier.testTag("fire_chart_status_label")
            )
            Text(
                text = "${maxAge.toInt()} ${strings.fireChartYearsSuffix}",
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }

        if (selectedDescription != null) {
            Text(
                text = selectedDescription,
                style = axisLabelStyle,
                modifier = Modifier.padding(top = 4.dp).testTag("fire_chart_tooltip")
            )
        }
    }
}
