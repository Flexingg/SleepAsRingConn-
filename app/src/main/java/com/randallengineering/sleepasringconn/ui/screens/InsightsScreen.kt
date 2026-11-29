@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.randallengineering.sleepasringconn.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShieldMoon
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.randallengineering.sleepasringconn.analytics.DailySleepDebt
import com.randallengineering.sleepasringconn.analytics.PillarScore
import com.randallengineering.sleepasringconn.analytics.SleepDebtSummary
import com.randallengineering.sleepasringconn.analytics.SleepInsightsEngine
import com.randallengineering.sleepasringconn.analytics.SleepInsightsReport
import com.randallengineering.sleepasringconn.analytics.SleepPillar
import com.randallengineering.sleepasringconn.analytics.SleepSchedulePoint
import com.randallengineering.sleepasringconn.analytics.SleepSession
import com.randallengineering.sleepasringconn.analytics.SleepWeakPoint
import com.randallengineering.sleepasringconn.analytics.SocialJetlagSummary
import com.randallengineering.sleepasringconn.analytics.WeakPointSeverity
import com.randallengineering.sleepasringconn.data.AppDatabase
import com.randallengineering.sleepasringconn.data.SleepSessionManager
import com.randallengineering.sleepasringconn.goals.GoalEngine
import com.randallengineering.sleepasringconn.goals.GoalPreferences
import com.randallengineering.sleepasringconn.goals.GoalProgress
import com.randallengineering.sleepasringconn.goals.GoalStatus
import com.randallengineering.sleepasringconn.goals.GoalType
import com.randallengineering.sleepasringconn.goals.HealthTip
import com.randallengineering.sleepasringconn.goals.MilestoneBadge
import com.randallengineering.sleepasringconn.goals.TipSeverity
import com.randallengineering.sleepasringconn.ui.components.ExpressiveBounceEntrance
import com.randallengineering.sleepasringconn.ui.components.ExpressiveCircularWavyGauge
import com.randallengineering.sleepasringconn.ui.components.ExpressiveHeroCard
import com.randallengineering.sleepasringconn.ui.components.ExpressiveMorphingLoader
import com.randallengineering.sleepasringconn.ui.components.ExpressivePillToggleBar
import com.randallengineering.sleepasringconn.ui.components.ExpressiveScoreBadge
import com.randallengineering.sleepasringconn.ui.components.ExpressiveSectionHeader
import com.randallengineering.sleepasringconn.ui.components.ExpressiveShapeIconBadge
import com.randallengineering.sleepasringconn.ui.components.ExpressiveTonalCard
import com.randallengineering.sleepasringconn.ui.components.ExpressiveWavyProgress
import com.randallengineering.sleepasringconn.ui.theme.AwakeSleepOrange
import com.randallengineering.sleepasringconn.ui.theme.DeepSleepBlue
import com.randallengineering.sleepasringconn.ui.theme.LightSleepTeal
import com.randallengineering.sleepasringconn.ui.theme.LocalSemanticColors
import com.randallengineering.sleepasringconn.ui.theme.RemSleepCyan
import com.randallengineering.sleepasringconn.ui.theme.SleepPurple
import com.randallengineering.sleepasringconn.ui.theme.StepsGreen
import com.randallengineering.sleepasringconn.ui.theme.SunriseCoral
import com.randallengineering.sleepasringconn.ui.theme.SunriseGold
import com.randallengineering.sleepasringconn.ui.theme.TempAmber
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    onOpenSessionInSleepTab: (Long) -> Unit = {}
) {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }

    var selectedSubTab by remember { mutableIntStateOf(0) }
    var goalsRefreshKey by remember { mutableIntStateOf(0) }
    var showResetGoalsDialog by remember { mutableStateOf(false) }

    val now = remember { System.currentTimeMillis() }
    val thirtyDaysAgo = remember(now) { now - 30L * 24 * 60 * 60 * 1000L }

    val epochsFlow = remember(thirtyDaysAgo) { database.epochDao().getEpochsSinceFlow(thirtyDaysAgo) }
    val sessionsFlow = remember { database.sleepSessionDao().getAllSessions() }
    val statusLogsFlow = remember(thirtyDaysAgo) { database.deviceStatusDao().getStatusLogsSinceFlow(thirtyDaysAgo) }

    val epochEntities by epochsFlow.collectAsState(initial = emptyList())
    val dbSessions by sessionsFlow.collectAsState(initial = emptyList())
    val statusLogs by statusLogsFlow.collectAsState(initial = emptyList())

    var allSessions by remember { mutableStateOf<List<SleepSession>>(emptyList()) }
    LaunchedEffect(epochEntities) {
        withContext(Dispatchers.Default) {
            allSessions = SleepSessionManager.getProcessedSessions(
                context = context,
                epochEntities = epochEntities,
                persist = true
            )
        }
    }

    val targetSleepHours = remember(goalsRefreshKey) {
        GoalPreferences.getTarget(context, GoalType.SLEEP_DURATION)
    }
    val targetBedtimeHour = remember(goalsRefreshKey) {
        GoalPreferences.getTarget(context, GoalType.BEDTIME_CONSISTENCY)
    }

    val insightsReport = remember(allSessions, goalsRefreshKey) {
        SleepInsightsEngine.analyzeWithPreferences(context, allSessions)
    }

    val goalEvalResult by produceState<GoalEngine.EvaluationResult?>(
        initialValue = null,
        epochEntities,
        dbSessions,
        statusLogs,
        goalsRefreshKey
    ) {
        value = withContext(Dispatchers.Default) {
            GoalEngine.evaluate(context, epochEntities, dbSessions, statusLogs)
        }
    }

    val modeOptions = remember {
        listOf(
            "Weak Points" to Icons.Rounded.AutoAwesome,
            "Trends" to Icons.AutoMirrored.Rounded.ShowChart,
            "Goals" to Icons.Rounded.Flag,
            "Vitals" to Icons.Rounded.MonitorHeart
        )
    }

    val headerBlock: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Sleep Insights",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Weak points, trends, goals & vitals",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (selectedSubTab == 2) {
                    FilledTonalIconButton(
                        onClick = { showResetGoalsDialog = true }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = "Reset Defaults"
                        )
                    }
                }
            }

            ExpressivePillToggleBar(
                options = modeOptions,
                selectedIndex = selectedSubTab,
                onSelected = { selectedSubTab = it }
            )
        }
    }

    if (showResetGoalsDialog) {
        AlertDialog(
            onDismissRequest = { showResetGoalsDialog = false },
            title = { Text("Reset Goal Targets") },
            text = { Text("Reset all goal targets to defaults?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        GoalPreferences.resetToDefaults(context)
                        goalsRefreshKey++
                        showResetGoalsDialog = false
                        Toast.makeText(context, "Goal targets reset to defaults", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetGoalsDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    AnimatedContent(
        targetState = selectedSubTab,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        transitionSpec = {
            val forward = targetState > initialState
            (slideInHorizontally(
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
            ) { width -> if (forward) width / 4 else -width / 4 } + fadeIn()) togetherWith
                (slideOutHorizontally(
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                ) { width -> if (forward) -width / 5 else width / 5 } + fadeOut())
        },
        label = "insights_subtab_transition"
    ) { tabIndex ->
        when (tabIndex) {
            0 -> WeakPointsSubView(
                report = insightsReport,
                headerContent = headerBlock
            )
            1 -> LongitudinalTrendsSubView(
                allSessions = allSessions,
                report = insightsReport,
                targetSleepHours = targetSleepHours,
                targetBedtimeHour = targetBedtimeHour,
                onOpenSessionInSleepTab = onOpenSessionInSleepTab,
                headerContent = headerBlock
            )
            2 -> GoalsSubView(
                evalResult = goalEvalResult,
                onGoalTargetChanged = { goalsRefreshKey++ },
                headerContent = headerBlock
            )
            else -> InsightsVitalsSection(
                headerContent = headerBlock
            )
        }
    }
}

// ============================================================================
// SUB-VIEW 0: WEAK POINTS & SLEEP QUALITY DIAGNOSTICS
// ============================================================================

@Composable
private fun WeakPointsSubView(
    report: SleepInsightsReport,
    headerContent: @Composable () -> Unit
) {
    val bottomNavPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 104.dp
    val sem = LocalSemanticColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomNavPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "wp_header") {
            headerContent()
        }

        // 1. Sleep Readiness Hero Card
        item(key = "wp_hero") {
            ExpressiveBounceEntrance(delayMillis = 0) {
                SleepReadinessHeroCard(report = report)
            }
        }

        if (report.analyzedNightsCount == 0) {
            item(key = "wp_empty") {
                ExpressiveTonalCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExpressiveShapeIconBadge(
                            icon = Icons.Rounded.Bedtime,
                            contentDescription = null,
                            tint = sem.sleep,
                            containerColor = sem.sleep.copy(alpha = 0.16f),
                            polygon = MaterialShapes.Cookie9Sided,
                            size = 58.dp,
                            iconSize = 28.dp
                        )
                        Text(
                            text = "Waiting for Overnight Data",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Once your RingConn ring records an overnight sleep session, your 5-pillar radar, weak-point diagnostics, and 7-day sleep debt balance will light up here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // 2. 5-Pillar Sleep Quality Radar & Bars Card
            item(key = "wp_radar") {
                ExpressiveBounceEntrance(delayMillis = 50) {
                    FivePillarRadarCard(pillars = report.pillars)
                }
            }

            // 3. Identified Weak Points Section
            item(key = "wp_weakpoints_header") {
                ExpressiveSectionHeader(
                    title = "Identified Weak Points",
                    subtitle = if (report.weakPoints.isEmpty()) {
                        "Every pillar is above target thresholds"
                    } else {
                        "${report.weakPoints.size} diagnostic finding${if (report.weakPoints.size == 1) "" else "s"} prioritized by impact"
                    }
                )
            }

            if (report.weakPoints.isEmpty()) {
                item(key = "wp_no_weakpoints") {
                    ExpressiveBounceEntrance(delayMillis = 80) {
                        NoWeakPointsCelebrationCard(analyzedNights = report.analyzedNightsCount)
                    }
                }
            } else {
                items(
                    items = report.weakPoints,
                    key = { "wp_${it.id}" }
                ) { weakPoint ->
                    ExpressiveBounceEntrance(delayMillis = 80) {
                        WeakPointDiagnosticCard(weakPoint = weakPoint)
                    }
                }
            }

            // 4. 7-Day Sleep Debt & Surplus Visual Card
            item(key = "wp_debt") {
                ExpressiveBounceEntrance(delayMillis = 120) {
                    SleepDebtVisualCard(debtSummary = report.debtSummary)
                }
            }

            // 5. Weekday vs Weekend Social Jetlag Card
            item(key = "wp_jetlag") {
                ExpressiveBounceEntrance(delayMillis = 160) {
                    SocialJetlagCard(socialJetlag = report.socialJetlag)
                }
            }
        }
    }
}

@Composable
private fun SleepReadinessHeroCard(report: SleepInsightsReport) {
    val sem = LocalSemanticColors.current
    val (accentColor, badgeContainer) = when {
        report.analyzedNightsCount == 0 -> sem.sleep to MaterialTheme.colorScheme.primaryContainer
        report.overallReadinessScore >= 85 -> sem.steps to sem.steps.copy(alpha = 0.18f)
        report.overallReadinessScore >= 65 -> sem.temp to sem.temp.copy(alpha = 0.18f)
        else -> sem.sunriseCoral to sem.sunriseCoral.copy(alpha = 0.18f)
    }

    ExpressiveHeroCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveScoreBadge(
                    score = report.overallReadinessScore,
                    label = "Readiness",
                    accentColor = accentColor,
                    containerColor = badgeContainer,
                    size = 110.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = if (report.analyzedNightsCount == 0) {
                                "No Nights Analyzed"
                            } else {
                                "${report.analyzedNightsCount} Night${if (report.analyzedNightsCount == 1) "" else "s"} Analyzed"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = report.verdictTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = report.verdictSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (report.strongestPillar != null || report.weakestPillar != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    report.strongestPillar?.let { strongest ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            color = sem.steps.copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = sem.steps,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Strongest: ${strongest.pillar.shortTitle} (${strongest.score})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = sem.steps,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    report.weakestPillar?.let { weakest ->
                        val focusColor = if (weakest.score >= 80) sem.temp else sem.sunriseCoral
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            color = focusColor.copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Flag,
                                    contentDescription = null,
                                    tint = focusColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Focus: ${weakest.pillar.shortTitle} (${weakest.score})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = focusColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FivePillarRadarCard(pillars: List<PillarScore>) {
    if (pillars.isEmpty()) return

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "5-Pillar Sleep Quality Profile",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Balance across duration, timing, stages, continuity & recovery",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            PillarRadarCanvas(
                pillars = pillars,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                pillars.forEach { pillar ->
                    val scoreColor = pillarScoreColor(pillar.score)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                ExpressiveShapeIconBadge(
                                    icon = pillarIcon(pillar.pillar),
                                    contentDescription = pillar.pillar.title,
                                    tint = scoreColor,
                                    containerColor = scoreColor.copy(alpha = 0.16f),
                                    polygon = MaterialShapes.Cookie4Sided,
                                    size = 34.dp,
                                    iconSize = 18.dp
                                )
                                Column {
                                    Text(
                                        text = pillar.pillar.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${pillar.summaryMetric} · ${pillar.statusLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = scoreColor.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "${pillar.score}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = scoreColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }

                        ExpressiveWavyProgress(
                            progress = pillar.score / 100f,
                            color = scoreColor,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PillarRadarCanvas(
    pillars: List<PillarScore>,
    modifier: Modifier = Modifier
) {
    val textMeasurer: TextMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
    val scoreStyle = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.ExtraBold,
        fontFeatureSettings = "tnum"
    )
    val ringStrokeColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    val spokeColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    var triggerAnim by remember { mutableStateOf(false) }
    LaunchedEffect(pillars) {
        triggerAnim = true
    }

    val sem = LocalSemanticColors.current
    val pillarDotColors = pillars.map { pillarScoreColor(it.score) }
    val animatedFractions = pillars.mapIndexed { idx, pillar ->
        val anim by animateFloatAsState(
            targetValue = if (triggerAnim) (pillar.score / 100f).coerceIn(0.08f, 1f) else 0.08f,
            animationSpec = spring(
                dampingRatio = 0.62f,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "radar_radius_$idx"
        )
        anim
    }

    Canvas(modifier = modifier) {
        val count = pillars.size
        if (count < 3) return@Canvas

        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = (size.minDimension / 2f) - 42.dp.toPx()
        if (maxRadius <= 12f) return@Canvas

        val angleStep = (2.0 * PI) / count
        val startAngle = -PI / 2.0

        // Concentric guide pentagons at 25%, 50%, 75%, 100%
        listOf(0.25f, 0.50f, 0.75f, 1.0f).forEach { level ->
            val guidePath = Path()
            for (i in 0 until count) {
                val angle = startAngle + i * angleStep
                val r = maxRadius * level
                val pt = Offset(
                    x = center.x + (r * cos(angle)).toFloat(),
                    y = center.y + (r * sin(angle)).toFloat()
                )
                if (i == 0) guidePath.moveTo(pt.x, pt.y) else guidePath.lineTo(pt.x, pt.y)
            }
            guidePath.close()
            drawPath(
                path = guidePath,
                color = ringStrokeColor,
                style = Stroke(width = if (level == 1f) 1.5.dp.toPx() else 1.dp.toPx())
            )
        }

        // Radial spokes
        for (i in 0 until count) {
            val angle = startAngle + i * angleStep
            val outer = Offset(
                x = center.x + (maxRadius * cos(angle)).toFloat(),
                y = center.y + (maxRadius * sin(angle)).toFloat()
            )
            drawLine(
                color = spokeColor,
                start = center,
                end = outer,
                strokeWidth = 1.dp.toPx()
            )
        }

        // Data polygon
        val dataPath = Path()
        val vertices = mutableListOf<Offset>()
        for (i in 0 until count) {
            val angle = startAngle + i * angleStep
            val r = maxRadius * animatedFractions[i]
            val pt = Offset(
                x = center.x + (r * cos(angle)).toFloat(),
                y = center.y + (r * sin(angle)).toFloat()
            )
            vertices.add(pt)
            if (i == 0) dataPath.moveTo(pt.x, pt.y) else dataPath.lineTo(pt.x, pt.y)
        }
        dataPath.close()

        drawPath(
            path = dataPath,
            brush = Brush.radialGradient(
                colors = listOf(
                    secondaryColor.copy(alpha = 0.42f),
                    primaryColor.copy(alpha = 0.24f)
                ),
                center = center,
                radius = maxRadius
            )
        )
        drawPath(
            path = dataPath,
            color = primaryColor,
            style = Stroke(
                width = 2.6.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Vertex dots and outer axis labels
        vertices.forEachIndexed { i, pt ->
            val pillar = pillars[i]
            val dotColor = pillarDotColors[i]
            drawCircle(
                color = dotColor,
                radius = 5.5.dp.toPx(),
                center = pt
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = 2.2.dp.toPx(),
                center = pt
            )

            val angle = startAngle + i * angleStep
            val labelRadius = maxRadius + 24.dp.toPx()
            val labelAnchor = Offset(
                x = center.x + (labelRadius * cos(angle)).toFloat(),
                y = center.y + (labelRadius * sin(angle)).toFloat()
            )

            val titleLayout = textMeasurer.measure(
                text = pillar.pillar.shortTitle,
                style = labelStyle
            )
            val scoreLayout = textMeasurer.measure(
                text = "${pillar.score}",
                style = scoreStyle.copy(color = dotColor)
            )
            val blockWidth = maxOf(titleLayout.size.width, scoreLayout.size.width)
            val blockHeight = titleLayout.size.height + scoreLayout.size.height

            val drawX = (labelAnchor.x - blockWidth / 2f).coerceIn(0f, (size.width - blockWidth).coerceAtLeast(0f))
            val drawY = (labelAnchor.y - blockHeight / 2f).coerceIn(0f, (size.height - blockHeight).coerceAtLeast(0f))

            drawText(
                textLayoutResult = titleLayout,
                topLeft = Offset(
                    x = drawX + (blockWidth - titleLayout.size.width) / 2f,
                    y = drawY
                )
            )
            drawText(
                textLayoutResult = scoreLayout,
                topLeft = Offset(
                    x = drawX + (blockWidth - scoreLayout.size.width) / 2f,
                    y = drawY + titleLayout.size.height
                )
            )
        }
    }
}

@Composable
private fun NoWeakPointsCelebrationCard(analyzedNights: Int) {
    val sem = LocalSemanticColors.current
    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = sem.steps.copy(alpha = 0.14f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.EmojiEvents,
                contentDescription = "No Major Weak Points",
                tint = sem.steps,
                containerColor = sem.steps.copy(alpha = 0.22f),
                polygon = MaterialShapes.Sunny,
                size = 62.dp,
                iconSize = 30.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "No Major Weak Points Detected",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "All 5 sleep pillars are performing well across your last $analyzedNights night${if (analyzedNights == 1) "" else "s"}!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun WeakPointDiagnosticCard(weakPoint: SleepWeakPoint) {
    val sem = LocalSemanticColors.current
    val severityColor = when (weakPoint.severity) {
        WeakPointSeverity.CRITICAL -> sem.sunriseCoral
        WeakPointSeverity.MODERATE -> sem.temp
        WeakPointSeverity.MILD -> sem.sleep
    }

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = severityColor.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = weakPoint.severity.label.uppercase(Locale.US),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = severityColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = weakPoint.pillar.shortTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = severityColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = weakPoint.metricDelta,
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = severityColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                text = weakPoint.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = weakPoint.explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    ExpressiveShapeIconBadge(
                        icon = Icons.Rounded.TipsAndUpdates,
                        contentDescription = "Tonight's Action",
                        tint = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        polygon = MaterialShapes.Cookie4Sided,
                        size = 32.dp,
                        iconSize = 17.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Tonight's Action",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = weakPoint.actionableTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SleepDebtVisualCard(debtSummary: SleepDebtSummary) {
    val sem = LocalSemanticColors.current
    val isDebt = debtSummary.cumulativeDebtMinutes > 0
    val badgeColor = when {
        debtSummary.cumulativeDebtMinutes >= 90 -> sem.sunriseCoral
        debtSummary.cumulativeDebtMinutes > 0 -> sem.temp
        else -> sem.steps
    }
    val badgeText = if (isDebt) {
        "-${formatMinutesHm(debtSummary.cumulativeDebtMinutes)} debt"
    } else if (debtSummary.cumulativeDebtMinutes < 0) {
        "+${formatMinutesHm(abs(debtSummary.cumulativeDebtMinutes))} surplus"
    } else {
        "On target"
    }

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "7-Day Sleep Debt & Surplus",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${debtSummary.statusLabel} · Avg %.1fh vs %.1fh target".format(
                            Locale.US,
                            debtSummary.averageHours,
                            debtSummary.targetHours
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = badgeColor.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (debtSummary.dailyEntries.isNotEmpty()) {
                SleepDebtSignedBarChart(
                    entries = debtSummary.dailyEntries,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                )
            }
        }
    }
}

@Composable
private fun SleepDebtSignedBarChart(
    entries: List<DailySleepDebt>,
    modifier: Modifier = Modifier
) {
    val sem = LocalSemanticColors.current
    val textMeasurer = rememberTextMeasurer()
    val axisLabelStyle = MaterialTheme.typography.labelSmall.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontFeatureSettings = "tnum"
    )
    val deltaLabelStyle = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        fontFeatureSettings = "tnum"
    )
    val baselineColor = MaterialTheme.colorScheme.outline

    val maxAbsDelta = (entries.maxOfOrNull { abs(it.deltaMinutes) } ?: 60).coerceAtLeast(60).toFloat()

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = 10.dp, vertical = 12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val topPad = 18.dp.toPx()
            val bottomPad = 24.dp.toPx()
            val plotHeight = (size.height - topPad - bottomPad).coerceAtLeast(20f)
            val zeroY = topPad + plotHeight / 2f
            val halfSpan = plotHeight / 2f

            // Zero target baseline (dashed)
            drawLine(
                color = baselineColor.copy(alpha = 0.7f),
                start = Offset(0f, zeroY),
                end = Offset(size.width, zeroY),
                strokeWidth = 1.4.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )

            val slotWidth = size.width / entries.size.coerceAtLeast(1)
            val minBarW = 14.dp.toPx()
            val maxBarW = 34.dp.toPx().coerceAtLeast(minBarW)
            val barWidth = (slotWidth * 0.56f).coerceIn(minBarW, maxBarW)
            val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())

            entries.forEachIndexed { idx, entry ->
                val centerX = slotWidth * idx + slotWidth / 2f
                val leftX = centerX - barWidth / 2f
                val ratio = (abs(entry.deltaMinutes) / maxAbsDelta).coerceIn(0f, 1f)
                val barHeight = (ratio * halfSpan).coerceAtLeast(4.dp.toPx())
                val isSurplus = entry.deltaMinutes >= 0
                val barColor = if (isSurplus) StepsGreen else SunriseCoral
                val textColor = if (isSurplus) sem.steps else sem.sunriseCoral

                val topY = if (isSurplus) zeroY - barHeight else zeroY
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(leftX, topY),
                    size = Size(barWidth, barHeight),
                    cornerRadius = corner
                )

                val deltaStr = if (entry.deltaMinutes >= 0) {
                    "+${entry.deltaMinutes}m"
                } else {
                    "${entry.deltaMinutes}m"
                }
                val deltaLayout = textMeasurer.measure(
                    text = deltaStr,
                    style = deltaLabelStyle.copy(color = textColor)
                )
                val deltaY = if (isSurplus) {
                    (topY - deltaLayout.size.height - 2.dp.toPx()).coerceAtLeast(0f)
                } else {
                    (zeroY + barHeight + 2.dp.toPx()).coerceAtMost(
                        (size.height - bottomPad - deltaLayout.size.height).coerceAtLeast(0f)
                    )
                }
                drawText(
                    textLayoutResult = deltaLayout,
                    topLeft = Offset(
                        x = (centerX - deltaLayout.size.width / 2f).coerceIn(
                            0f,
                            (size.width - deltaLayout.size.width).coerceAtLeast(0f)
                        ),
                        y = deltaY
                    )
                )

                val dayLayout = textMeasurer.measure(
                    text = entry.dayLabel.take(3),
                    style = axisLabelStyle
                )
                drawText(
                    textLayoutResult = dayLayout,
                    topLeft = Offset(
                        x = (centerX - dayLayout.size.width / 2f).coerceIn(
                            0f,
                            (size.width - dayLayout.size.width).coerceAtLeast(0f)
                        ),
                        y = (size.height - dayLayout.size.height).coerceAtLeast(0f)
                    )
                )
            }
        }
    }
}

@Composable
private fun SocialJetlagCard(socialJetlag: SocialJetlagSummary) {
    val sem = LocalSemanticColors.current
    val absShift = abs(socialJetlag.socialJetlagMinutes)
    val jetlagColor = when {
        !socialJetlag.hasEnoughData -> MaterialTheme.colorScheme.onSurfaceVariant
        absShift >= 90 -> sem.sunriseCoral
        absShift >= 45 -> sem.temp
        else -> sem.steps
    }

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveShapeIconBadge(
                    icon = Icons.Rounded.Schedule,
                    contentDescription = "Social Jetlag",
                    tint = sem.sleep,
                    containerColor = sem.sleep.copy(alpha = 0.16f),
                    polygon = MaterialShapes.Cookie6Sided
                )
                Column {
                    Text(
                        text = "Weekday vs Weekend Rhythm",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Social jetlag measures weekend circadian drift",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "WEEKDAYS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (socialJetlag.weekdayAvgHours > 0f) {
                                "%.1fh".format(Locale.US, socialJetlag.weekdayAvgHours)
                            } else "--",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (socialJetlag.weekdayAvgBedtimeHour > 0f) {
                                "Bed ${formatWrappedClock(socialJetlag.weekdayAvgBedtimeHour)}"
                            } else "No weekday data",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (socialJetlag.weekdayAvgScore > 0) "Score ${socialJetlag.weekdayAvgScore}" else "Score --",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "WEEKENDS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = if (socialJetlag.weekendAvgHours > 0f) {
                                "%.1fh".format(Locale.US, socialJetlag.weekendAvgHours)
                            } else "--",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (socialJetlag.weekendAvgBedtimeHour > 0f) {
                                "Bed ${formatWrappedClock(socialJetlag.weekendAvgBedtimeHour)}"
                            } else "No weekend data",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (socialJetlag.weekendAvgScore > 0) "Score ${socialJetlag.weekendAvgScore}" else "Score --",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = jetlagColor.copy(alpha = 0.16f),
                modifier = Modifier.fillMaxWidth()
            ) {
                val meterText = if (socialJetlag.hasEnoughData) {
                    val dir = if (socialJetlag.socialJetlagMinutes >= 0) "later" else "earlier"
                    "${absShift}m weekend shift ($dir)"
                } else {
                    "Sync more weekday & weekend nights to measure social jetlag"
                }
                Text(
                    text = meterText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = jetlagColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

// ============================================================================
// SUB-VIEW 1: LONGITUDINAL SLEEP TRENDS
// ============================================================================

@Composable
private fun LongitudinalTrendsSubView(
    allSessions: List<SleepSession>,
    report: SleepInsightsReport,
    targetSleepHours: Float,
    targetBedtimeHour: Float,
    onOpenSessionInSleepTab: (Long) -> Unit,
    headerContent: @Composable () -> Unit
) {
    val overnightSessions = remember(allSessions) { allSessions.filter { !it.isNap } }
    val chronologicalOvernight = remember(overnightSessions) { overnightSessions.reversed() }
    val bottomNavPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 104.dp
    val sem = LocalSemanticColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomNavPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "trends_header") {
            headerContent()
        }

        if (allSessions.isEmpty()) {
            item(key = "trends_empty") {
                ExpressiveHeroCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExpressiveShapeIconBadge(
                            icon = Icons.AutoMirrored.Rounded.ShowChart,
                            contentDescription = null,
                            tint = sem.sleep,
                            containerColor = sem.sleep.copy(alpha = 0.16f),
                            polygon = MaterialShapes.Cookie9Sided,
                            size = 60.dp,
                            iconSize = 30.dp
                        )
                        Text(
                            text = "No Sleep Trends Yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Wear your RingConn ring overnight to build longitudinal sleep timing, stage, and recovery charts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // 1. Multi-Night Overview Card
            item(key = "trends_overview") {
                ExpressiveBounceEntrance(delayMillis = 0) {
                    MultiNightOverviewCard(overnightSessions = overnightSessions)
                }
            }

            // 2. Bedtime & Wake Consistency Band Chart
            if (report.schedulePoints.isNotEmpty()) {
                item(key = "trends_schedule_band") {
                    ExpressiveBounceEntrance(delayMillis = 50) {
                        BedtimeWakeBandCard(
                            schedulePoints = report.schedulePoints,
                            targetBedtimeHour = targetBedtimeHour
                        )
                    }
                }
            }

            // 3. Sleep Duration & Stages Stacked Bar Chart
            if (chronologicalOvernight.isNotEmpty()) {
                item(key = "trends_stacked_bars") {
                    ExpressiveBounceEntrance(delayMillis = 90) {
                        SleepDurationStackedCard(
                            sessions = chronologicalOvernight,
                            targetSleepHours = targetSleepHours
                        )
                    }
                }

                // 4. Sleep Score Progression Chart
                item(key = "trends_score_progression") {
                    ExpressiveBounceEntrance(delayMillis = 120) {
                        SleepScoreProgressionCard(sessions = chronologicalOvernight)
                    }
                }

                // 5. Resting HR Floor & Peak HRV Dual Trend Chart
                item(key = "trends_vitals_dual") {
                    ExpressiveBounceEntrance(delayMillis = 150) {
                        RestingHrAndHrvDualCard(sessions = chronologicalOvernight)
                    }
                }
            }

            // 6. Recorded Sessions History List
            item(key = "trends_history_header") {
                ExpressiveSectionHeader(
                    title = "Recorded Sessions History",
                    subtitle = "Tap any night or nap to inspect its hypnogram"
                )
            }

            items(
                items = allSessions,
                key = { "history_${it.startTimeMillis}_${it.endTimeMillis}" }
            ) { session ->
                RecordedSessionHistoryCard(
                    session = session,
                    onClick = { onOpenSessionInSleepTab(session.startTimeMillis) }
                )
            }
        }
    }
}

@Composable
private fun MultiNightOverviewCard(overnightSessions: List<SleepSession>) {
    val sem = LocalSemanticColors.current
    val avgScore = if (overnightSessions.isNotEmpty()) overnightSessions.map { it.sleepScore }.average().roundToInt() else 0
    val avgDuration = if (overnightSessions.isNotEmpty()) overnightSessions.map { it.sleepDurationMinutes }.average().roundToInt() else 0
    val avgEff = if (overnightSessions.isNotEmpty()) overnightSessions.map { it.sleepEfficiencyPercent }.average().roundToInt() else 0
    val avgDeep = if (overnightSessions.isNotEmpty()) overnightSessions.map { it.deepMinutes }.average().roundToInt() else 0
    val avgRem = if (overnightSessions.isNotEmpty()) overnightSessions.map { it.remMinutes }.average().roundToInt() else 0
    val avgHr = overnightSessions.mapNotNull { it.averageHeartRate }.let {
        if (it.isNotEmpty()) it.average().roundToInt() else null
    }

    val durH = avgDuration / 60
    val durM = avgDuration % 60

    ExpressiveHeroCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Multi-Night Overview",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${overnightSessions.size} overnight night${if (overnightSessions.size == 1) "" else "s"} recorded",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                ExpressiveScoreBadge(
                    score = avgScore,
                    label = "Avg Score",
                    accentColor = sem.sleep,
                    containerColor = sem.sleep.copy(alpha = 0.18f),
                    size = 90.dp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Avg Sleep Time",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${durH}h ${durM}m",
                            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Avg Efficiency",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$avgEff%",
                            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = sem.steps
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Avg Deep: ${avgDeep}m",
                    color = sem.deepSleep,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Avg REM: ${avgRem}m",
                    color = sem.remSleep,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Avg HR: ${avgHr ?: "--"} BPM",
                    color = sem.heartRate,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun BedtimeWakeBandCard(
    schedulePoints: List<SleepSchedulePoint>,
    targetBedtimeHour: Float
) {
    val textMeasurer = rememberTextMeasurer()
    val axisStyle = MaterialTheme.typography.labelSmall.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 10.sp,
        fontFeatureSettings = "tnum"
    )
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val targetColor = SunriseGold

    // Normalize both bedtime and wake onto a continuous evening->morning axis (e.g., 20..36 where 24=midnight)
    val unwrappedPoints = remember(schedulePoints) {
        schedulePoints.map { pt ->
            val bed = pt.bedtimeDecimalHour
            val wake = bed + pt.durationHours.coerceAtLeast(0.25f)
            Triple(pt.dayLabel, bed, wake)
        }
    }
    val wrappedTargetBed = if (targetBedtimeHour < 12f) targetBedtimeHour + 24f else targetBedtimeHour
    val minHour = minOf(
        20f,
        wrappedTargetBed - 0.5f,
        unwrappedPoints.minOfOrNull { it.second } ?: 21f
    )
    val maxHour = maxOf(
        33f,
        unwrappedPoints.maxOfOrNull { it.third } ?: 32f
    )
    val hourSpan = (maxHour - minHour).coerceAtLeast(6f)

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bedtime & Wake Consistency",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Sleep windows across nights vs ${formatWrappedClock(wrappedTargetBed)} bedtime goal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 10.dp, vertical = 12.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val leftLabelWidth = 46.dp.toPx()
                    val bottomPad = 20.dp.toPx()
                    val plotWidth = (size.width - leftLabelWidth).coerceAtLeast(20f)
                    val plotHeight = (size.height - bottomPad).coerceAtLeast(20f)

                    // Hour horizontal guides
                    listOf(22f, 24f, 27f, 30f).forEach { hr ->
                        if (hr in minHour..maxHour) {
                            val y = ((hr - minHour) / hourSpan) * plotHeight
                            drawLine(
                                color = outlineColor.copy(alpha = 0.45f),
                                start = Offset(leftLabelWidth, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.dp.toPx()
                            )
                            val label = formatShortAxisHour(hr)
                            val layout = textMeasurer.measure(label, style = axisStyle)
                            drawText(
                                textLayoutResult = layout,
                                topLeft = Offset(
                                    0f,
                                    (y - layout.size.height / 2f).coerceIn(
                                        0f,
                                        (plotHeight - layout.size.height).coerceAtLeast(0f)
                                    )
                                )
                            )
                        }
                    }

                    // Target bedtime dashed guide line
                    val targetY = (((wrappedTargetBed - minHour) / hourSpan) * plotHeight).coerceIn(0f, plotHeight)
                    drawLine(
                        color = targetColor,
                        start = Offset(leftLabelWidth, targetY),
                        end = Offset(size.width, targetY),
                        strokeWidth = 1.6.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f)
                    )

                    val slotWidth = plotWidth / unwrappedPoints.size.coerceAtLeast(1)
                    val minPillW = 10.dp.toPx()
                    val maxPillW = 26.dp.toPx().coerceAtLeast(minPillW)
                    val pillWidth = (slotWidth * 0.56f).coerceIn(minPillW, maxPillW)
                    val corner = CornerRadius(pillWidth / 2f, pillWidth / 2f)

                    val minPillH = 6.dp.toPx()
                    val maxTopY = (plotHeight - minPillH).coerceAtLeast(0f)

                    unwrappedPoints.forEachIndexed { idx, (dayLabel, bed, wake) ->
                        val centerX = leftLabelWidth + slotWidth * idx + slotWidth / 2f
                        val topY = (((bed - minHour) / hourSpan) * plotHeight).coerceIn(0f, maxTopY)
                        val bottomY = (((wake - minHour) / hourSpan) * plotHeight).coerceIn(
                            minOf(topY + minPillH, plotHeight),
                            plotHeight
                        )

                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(SleepPurple, RemSleepCyan)
                            ),
                            topLeft = Offset(centerX - pillWidth / 2f, topY),
                            size = Size(pillWidth, (bottomY - topY).coerceAtLeast(1f)),
                            cornerRadius = corner
                        )

                        if (unwrappedPoints.size <= 10 || idx % 2 == 0) {
                            val dayLayout = textMeasurer.measure(dayLabel.take(2), style = axisStyle)
                            drawText(
                                textLayoutResult = dayLayout,
                                topLeft = Offset(
                                    x = (centerX - dayLayout.size.width / 2f).coerceIn(
                                        leftLabelWidth,
                                        (size.width - dayLayout.size.width).coerceAtLeast(leftLabelWidth)
                                    ),
                                    y = (size.height - dayLayout.size.height).coerceAtLeast(0f)
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SleepDurationStackedCard(
    sessions: List<SleepSession>,
    targetSleepHours: Float
) {
    val targetMinutes = (targetSleepHours * 60f).roundToInt()
    val maxDuration = (sessions.maxOfOrNull { it.totalInBedMinutes } ?: 480)
        .coerceAtLeast(maxOf(480, targetMinutes + 30))
    val textMeasurer = rememberTextMeasurer()
    val dayStyle = MaterialTheme.typography.labelSmall.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 10.sp
    )
    val dayFmt = remember { SimpleDateFormat("EEE", Locale.getDefault()) }

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Text(
                    text = "Sleep Duration & Stages by Night",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Deep, REM, Light & Awake vs %.1fh target line".format(Locale.US, targetSleepHours),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 10.dp, vertical = 12.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val bottomPad = 20.dp.toPx()
                    val plotHeight = (size.height - bottomPad).coerceAtLeast(24f)
                    val width = size.width

                    val targetY = plotHeight - ((targetMinutes.toFloat() / maxDuration.toFloat()) * plotHeight)
                    drawLine(
                        color = SunriseGold.copy(alpha = 0.85f),
                        start = Offset(0f, targetY),
                        end = Offset(width, targetY),
                        strokeWidth = 1.6.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )

                    val slotWidth = width / sessions.size.coerceAtLeast(1)
                    val minBarW = 10.dp.toPx()
                    val maxBarW = 34.dp.toPx().coerceAtLeast(minBarW)
                    val barWidth = (slotWidth * 0.58f).coerceIn(minBarW, maxBarW)
                    val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

                    sessions.forEachIndexed { idx, sess ->
                        val centerX = slotWidth * idx + slotWidth / 2f
                        val x = centerX - barWidth / 2f

                        val deepH = (sess.deepMinutes / maxDuration.toFloat()) * plotHeight
                        val remH = (sess.remMinutes / maxDuration.toFloat()) * plotHeight
                        val lightH = (sess.lightMinutes / maxDuration.toFloat()) * plotHeight
                        val awakeH = (sess.awakeMinutes / maxDuration.toFloat()) * plotHeight

                        var currentY = plotHeight
                        if (deepH > 0f) {
                            drawRoundRect(
                                color = DeepSleepBlue,
                                topLeft = Offset(x, currentY - deepH),
                                size = Size(barWidth, deepH),
                                cornerRadius = corner
                            )
                            currentY -= deepH
                        }
                        if (remH > 0f) {
                            drawRect(
                                color = RemSleepCyan,
                                topLeft = Offset(x, currentY - remH),
                                size = Size(barWidth, remH)
                            )
                            currentY -= remH
                        }
                        if (lightH > 0f) {
                            drawRect(
                                color = LightSleepTeal,
                                topLeft = Offset(x, currentY - lightH),
                                size = Size(barWidth, lightH)
                            )
                            currentY -= lightH
                        }
                        if (awakeH > 0f) {
                            drawRoundRect(
                                color = AwakeSleepOrange,
                                topLeft = Offset(x, currentY - awakeH),
                                size = Size(barWidth, awakeH),
                                cornerRadius = corner
                            )
                        }

                        if (sessions.size <= 10 || idx % 2 == 0) {
                            val label = dayFmt.format(Date(sess.startTimeMillis)).take(2)
                            val dayLayout = textMeasurer.measure(label, style = dayStyle)
                            drawText(
                                textLayoutResult = dayLayout,
                                topLeft = Offset(
                                    x = (centerX - dayLayout.size.width / 2f).coerceIn(
                                        0f,
                                        (width - dayLayout.size.width).coerceAtLeast(0f)
                                    ),
                                    y = (size.height - dayLayout.size.height).coerceAtLeast(0f)
                                )
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StageLegendDot("Deep", DeepSleepBlue)
                StageLegendDot("REM", RemSleepCyan)
                StageLegendDot("Light", LightSleepTeal)
                StageLegendDot("Awake", AwakeSleepOrange)
            }
        }
    }
}

@Composable
private fun StageLegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SleepScoreProgressionCard(sessions: List<SleepSession>) {
    val sem = LocalSemanticColors.current
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sleep Score Progression",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                val latestScore = sessions.lastOrNull()?.sleepScore ?: 0
                Surface(
                    shape = CircleShape,
                    color = sem.sleep.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "Latest: $latestScore",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = sem.sleep,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    listOf(0.2f, 0.5f, 0.8f).forEach { r ->
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, height * r),
                            end = Offset(width, height * r),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    val stepX = if (sessions.size > 1) width / (sessions.size - 1) else width
                    val linePath = Path()
                    val areaPath = Path()
                    val points = mutableListOf<Offset>()

                    sessions.forEachIndexed { idx, sess ->
                        val x = if (sessions.size == 1) width / 2f else idx * stepX
                        val y = height - ((sess.sleepScore.coerceIn(0, 100) / 100f) * height)
                        val pt = Offset(x, y)
                        points.add(pt)
                        if (idx == 0) {
                            linePath.moveTo(x, y)
                            areaPath.moveTo(x, height)
                            areaPath.lineTo(x, y)
                        } else {
                            linePath.lineTo(x, y)
                            areaPath.lineTo(x, y)
                        }
                    }

                    points.lastOrNull()?.let { lastPt ->
                        areaPath.lineTo(lastPt.x, height)
                        areaPath.close()
                        drawPath(
                            path = areaPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    SleepPurple.copy(alpha = 0.34f),
                                    RemSleepCyan.copy(alpha = 0.0f)
                                )
                            )
                        )
                    }

                    drawPath(
                        path = linePath,
                        brush = Brush.horizontalGradient(listOf(SleepPurple, RemSleepCyan)),
                        style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    points.forEachIndexed { idx, pt ->
                        val sc = sessions[idx].sleepScore
                        val dotColor = if (sc >= 80) StepsGreen else if (sc >= 65) SleepPurple else TempAmber
                        drawCircle(color = dotColor, radius = 5.dp.toPx(), center = pt)
                        drawCircle(color = Color.White, radius = 2.dp.toPx(), center = pt)
                    }
                }
            }
        }
    }
}

@Composable
private fun RestingHrAndHrvDualCard(sessions: List<SleepSession>) {
    val sem = LocalSemanticColors.current
    val hrFloors = sessions.mapNotNull { it.lowestHr?.value?.toInt() ?: it.averageHeartRate }
    val peakHrvs = sessions.mapNotNull { it.peakHrv?.value?.toInt() ?: it.averageHrvRmssd }

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Resting HR Floor & Peak HRV",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "● HR Floor",
                        color = sem.heartRate,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "● Peak HRV",
                        color = sem.steps,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (hrFloors.isEmpty() && peakHrvs.isEmpty()) {
                Text(
                    text = "No vitals telemetry available across recorded nights.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(horizontal = 12.dp, vertical = 14.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height

                        listOf(0.25f, 0.5f, 0.75f).forEach { r ->
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, height * r),
                                end = Offset(width, height * r),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        val minHr = ((hrFloors.minOrNull() ?: 45) - 5).coerceAtLeast(35)
                        val maxHr = ((hrFloors.maxOrNull() ?: 80) + 5).coerceAtLeast(minHr + 20)
                        val minHrv = ((peakHrvs.minOrNull() ?: 20) - 8).coerceAtLeast(10)
                        val maxHrv = ((peakHrvs.maxOrNull() ?: 100) + 8).coerceAtLeast(minHrv + 25)

                        val stepX = if (sessions.size > 1) width / (sessions.size - 1) else width
                        val hrPath = Path()
                        val hrvPath = Path()
                        var firstHr = true
                        var firstHrv = true
                        val hrPts = mutableListOf<Offset>()
                        val hrvPts = mutableListOf<Offset>()

                        sessions.forEachIndexed { i, sess ->
                            val x = if (sessions.size == 1) width / 2f else i * stepX
                            val hr = sess.lowestHr?.value?.toInt() ?: sess.averageHeartRate
                            if (hr != null) {
                                val y = height - (((hr - minHr).toFloat() / (maxHr - minHr)) * height)
                                val pt = Offset(x, y.coerceIn(0f, height))
                                hrPts.add(pt)
                                if (firstHr) {
                                    hrPath.moveTo(pt.x, pt.y)
                                    firstHr = false
                                } else {
                                    hrPath.lineTo(pt.x, pt.y)
                                }
                            }

                            val hrv = sess.peakHrv?.value?.toInt() ?: sess.averageHrvRmssd
                            if (hrv != null) {
                                val y = height - (((hrv - minHrv).toFloat() / (maxHrv - minHrv)) * height)
                                val pt = Offset(x, y.coerceIn(0f, height))
                                hrvPts.add(pt)
                                if (firstHrv) {
                                    hrvPath.moveTo(pt.x, pt.y)
                                    firstHrv = false
                                } else {
                                    hrvPath.lineTo(pt.x, pt.y)
                                }
                            }
                        }

                        if (hrPts.size > 1) {
                            drawPath(
                                path = hrPath,
                                color = sem.heartRate,
                                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                        if (hrvPts.size > 1) {
                            drawPath(
                                path = hrvPath,
                                color = sem.steps,
                                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                        hrPts.forEach { pt ->
                            drawCircle(color = sem.heartRate, radius = 4.dp.toPx(), center = pt)
                        }
                        hrvPts.forEach { pt ->
                            drawCircle(color = sem.steps, radius = 4.dp.toPx(), center = pt)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordedSessionHistoryCard(
    session: SleepSession,
    onClick: () -> Unit
) {
    val sem = LocalSemanticColors.current
    val dateFmt = remember { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()) }
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val durH = session.sleepDurationMinutes / 60
    val durM = session.sleepDurationMinutes % 60
    val tint = if (session.isNap) sem.temp else sem.sleep

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                ExpressiveShapeIconBadge(
                    icon = if (session.isNap) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime,
                    contentDescription = session.sessionLabel,
                    tint = tint,
                    containerColor = tint.copy(alpha = 0.16f),
                    polygon = if (session.isNap) MaterialShapes.Sunny else MaterialShapes.Cookie6Sided,
                    size = 44.dp,
                    iconSize = 22.dp
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (session.isNap) {
                            "${dateFmt.format(Date(session.startTimeMillis))} (${session.sessionLabel})"
                        } else {
                            dateFmt.format(Date(session.startTimeMillis))
                        },
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${timeFmt.format(Date(session.startTimeMillis))} – ${timeFmt.format(Date(session.endTimeMillis))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (durH > 0) "${durH}h ${durM}m" else "${durM}m",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Score ${session.sleepScore}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = tint
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Open in Sleep tab",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ============================================================================
// SUB-VIEW 2: GOALS & STREAKS
// ============================================================================

@Composable
private fun GoalsSubView(
    evalResult: GoalEngine.EvaluationResult?,
    onGoalTargetChanged: () -> Unit,
    headerContent: @Composable () -> Unit
) {
    val context = LocalContext.current
    val sem = LocalSemanticColors.current
    var selectedGoalForEdit by remember { mutableStateOf<GoalProgress?>(null) }
    val bottomNavPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 104.dp

    if (evalResult == null) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomNavPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "goals_header") {
                headerContent()
            }
            item(key = "goals_loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ExpressiveMorphingLoader(contained = true)
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomNavPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "goals_header") {
            headerContent()
        }

        // Weekly Compliance Hero Card
        item(key = "goals_hero") {
            ExpressiveBounceEntrance(delayMillis = 0) {
                ExpressiveHeroCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExpressiveCircularWavyGauge(
                            progress = evalResult.overallCompliancePct / 100f,
                            color = if (evalResult.overallCompliancePct >= 75) StepsGreen else SleepPurple,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            size = 112.dp
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${evalResult.overallCompliancePct}%",
                                    style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Score",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Weekly Goal Performance",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                        Surface(
                            shape = CircleShape,
                            color = sem.temp.copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = sem.temp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${evalResult.totalStreakDays}-Day Best Streak",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = sem.temp
                                )
                            }
                        }

                            val onTrackCount = evalResult.goals.count {
                                it.status == GoalStatus.ACHIEVED || it.status == GoalStatus.ON_TRACK
                            }
                            Text(
                                text = "$onTrackCount of ${evalResult.goals.size} targets on track this week",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Smart Coaching & Tips
        item(key = "goals_tips_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Psychology,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Smart Coaching & Insights",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = "${evalResult.tips.size} active",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(
            items = evalResult.tips,
            key = { "tip_${it.id}" }
        ) { tip ->
            ExpressiveBounceEntrance(delayMillis = 40) {
                ExpressiveHealthTipCard(tip = tip)
            }
        }

        // 7 Target Biomarker Cards
        item(key = "goals_targets_header") {
            ExpressiveSectionHeader(
                title = "Target Biomarkers",
                subtitle = "Tap any target card to customize thresholds"
            )
        }

        items(
            items = evalResult.goals,
            key = { "goal_${it.goalType.id}" }
        ) { goal ->
            ExpressiveBounceEntrance(delayMillis = 60) {
                ExpressiveGoalCard(
                    goal = goal,
                    onEditClick = { selectedGoalForEdit = goal }
                )
            }
        }

        // Milestones & Badges 2-column grid
        item(key = "goals_badges_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MilitaryTech,
                        contentDescription = null,
                        tint = sem.temp,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Milestones & Badges",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                val unlockedCount = evalResult.badges.count { it.isUnlocked }
                Text(
                    text = "$unlockedCount / ${evalResult.badges.size} Unlocked",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = sem.temp
                )
            }
        }

        item(key = "goals_badges_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                evalResult.badges.chunked(2).forEach { rowBadges ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowBadges.forEach { badge ->
                            ExpressiveMilestoneBadgeCard(
                                modifier = Modifier.weight(1f),
                                badge = badge
                            )
                        }
                        if (rowBadges.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    selectedGoalForEdit?.let { goal ->
        GoalTargetEditSheet(
            goal = goal,
            onDismiss = { selectedGoalForEdit = null },
            onSave = { newVal ->
                GoalPreferences.setTarget(context, goal.goalType, newVal)
                onGoalTargetChanged()
                selectedGoalForEdit = null
            }
        )
    }
}

@Composable
private fun ExpressiveHealthTipCard(tip: HealthTip) {
    val sem = LocalSemanticColors.current
    var isExpanded by remember { mutableStateOf(false) }

    val (accentColor, icon) = when (tip.severity) {
        TipSeverity.CELEBRATION -> sem.steps to Icons.Rounded.EmojiEvents
        TipSeverity.WARNING -> sem.heartRate to Icons.Rounded.WarningAmber
        TipSeverity.ADVICE -> sem.temp to Icons.Rounded.TipsAndUpdates
        TipSeverity.INSIGHT -> sem.sleep to Icons.Rounded.Lightbulb
    }

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        onClick = { isExpanded = !isExpanded }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ExpressiveShapeIconBadge(
                        icon = icon,
                        contentDescription = tip.category.label,
                        tint = accentColor,
                        containerColor = accentColor.copy(alpha = 0.16f),
                        polygon = MaterialShapes.Cookie4Sided,
                        size = 38.dp,
                        iconSize = 19.dp
                    )
                    Column {
                        Text(
                            text = tip.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = tip.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                IconButton(onClick = { isExpanded = !isExpanded }) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
                ),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(
                    text = tip.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpressiveGoalCard(
    goal: GoalProgress,
    onEditClick: () -> Unit
) {
    val sem = LocalSemanticColors.current
    val goalAccent = goalAccentColor(goal.goalType)
    val (badgeText, badgeBg, badgeTextColor) = when (goal.status) {
        GoalStatus.ACHIEVED -> Triple("Achieved", sem.steps.copy(alpha = 0.2f), sem.steps)
        GoalStatus.ON_TRACK -> Triple(
            "On Track",
            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
            MaterialTheme.colorScheme.primary
        )
        GoalStatus.OFF_TRACK -> Triple("Needs Focus", sem.heartRate.copy(alpha = 0.2f), sem.heartRate)
        GoalStatus.NO_DATA -> Triple(
            "Sync Ring",
            MaterialTheme.colorScheme.outlineVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        onClick = onEditClick
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ExpressiveShapeIconBadge(
                        icon = expressiveGoalIcon(goal.goalType),
                        contentDescription = goal.goalType.title,
                        tint = goalAccent,
                        containerColor = goalAccent.copy(alpha = 0.16f),
                        polygon = MaterialShapes.Cookie6Sided,
                        size = 40.dp,
                        iconSize = 20.dp
                    )
                    Column {
                        Text(
                            text = goal.goalType.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Target: ${goal.goalType.formatValue(goal.targetValue)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = badgeBg
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Latest Actual",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = goal.goalType.formatValue(goal.todayValue),
                        style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = goalAccent
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "7-Day Average",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = goal.goalType.formatValue(goal.weeklyAverage),
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (day in goal.past7Days) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = day.dayLabel.take(1),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            day.isAchieved -> sem.steps
                                            day.actualValue != null -> sem.heartRate.copy(alpha = 0.5f)
                                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (day.isAchieved) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                    }

                    VerticalDivider(
                        modifier = Modifier
                            .height(26.dp)
                            .padding(horizontal = 4.dp)
                    )

                    Text(
                        text = "${goal.achievementRatePct}% Met",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = if (goal.achievementRatePct >= 70) sem.steps else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpressiveMilestoneBadgeCard(
    badge: MilestoneBadge,
    modifier: Modifier = Modifier
) {
    val sem = LocalSemanticColors.current
    ExpressiveTonalCard(
        modifier = modifier,
        containerColor = if (badge.isUnlocked) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveShapeIconBadge(
                    icon = if (badge.isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                    contentDescription = badge.title,
                    tint = if (badge.isUnlocked) sem.temp else MaterialTheme.colorScheme.onSurfaceVariant,
                    containerColor = if (badge.isUnlocked) {
                        sem.temp.copy(alpha = 0.22f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    polygon = if (badge.isUnlocked) MaterialShapes.Sunny else MaterialShapes.Cookie4Sided,
                    size = 40.dp,
                    iconSize = 20.dp
                )

                if (badge.isUnlocked) {
                    Surface(
                        shape = CircleShape,
                        color = sem.temp
                    ) {
                        Text(
                            text = "Unlocked",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = badge.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (badge.isUnlocked) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = badge.description,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 15.sp,
                minLines = 2,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            ExpressiveWavyProgress(
                progress = badge.progress,
                color = if (badge.isUnlocked) sem.temp else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )

            Text(
                text = badge.levelDescription,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GoalTargetEditSheet(
    goal: GoalProgress,
    onDismiss: () -> Unit,
    onSave: (Float) -> Unit
) {
    val goalAccent = goalAccentColor(goal.goalType)
    var currentSliderVal by remember(goal) { mutableFloatStateOf(goal.targetValue) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Adjust ${goal.goalType.title}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = goal.goalType.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))
                ExpressiveShapeIconBadge(
                    icon = expressiveGoalIcon(goal.goalType),
                    contentDescription = goal.goalType.title,
                    tint = goalAccent,
                    containerColor = goalAccent.copy(alpha = 0.18f),
                    polygon = MaterialShapes.Sunny,
                    size = 44.dp,
                    iconSize = 22.dp
                )
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = goal.goalType.formatValue(currentSliderVal),
                        style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.ExtraBold,
                        color = goalAccent
                    )
                    Text(
                        text = "Target ${goal.goalType.unit}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val numSteps = (((goal.goalType.maxTarget - goal.goalType.minTarget) / goal.goalType.step).toInt() - 1)
                .coerceAtLeast(0)
            Slider(
                value = currentSliderVal,
                onValueChange = { raw ->
                    val snapped = ((raw - goal.goalType.minTarget) / goal.goalType.step).roundToInt() *
                        goal.goalType.step + goal.goalType.minTarget
                    currentSliderVal = snapped.coerceIn(goal.goalType.minTarget, goal.goalType.maxTarget)
                },
                valueRange = goal.goalType.minTarget..goal.goalType.maxTarget,
                steps = numSteps
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = goal.goalType.formatValue(goal.goalType.minTarget),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Default: ${goal.goalType.formatValue(goal.goalType.defaultTarget)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = goal.goalType.formatValue(goal.goalType.maxTarget),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = { currentSliderVal = goal.goalType.defaultTarget },
                    shape = CircleShape
                ) {
                    Text("Reset Default")
                }

                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { onSave(currentSliderVal) },
                    shape = CircleShape
                ) {
                    Text("Save Target")
                }
            }
        }
    }
}

// ============================================================================
// HELPERS
// ============================================================================

private fun pillarIcon(pillar: SleepPillar): ImageVector = when (pillar) {
    SleepPillar.DURATION -> Icons.Rounded.Hotel
    SleepPillar.CONSISTENCY -> Icons.Rounded.Schedule
    SleepPillar.DEPTH -> Icons.Rounded.Layers
    SleepPillar.CONTINUITY -> Icons.Rounded.ShieldMoon
    SleepPillar.RECOVERY -> Icons.Rounded.MonitorHeart
}

@Composable
private fun pillarScoreColor(score: Int): Color {
    val sem = LocalSemanticColors.current
    return when {
        score >= 80 -> sem.steps
        score >= 60 -> sem.temp
        else -> sem.sunriseCoral
    }
}

@Composable
private fun goalAccentColor(goalType: GoalType): Color {
    val sem = LocalSemanticColors.current
    return when (goalType) {
        GoalType.SLEEP_DURATION -> sem.sleep
        GoalType.DEEP_SLEEP_PCT -> sem.deepSleep
        GoalType.RESTING_HR -> sem.heartRate
        GoalType.HRV_RECOVERY -> sem.hrv
        GoalType.DAILY_STEPS -> sem.steps
        GoalType.BEDTIME_CONSISTENCY -> sem.temp
        GoalType.SPO2_FLOOR -> sem.spo2
    }
}

private fun expressiveGoalIcon(goalType: GoalType): ImageVector = when (goalType) {
    GoalType.SLEEP_DURATION -> Icons.Rounded.Bedtime
    GoalType.DEEP_SLEEP_PCT -> Icons.Rounded.Psychology
    GoalType.RESTING_HR -> Icons.Rounded.Favorite
    GoalType.HRV_RECOVERY -> Icons.Rounded.MonitorHeart
    GoalType.DAILY_STEPS -> Icons.AutoMirrored.Rounded.DirectionsWalk
    GoalType.BEDTIME_CONSISTENCY -> Icons.Rounded.Schedule
    GoalType.SPO2_FLOOR -> Icons.Rounded.Air
}

private fun formatMinutesHm(totalMinutes: Int): String {
    val absMins = abs(totalMinutes)
    val h = absMins / 60
    val m = absMins % 60
    return when {
        h > 0 && m > 0 -> "${h}h ${m}m"
        h > 0 -> "${h}h"
        else -> "${m}m"
    }
}

private fun formatWrappedClock(wrappedDecimalHour: Float): String {
    val normalized = ((wrappedDecimalHour % 24f) + 24f) % 24f
    var hour = normalized.toInt()
    var minute = ((normalized - hour) * 60f).roundToInt()
    if (minute == 60) {
        minute = 0
        hour = (hour + 1) % 24
    }
    val amPm = if (hour < 12) "AM" else "PM"
    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return "%d:%02d %s".format(Locale.US, displayHour, minute, amPm)
}

private fun formatShortAxisHour(wrappedDecimalHour: Float): String {
    val hour = (((wrappedDecimalHour % 24f) + 24f) % 24f).roundToInt() % 24
    val amPm = if (hour < 12) "a" else "p"
    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return "$displayHour$amPm"
}
