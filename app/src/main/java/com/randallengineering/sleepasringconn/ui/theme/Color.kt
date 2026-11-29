package com.randallengineering.sleepasringconn.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ============================================================================
// Material 3 Expressive Palettes — Nocturnal Twilight, Sunrise Coral & Mint
// ============================================================================

val ExpressiveDarkColorScheme = darkColorScheme(
    primary = Color(0xFFC6B3FF),
    onPrimary = Color(0xFF2B1272),
    primaryContainer = Color(0xFF45308C),
    onPrimaryContainer = Color(0xFFEBE3FF),
    secondary = Color(0xFF7CE8D8),
    onSecondary = Color(0xFF003731),
    secondaryContainer = Color(0xFF0E4D47),
    onSecondaryContainer = Color(0xFFB5FFF3),
    tertiary = Color(0xFFFFB59D),
    onTertiary = Color(0xFF561D0D),
    tertiaryContainer = Color(0xFF732E1C),
    onTertiaryContainer = Color(0xFFFFDBD0),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF10121C),
    onBackground = Color(0xFFE6E3F0),
    surface = Color(0xFF10121C),
    onSurface = Color(0xFFE6E3F0),
    surfaceVariant = Color(0xFF282D42),
    onSurfaceVariant = Color(0xFFC4C0D6),
    surfaceTint = Color(0xFFC6B3FF),
    inverseSurface = Color(0xFFE6E3F0),
    inverseOnSurface = Color(0xFF1E2233),
    inversePrimary = Color(0xFF5A3EC8),
    outline = Color(0xFF8F8BA3),
    outlineVariant = Color(0xFF3E4259),
    scrim = Color(0xFF000000),
    surfaceDim = Color(0xFF0B0D15),
    surfaceBright = Color(0xFF333952),
    surfaceContainerLowest = Color(0xFF0B0D15),
    surfaceContainerLow = Color(0xFF171A27),
    surfaceContainer = Color(0xFF1E2233),
    surfaceContainerHigh = Color(0xFF282D42),
    surfaceContainerHighest = Color(0xFF333952)
)

val ExpressiveLightColorScheme = lightColorScheme(
    primary = Color(0xFF5A3EC8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE7DEFF),
    onPrimaryContainer = Color(0xFF1C0062),
    secondary = Color(0xFF006B61),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF9DF2E5),
    onSecondaryContainer = Color(0xFF00201C),
    tertiary = Color(0xFFAD3D24),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDBD0),
    onTertiaryContainer = Color(0xFF3B0900),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFBF8FF),
    onBackground = Color(0xFF1B1926),
    surface = Color(0xFFFBF8FF),
    onSurface = Color(0xFF1B1926),
    surfaceVariant = Color(0xFFE5DCF4),
    onSurfaceVariant = Color(0xFF494458),
    surfaceTint = Color(0xFF5A3EC8),
    inverseSurface = Color(0xFF2F2C3B),
    inverseOnSurface = Color(0xFFF4EFFC),
    inversePrimary = Color(0xFFC6B3FF),
    outline = Color(0xFF7A748A),
    outlineVariant = Color(0xFFCBC3DA),
    scrim = Color(0xFF000000),
    surfaceDim = Color(0xFFDDD2EF),
    surfaceBright = Color(0xFFFBF8FF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4EFFC),
    surfaceContainer = Color(0xFFEDE6F8),
    surfaceContainerHigh = Color(0xFFE5DCF4),
    surfaceContainerHighest = Color(0xFFDDD2EF)
)

// ============================================================================
// Semantic Biometric, Sleep Stage & Alarm Accents
// ============================================================================

val HeartRateRed = Color(0xFFFF5A6E)
val HrvViolet = Color(0xFFBA68FF)
val Spo2Blue = Color(0xFF4C9BFF)
val TempAmber = Color(0xFFFFB340)
val StepsGreen = Color(0xFF2CE69B)
val SleepPurple = Color(0xFF8C6EFF)
val DeepSleepBlue = Color(0xFF6B8CFF)
val RemSleepCyan = Color(0xFF26D7FF)
val LightSleepTeal = Color(0xFF2EE6B8)
val AwakeSleepOrange = Color(0xFFFF9A44)
val BatteryGreen = Color(0xFF2CE69B)
val SunriseGold = Color(0xFFFFCC4D)
val SunriseCoral = Color(0xFFFF7A6B)
val TwilightIndigo = Color(0xFF5D46D4)

@Immutable
data class SemanticColors(
    val heartRate: Color,
    val hrv: Color,
    val spo2: Color,
    val temp: Color,
    val steps: Color,
    val sleep: Color,
    val deepSleep: Color,
    val remSleep: Color,
    val lightSleep: Color,
    val awake: Color,
    val battery: Color,
    val sunriseGold: Color,
    val sunriseCoral: Color
)

val DarkSemanticColors = SemanticColors(
    heartRate = HeartRateRed,
    hrv = HrvViolet,
    spo2 = Spo2Blue,
    temp = TempAmber,
    steps = StepsGreen,
    sleep = SleepPurple,
    deepSleep = DeepSleepBlue,
    remSleep = RemSleepCyan,
    lightSleep = LightSleepTeal,
    awake = AwakeSleepOrange,
    battery = BatteryGreen,
    sunriseGold = SunriseGold,
    sunriseCoral = SunriseCoral
)

val LightSemanticColors = SemanticColors(
    heartRate = Color(0xFFC41E3A),
    hrv = Color(0xFF7B2CBF),
    spo2 = Color(0xFF1558B0),
    temp = Color(0xFF9A5B00),
    steps = Color(0xFF007A4B),
    sleep = Color(0xFF5A3EC8),
    deepSleep = Color(0xFF3352B8),
    remSleep = Color(0xFF006B8F),
    lightSleep = Color(0xFF00755E),
    awake = Color(0xFFB54D00),
    battery = Color(0xFF007A4B),
    sunriseGold = Color(0xFF8A6000),
    sunriseCoral = Color(0xFFB33828)
)

val LocalSemanticColors = staticCompositionLocalOf { DarkSemanticColors }

