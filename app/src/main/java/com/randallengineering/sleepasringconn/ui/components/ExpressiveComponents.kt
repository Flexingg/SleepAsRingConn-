@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.randallengineering.sleepasringconn.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.ripple
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import com.randallengineering.sleepasringconn.ui.theme.AwakeSleepOrange
import com.randallengineering.sleepasringconn.ui.theme.DeepSleepBlue
import com.randallengineering.sleepasringconn.ui.theme.LightSleepTeal
import com.randallengineering.sleepasringconn.ui.theme.RemSleepCyan
import kotlinx.coroutines.delay

/**
 * Navigation item descriptor for [ExpressiveFloatingNavBar].
 */
data class NavTabItem(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val badgeText: String? = null
)

/**
 * Hero Material 3 Expressive container with generous 32.dp resting corners that morph toward 20.dp
 * and bounce on press when interactive.
 */
@Composable
fun ExpressiveHeroCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = contentColorFor(containerColor).takeOrElse { MaterialTheme.colorScheme.onSurface },
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val fastSpatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val fastSpatialDp = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()

    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.97f else 1f,
        animationSpec = fastSpatial,
        label = "hero_card_scale"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (onClick != null && isPressed) 20.dp else 32.dp,
        animationSpec = fastSpatialDp,
        label = "hero_card_corner"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(shape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(),
                            role = Role.Button,
                            onClick = onClick
                        )
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            content = content
        )
    }
}

/**
 * Tonal Material 3 Expressive card with 26.dp resting corners and bouncy press physics when clickable.
 */
@Composable
fun ExpressiveTonalCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = contentColorFor(containerColor).takeOrElse { MaterialTheme.colorScheme.onSurface },
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val fastSpatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val fastSpatialDp = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()

    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.975f else 1f,
        animationSpec = fastSpatial,
        label = "tonal_card_scale"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (onClick != null && isPressed) 18.dp else 26.dp,
        animationSpec = fastSpatialDp,
        label = "tonal_card_corner"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(shape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(),
                            role = Role.Button,
                            onClick = onClick
                        )
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

/**
 * Playful organic score emblem backed by [MaterialShapes.Cookie9Sided] (or [MaterialShapes.Sunny]
 * for scores >= 85), with gentle idle rotation and spring entrance scale.
 */
@Composable
fun ExpressiveScoreBadge(
    score: Int,
    label: String,
    accentColor: Color,
    containerColor: Color,
    size: Dp = 116.dp,
    modifier: Modifier = Modifier
) {
    val polygon = if (score >= 85) MaterialShapes.Sunny else MaterialShapes.Cookie9Sided
    val shape = polygon.toShape()

    val infiniteTransition = rememberInfiniteTransition(label = "score_badge_idle")
    val idleRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 36000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "score_badge_rotation"
    )

    val entranceScale = remember { Animatable(0.75f) }
    LaunchedEffect(score) {
        entranceScale.snapTo(0.82f)
        entranceScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.6f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = entranceScale.value
                scaleY = entranceScale.value
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { rotationZ = idleRotation }
                .clip(shape)
                .background(containerColor)
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.displaySmall,
                color = accentColor,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColorFor(containerColor).takeOrElse {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Organic [MaterialShapes] icon badge for metrics, stages, and controls.
 */
@Composable
fun ExpressiveShapeIconBadge(
    icon: ImageVector,
    contentDescription: String?,
    tint: Color,
    containerColor: Color,
    polygon: RoundedPolygon = MaterialShapes.Cookie4Sided,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    val shape: Shape = polygon.toShape()
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Material 3 Expressive wavy horizontal progress bar with spring-animated progress.
 */
@Composable
fun ExpressiveWavyProgress(
    progress: Float,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
        label = "wavy_linear_progress"
    )
    LinearWavyProgressIndicator(
        progress = { animatedProgress },
        modifier = modifier.fillMaxWidth(),
        color = color,
        trackColor = trackColor
    )
}

/**
 * Material 3 Expressive circular wavy gauge with spring-animated progress and centered readout.
 */
@Composable
fun ExpressiveCircularWavyGauge(
    progress: Float,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    size: Dp = 110.dp,
    modifier: Modifier = Modifier,
    centerContent: @Composable BoxScope.() -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
        label = "wavy_circular_progress"
    )
    val strokeWidthPx = with(LocalDensity.current) { 6.dp.toPx() }
    val trackStrokeWidthPx = with(LocalDensity.current) { 5.dp.toPx() }
    val stroke = remember(strokeWidthPx) { Stroke(width = strokeWidthPx, cap = StrokeCap.Round) }
    val trackStroke = remember(trackStrokeWidthPx) {
        Stroke(width = trackStrokeWidthPx, cap = StrokeCap.Round)
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        CircularWavyProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier.matchParentSize(),
            color = color,
            trackColor = trackColor,
            stroke = stroke,
            trackStroke = trackStroke,
            wavelength = WavyProgressIndicatorDefaults.CircularWavelength
        )
        Box(
            modifier = Modifier.padding(14.dp),
            contentAlignment = Alignment.Center,
            content = centerContent
        )
    }
}

