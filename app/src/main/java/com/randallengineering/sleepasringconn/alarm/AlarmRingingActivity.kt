package com.randallengineering.sleepasringconn.alarm

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlarmOff
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.randallengineering.sleepasringconn.ui.theme.SleepAsRingConnTheme
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class AlarmRingingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockScreenFlags()

        setContent {
            SleepAsRingConnTheme {
                val activeState by AlarmRingingService.activeAlarmState.collectAsStateWithLifecycle()

                BackHandler(enabled = activeState?.isRinging == true) {}

                LaunchedEffect(activeState) {
                    if (activeState == null) {
                        delay(300)
                        if (AlarmRingingService.activeAlarmState.value == null && !isFinishing) {
                            finish()
                        }
                    }
                }

                AlarmRingingScreen(
                    state = activeState,
                    onSnooze = { alarmId ->
                        startService(AlarmRingingService.buildSnoozeIntent(this, alarmId))
                        finish()
                    },
                    onDismiss = { alarmId ->
                        startService(AlarmRingingService.buildDismissIntent(this, alarmId))
                        finish()
                    }
                )
            }
        }
    }

    private fun configureLockScreenFlags() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            keyguardManager?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AlarmRingingScreen(
    state: ActiveAlarmState?,
    onSnooze: (Long) -> Unit,
    onDismiss: (Long) -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val zdt = remember(nowMillis) {
        Instant.ofEpochMilli(nowMillis).atZone(ZoneId.systemDefault())
    }
    val timeText = remember(zdt) {
        zdt.format(DateTimeFormatter.ofPattern("h:mm", Locale.getDefault()))
    }
    val amPmText = remember(zdt) {
        zdt.format(DateTimeFormatter.ofPattern("a", Locale.getDefault()))
    }
    val dateText = remember(zdt) {
        zdt.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()))
    }

    val infiniteTransition = rememberInfiniteTransition(label = "sunrise_pulse")
    val sunRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sun_rotation"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sun_scale"
    )
    val haloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_alpha"
    )

    val colorScheme = MaterialTheme.colorScheme
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            colorScheme.surface,
            colorScheme.primaryContainer.copy(alpha = 0.35f),
            colorScheme.tertiaryContainer.copy(alpha = 0.40f),
            colorScheme.surface
        )
    )

    val sunnyBasePath = MaterialShapes.Sunny.toPath()
    val cookieBasePath = MaterialShapes.Cookie9Sided.toPath()
    val outerPath = remember { Path() }
    val sunPath = remember { Path() }
    val scaleMatrix = remember { Matrix() }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colorScheme.surface
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top: Wake reason pill & date
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val reasonText = buildString {
                        append(state?.wakeReason ?: "Good Morning")
                        val early = state?.minutesEarly ?: 0
                        if (early > 0) {
                            append(" · ")
                            append(early)
                            append("m early")
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colorScheme.secondaryContainer,
                        tonalElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if ((state?.minutesEarly ?: 0) > 0) {
                                    Icons.Rounded.Bedtime
                                } else {
                                    Icons.Rounded.WbSunny
                                },
                                contentDescription = null,
                                tint = colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = reasonText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                // Center: Organic pulsing sunrise emblem + expressive tabular time
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.size(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radius = size.minDimension / 2f

                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        colorScheme.primary.copy(alpha = haloAlpha),
                                        colorScheme.tertiary.copy(alpha = haloAlpha * 0.45f),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = radius
                                ),
                                radius = radius,
                                center = center
                            )

                            outerPath.reset()
                            outerPath.addPath(cookieBasePath)
                            scaleMatrix.reset()
                            scaleMatrix.scale(size.width * 0.72f, size.height * 0.72f)
                            outerPath.transform(scaleMatrix)
                            withTransform({
                                translate(
                                    left = (size.width - size.width * 0.72f) / 2f,
                                    top = (size.height - size.height * 0.72f) / 2f
                                )
                                rotate(degrees = -sunRotation * 0.5f, pivot = Offset(size.width * 0.36f, size.height * 0.36f))
                                scale(pulseScale, pulseScale, pivot = Offset(size.width * 0.36f, size.height * 0.36f))
                            }) {
                                drawPath(
                                    path = outerPath,
                                    color = colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                                )
                            }

                            val innerSize = size.minDimension * 0.56f
                            sunPath.reset()
                            sunPath.addPath(sunnyBasePath)
                            scaleMatrix.reset()
                            scaleMatrix.scale(innerSize, innerSize)
                            sunPath.transform(scaleMatrix)
                            withTransform({
                                translate(
                                    left = (size.width - innerSize) / 2f,
                                    top = (size.height - innerSize) / 2f
                                )
                                rotate(degrees = sunRotation, pivot = Offset(innerSize / 2f, innerSize / 2f))
                                scale(pulseScale, pulseScale, pivot = Offset(innerSize / 2f, innerSize / 2f))
                            }) {
                                drawPath(
                                    path = sunPath,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            colorScheme.primary,
                                            colorScheme.tertiary
                                        )
                                    )
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = null,
                            tint = colorScheme.onPrimary,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 76.sp,
                                lineHeight = 80.sp,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = amPmText,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Text(
                        text = state?.label ?: "Morning Alarm",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // Bottom: Expressive bouncy Snooze & Dismiss controls
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val canSnooze = state != null && state.snoozeCount < state.maxSnoozes
                    if (canSnooze) {
                        val snoozeInteraction = remember { MutableInteractionSource() }
                        val snoozePressed by snoozeInteraction.collectIsPressedAsState()
                        val snoozeScale by animateFloatAsState(
                            targetValue = if (snoozePressed) 0.95f else 1f,
                            animationSpec = spring(
                                dampingRatio = 0.6f,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "snooze_scale"
                        )
                        val remaining = state.maxSnoozes - state.snoozeCount
                        FilledTonalButton(
                            onClick = { onSnooze(state.alarmId) },
                            interactionSource = snoozeInteraction,
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .scale(snoozeScale)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Snooze,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Snooze · ${state.snoozeMinutes} min ($remaining left)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    val dismissInteraction = remember { MutableInteractionSource() }
                    val dismissPressed by dismissInteraction.collectIsPressedAsState()
                    val dismissScale by animateFloatAsState(
                        targetValue = if (dismissPressed) 0.94f else 1f,
                        animationSpec = spring(
                            dampingRatio = 0.58f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "dismiss_scale"
                    )

                    Button(
                        onClick = { onDismiss(state?.alarmId ?: -1L) },
                        interactionSource = dismissInteraction,
                        shape = RoundedCornerShape(32.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                            .scale(dismissScale)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AlarmOff,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Dismiss Alarm",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
