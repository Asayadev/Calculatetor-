package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CalculatorPalette(
    val displayTop: Color,
    val displayBottom: Color,
    val numberKeyBg: Color,
    val numberKeyText: Color,
    val keyBorder: Color,
    val functionKeyBg: Color,
    val functionKeyText: Color,
    val operatorKeyBg: Color,
    val operatorKeyText: Color,
    val activeOperatorBg: Color,
    val activeOperatorText: Color,
    val equalsKeyBg: Color,
    val equalsKeyText: Color,
    val subtleDivider: Color,
    val isDark: Boolean,
)

private val LightCalculatorPalette = CalculatorPalette(
    displayTop = LightDisplayTop,
    displayBottom = LightBackground,
    numberKeyBg = LightSurface,
    numberKeyText = LightTextPrimary,
    keyBorder = LightSurfaceBorder,
    functionKeyBg = LightSurfaceVariant,
    functionKeyText = LightTextPrimary,
    operatorKeyBg = LightOperatorBg,
    operatorKeyText = LightOperatorText,
    activeOperatorBg = EmberOrange,
    activeOperatorText = Color.White,
    equalsKeyBg = EmberOrange,
    equalsKeyText = Color.White,
    subtleDivider = LightSurfaceBorder,
    isDark = false,
)

private val DarkCalculatorPalette = CalculatorPalette(
    displayTop = DarkDisplayTop,
    displayBottom = DarkBackground,
    numberKeyBg = DarkSurface,
    numberKeyText = DarkTextPrimary,
    keyBorder = DarkSurfaceBorder,
    functionKeyBg = DarkSurfaceVariant,
    functionKeyText = DarkTextPrimary,
    operatorKeyBg = DarkOperatorBg,
    operatorKeyText = DarkOperatorText,
    activeOperatorBg = EmberOrange,
    activeOperatorText = Color.White,
    equalsKeyBg = EmberOrange,
    equalsKeyText = Color.White,
    subtleDivider = DarkSurfaceBorder,
    isDark = true,
)

val LocalCalculatorPalette = staticCompositionLocalOf { LightCalculatorPalette }

private val DarkColorScheme = darkColorScheme(
    primary = EmberOrange,
    onPrimary = Color.White,
    primaryContainer = EmberContainerDark,
    onPrimaryContainer = EmberOrangeSoft,
    secondary = DarkSurfaceVariant,
    onSecondary = DarkTextPrimary,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outlineVariant = DarkSurfaceBorder,
    error = DarkError,
)

private val LightColorScheme = lightColorScheme(
    primary = EmberOrange,
    onPrimary = Color.White,
    primaryContainer = EmberContainerLight,
    onPrimaryContainer = EmberOrangePressed,
    secondary = LightSurfaceVariant,
    onSecondary = LightTextPrimary,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outlineVariant = LightSurfaceBorder,
    error = LightError,
)

private val CalculatorShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun CalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val calcPalette = if (darkTheme) DarkCalculatorPalette else LightCalculatorPalette

    CompositionLocalProvider(LocalCalculatorPalette provides calcPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = CalculatorShapes,
            content = content,
        )
    }
}
