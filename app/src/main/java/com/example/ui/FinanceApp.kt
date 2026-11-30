package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.ui.screens.AuditScoreScreen
import com.example.ui.screens.FireRetirementScreen
import com.example.ui.screens.FireSubtab
import com.example.ui.screens.InputDataScreen
import com.example.ui.screens.MetricsScreen
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ScoreColorEvaluator
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningYellow
import com.example.util.Formatters
import com.example.util.localization.LocalAppLanguage
import com.example.util.localization.LocalAppStrings
import com.example.util.localization.getAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceApp(viewModel: MainViewModel) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
    }
    val configuration = LocalConfiguration.current
    val systemLanguageCode = configuration.locales.get(0)?.language ?: configuration.locale.language
    LaunchedEffect(systemLanguageCode) {
        viewModel.updateLanguageFromSystem(systemLanguageCode)
    }

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val inputData by viewModel.inputData.collectAsStateWithLifecycle()
    val metrics by viewModel.metrics.collectAsStateWithLifecycle()
    val simulatedMetrics by viewModel.simulatedMetrics.collectAsStateWithLifecycle()
    val simulationState by viewModel.fireSimulation.collectAsStateWithLifecycle()
    val trajectory by viewModel.trajectory.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.userFeedbackMessage.collectAsStateWithLifecycle()
    val showSampleDataNotice by viewModel.showSampleDataNotice.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val tabStateHolder = rememberSaveableStateHolder()
    var selectedFireSubtab by rememberSaveable { mutableStateOf(FireSubtab.BASE) }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedbackMessage()
        }
    }

    val strings = getAppStrings(appLanguage)
    val tabs = AppTab.values()

    CompositionLocalProvider(
        LocalAppLanguage provides appLanguage,
        LocalAppStrings provides strings
    ) {
        Scaffold(
            // IME уменьшает весь Scaffold; NavigationBar получает уже потреблённые insets.
            modifier = Modifier.imePadding(),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    expandedHeight = TopAppBarDefaults.TopAppBarExpandedHeight *
                        LocalDensity.current.fontScale.coerceAtLeast(1f),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Whatshot,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    },
                    actions = {
                        // Quick Score Pill
                        val totalScore = metrics.scores.totalScore
                        val totalScoreTextColor = if (totalScore != null) {
                            ScoreColorEvaluator.getTotalScoreTextColor(totalScore)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        val totalScoreBg = if (totalScore != null) {
                            ScoreColorEvaluator.getTotalScoreContainerColor(totalScore)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = totalScoreBg,
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .testTag("topbar_score_badge")
                                .semantics {
                                    if (totalScore == null) contentDescription = strings.scoreUnavailable
                                }
                        ) {
                            Text(
                                text = totalScore?.let {
                                    strings.scoreSlashOutOfTen(Formatters.formatScore(it, lang = appLanguage))
                                } ?: strings.metricUnavailableValue,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = totalScoreTextColor
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.testTag("bottom_nav_bar")
                ) {
                    tabs.forEach { tab ->
                        val selected = currentTab == tab
                        val (filledIcon, outlinedIcon) = when (tab) {
                            AppTab.INPUT -> Icons.Filled.Calculate to Icons.Outlined.Calculate
                            AppTab.METRICS -> Icons.Filled.Equalizer to Icons.Outlined.Equalizer
                            AppTab.SCORES -> Icons.Filled.Grade to Icons.Outlined.Grade
                            AppTab.FIRE -> Icons.Filled.Whatshot to Icons.Outlined.Whatshot
                        }

                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) filledIcon else outlinedIcon,
                                    contentDescription = tab.localizedTitle(strings)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.localizedShortTitle(strings),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("nav_item_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Crossfade(
                targetState = currentTab,
                label = "tab_crossfade",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) { activeTab ->
                tabStateHolder.SaveableStateProvider(activeTab.name) {
                    when (activeTab) {
                        AppTab.INPUT -> InputDataScreen(
                            inputData = inputData,
                            metrics = metrics,
                            onUpdate = { transform -> viewModel.updateInputData(transform) },
                            onNavigateToMetrics = { viewModel.selectTab(AppTab.METRICS) }
                        )

                        AppTab.METRICS -> MetricsScreen(
                            inputData = inputData,
                            metrics = metrics
                        )

                        AppTab.SCORES -> AuditScoreScreen(
                            inputData = inputData,
                            metrics = metrics
                        )

                        AppTab.FIRE -> FireRetirementScreen(
                            inputData = inputData,
                            metrics = metrics,
                            simulatedMetrics = simulatedMetrics,
                            simulationState = simulationState,
                            trajectory = trajectory,
                            selectedSubtab = selectedFireSubtab,
                            onSelectSubtab = { selectedFireSubtab = it },
                            onUpdateSimulation = { extraSavings, returnDelta, expReduction ->
                                viewModel.updateSimulation(extraSavings, returnDelta, expReduction)
                            },
                            onToggleScenario = { scenarioId ->
                                viewModel.toggleScenario(scenarioId)
                            },
                            onResetSimulation = { viewModel.resetSimulation() }
                        )
                    }
                }
            }
        }

        if (showSampleDataNotice) {
            SampleDataNoticeDialog(
                message = strings.sampleDataNoticeMessage,
                confirmLabel = strings.sampleDataNoticeConfirm,
                onShown = viewModel::markSampleDataNoticeShown,
                onConfirm = viewModel::dismissSampleDataNotice
            )
        }
    }
}

@Composable
private fun SampleDataNoticeDialog(
    message: String,
    confirmLabel: String,
    onShown: () -> Unit,
    onConfirm: () -> Unit
) {
    LaunchedEffect(Unit) {
        onShown()
    }
    AlertDialog(
        onDismissRequest = onConfirm,
        text = { Text(text = message) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.testTag("sample_data_notice_confirm")
            ) {
                Text(text = confirmLabel)
            }
        },
        modifier = Modifier.testTag("sample_data_notice_dialog")
    )
}