/**
 * Material 3 Expressive shape-morphing loading indicator.
 */
@Composable
fun ExpressiveMorphingLoader(
    modifier: Modifier = Modifier,
    contained: Boolean = true
) {
    if (contained) {
        ContainedLoadingIndicator(modifier = modifier)
    } else {
        LoadingIndicator(modifier = modifier)
    }
}

/**
 * Staggered spring-scale + subtle vertical slide entrance wrapper.
 */
@Composable
fun ExpressiveBounceEntrance(
    visible: Boolean = true,
    delayMillis: Int = 0,
    content: @Composable () -> Unit
) {
    val showState = rememberSaveable { mutableStateOf(delayMillis == 0 && visible) }
    LaunchedEffect(visible, delayMillis) {
        if (!visible) {
            showState.value = false
        } else if (!showState.value) {
            if (delayMillis > 0) {
                delay(delayMillis.toLong())
            }
            showState.value = true
        }
    }

    AnimatedVisibility(
        visible = showState.value,
        enter = fadeIn(animationSpec = tween(durationMillis = 220)) +
            scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(
                    dampingRatio = 0.65f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) +
            slideInVertically(
                initialOffsetY = { (it * 0.14f).toInt() },
                animationSpec = spring(
                    dampingRatio = 0.68f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
    ) {
        content()
    }
}

/**
 * Colorful multi-segment rounded pill bar representing Deep, REM, Light, and Awake sleep stages
 * with spring-animated weights and capsule gaps.
 */
@Composable
fun ExpressiveStagePillBar(
    deepMinutes: Int,
    remMinutes: Int,
    lightMinutes: Int,
    awakeMinutes: Int,
    height: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val safeDeep = deepMinutes.coerceAtLeast(0).toFloat()
    val safeRem = remMinutes.coerceAtLeast(0).toFloat()
    val safeLight = lightMinutes.coerceAtLeast(0).toFloat()
    val safeAwake = awakeMinutes.coerceAtLeast(0).toFloat()
    val total = safeDeep + safeRem + safeLight + safeAwake

    val weightSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val deepFraction by animateFloatAsState(
        targetValue = if (total > 0f) safeDeep / total else 0f,
        animationSpec = weightSpec,
        label = "stage_deep"
    )
    val remFraction by animateFloatAsState(
        targetValue = if (total > 0f) safeRem / total else 0f,
        animationSpec = weightSpec,
        label = "stage_rem"
    )
    val lightFraction by animateFloatAsState(
        targetValue = if (total > 0f) safeLight / total else 0f,
        animationSpec = weightSpec,
        label = "stage_light"
    )
    val awakeFraction by animateFloatAsState(
        targetValue = if (total > 0f) safeAwake / total else 0f,
        animationSpec = weightSpec,
        label = "stage_awake"
    )

    val segments = listOf(
        deepFraction to DeepSleepBlue,
        remFraction to RemSleepCyan,
        lightFraction to LightSleepTeal,
        awakeFraction to AwakeSleepOrange
    ).filter { it.first > 0.01f }

    if (segments.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(height)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        )
        return
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        segments.forEach { (fraction, color) ->
            Box(
                modifier = Modifier
                    .weight(fraction.coerceAtLeast(0.02f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

/**
 * Compact tonal metric tile featuring an organic [MaterialShapes] icon badge, bold tabular numeral,
 * and subtle spring press physics.
 */
@Composable
fun ExpressiveMetricTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    polygon: RoundedPolygon = MaterialShapes.Cookie4Sided,
    onClick: (() -> Unit)? = null,
    valueTextStyle: TextStyle = MaterialTheme.typography.headlineMedium,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val fastSpatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val fastSpatialDp = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()

    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.96f else 1f,
        animationSpec = fastSpatial,
        label = "metric_tile_scale"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (onClick != null && isPressed) 16.dp else 24.dp,
        animationSpec = fastSpatialDp,
        label = "metric_tile_corner"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(shape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(),
                            role = Role.Button,
                            onClick = onClick
                        )
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                ExpressiveShapeIconBadge(
                    icon = icon,
                    contentDescription = title,
                    tint = accentColor,
                    containerColor = accentColor.copy(alpha = 0.16f),
                    polygon = polygon,
                    size = 38.dp,
                    iconSize = 19.dp
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = value,
                    style = valueTextStyle.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Playful segmented pill bar where the selected pill morphs corner radii and bounces into
 * `primaryContainer` / `onPrimaryContainer`.
 */
@Composable
fun ExpressivePillToggleBar(
    options: List<Pair<String, ImageVector>>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val fastSpatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val fastSpatialDp = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
    val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Color>()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, (label, icon) ->
                val isSelected = index == selectedIndex
                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        Color.Transparent
                    },
                    animationSpec = fastEffects,
                    label = "pill_bg_$index"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = fastEffects,
                    label = "pill_fg_$index"
                )
                val cornerRadius by animateDpAsState(
                    targetValue = if (isSelected) 24.dp else 14.dp,
                    animationSpec = fastSpatialDp,
                    label = "pill_corner_$index"
                )
                val pillScale by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0.97f,
                    animationSpec = fastSpatial,
                    label = "pill_scale_$index"
                )

                val itemShape = RoundedCornerShape(cornerRadius)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 42.dp)
                        .graphicsLayer {
                            scaleX = pillScale
                            scaleY = pillScale
                        }
                        .clip(itemShape)
                        .background(containerColor)
                        .clickable(
                            role = Role.Tab,
                            onClick = { onSelected(index) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (options.size >= 4) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = contentColor,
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

/**
 * Clean expressive section header with optional subtitle and trailing action button.
 */
@Composable
fun ExpressiveSectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * Floating pill Material 3 Expressive navigation bar with bouncy active pill, icon scale overshoot,
 * and optional live status badge dot/text.
 */
@Composable
fun ExpressiveFloatingNavBar(
    items: List<NavTabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val fastSpatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Color>()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                val pillColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        Color.Transparent
                    },
                    animationSpec = fastEffects,
                    label = "nav_pill_color_$index"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = fastEffects,
                    label = "nav_content_color_$index"
                )
                val iconScale = remember { Animatable(1f) }
                LaunchedEffect(isSelected) {
                    if (isSelected) {
                        iconScale.snapTo(0.84f)
                        iconScale.animateTo(
                            targetValue = 1.12f,
                            animationSpec = spring(
                                dampingRatio = 0.5f,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                        iconScale.animateTo(
                            targetValue = 1f,
                            animationSpec = fastSpatial
                        )
                    } else {
                        iconScale.animateTo(1f, animationSpec = fastSpatial)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(pillColor)
                        .clickable(
                            role = Role.Tab,
                            onClick = { onSelect(index) }
                        )
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.icon,
                                contentDescription = item.label,
                                tint = contentColor,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale.value
                                        scaleY = iconScale.value
                                    }
                            )
                            if (!item.badgeText.isNullOrBlank()) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 12.dp, y = (-5).dp)
                                ) {
                                    Text(
                                        text = item.badgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
