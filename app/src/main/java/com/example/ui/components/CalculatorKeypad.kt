package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.CalculatorEngine
import com.example.ui.theme.LocalCalculatorPalette

enum class KeyStyle {
    NUMBER,
    FUNCTION,
    OPERATOR,
    EQUALS,
}

data class KeypadActions(
    val onDigit: (String) -> Unit,
    val onDecimal: () -> Unit,
    val onOperator: (String) -> Unit,
    val onPercent: () -> Unit,
    val onToggleSign: () -> Unit,
    val onBackspace: () -> Unit,
    val onClear: () -> Unit,
    val onEquals: () -> Unit,
)

@Composable
fun CalculatorKeypad(
    activeTrailingOperator: String?,
    actions: KeypadActions,
    modifier: Modifier = Modifier,
) {
    val gap = 12.dp
    val keyClearDesc = stringResource(R.string.key_clear)
    val keyBackspaceDesc = stringResource(R.string.key_backspace)
    val keyPercentDesc = stringResource(R.string.key_percent)
    val keyDivideDesc = stringResource(R.string.key_divide)
    val keyMultiplyDesc = stringResource(R.string.key_multiply)
    val keySubtractDesc = stringResource(R.string.key_subtract)
    val keyAddDesc = stringResource(R.string.key_add)
    val keyEqualsDesc = stringResource(R.string.key_equals)
    val keyNegateDesc = stringResource(R.string.key_negate)
    val keyDecimalDesc = stringResource(R.string.key_decimal)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        // Row 1: AC, Backspace, %, ÷
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            CalculatorKey(
                label = "AC",
                style = KeyStyle.FUNCTION,
                testTag = "key_clear",
                accessibilityLabel = keyClearDesc,
                onClick = actions.onClear,
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
            CalculatorKey(
                label = "",
                icon = Icons.AutoMirrored.Outlined.Backspace,
                style = KeyStyle.FUNCTION,
                testTag = "key_backspace",
                accessibilityLabel = keyBackspaceDesc,
                onClick = actions.onBackspace,
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
            CalculatorKey(
                label = "%",
                style = KeyStyle.FUNCTION,
                testTag = "key_percent",
                accessibilityLabel = keyPercentDesc,
                onClick = actions.onPercent,
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
            CalculatorKey(
                label = CalculatorEngine.SYMBOL_DIVIDE,
                style = KeyStyle.OPERATOR,
                isActive = activeTrailingOperator == CalculatorEngine.SYMBOL_DIVIDE,
                testTag = "key_divide",
                accessibilityLabel = keyDivideDesc,
                onClick = { actions.onOperator(CalculatorEngine.SYMBOL_DIVIDE) },
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
        }

        // Row 2: 7, 8, 9, ×
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            DigitKey("7", actions.onDigit, Modifier.weight(1f).fillMaxSize())
            DigitKey("8", actions.onDigit, Modifier.weight(1f).fillMaxSize())
            DigitKey("9", actions.onDigit, Modifier.weight(1f).fillMaxSize())
            CalculatorKey(
                label = CalculatorEngine.SYMBOL_MULTIPLY,
                style = KeyStyle.OPERATOR,
                isActive = activeTrailingOperator == CalculatorEngine.SYMBOL_MULTIPLY,
                testTag = "key_multiply",
                accessibilityLabel = keyMultiplyDesc,
                onClick = { actions.onOperator(CalculatorEngine.SYMBOL_MULTIPLY) },
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
        }

        // Row 3: 4, 5, 6, −
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            DigitKey("4", actions.onDigit, Modifier.weight(1f).fillMaxSize())
            DigitKey("5", actions.onDigit, Modifier.weight(1f).fillMaxSize())
            DigitKey("6", actions.onDigit, Modifier.weight(1f).fillMaxSize())
            CalculatorKey(
                label = CalculatorEngine.SYMBOL_SUBTRACT,
                style = KeyStyle.OPERATOR,
                isActive = activeTrailingOperator == CalculatorEngine.SYMBOL_SUBTRACT,
                testTag = "key_subtract",
                accessibilityLabel = keySubtractDesc,
                onClick = { actions.onOperator(CalculatorEngine.SYMBOL_SUBTRACT) },
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
        }

        // Row 4: 1, 2, 3, +
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            DigitKey("1", actions.onDigit, Modifier.weight(1f).fillMaxSize())
            DigitKey("2", actions.onDigit, Modifier.weight(1f).fillMaxSize())
            DigitKey("3", actions.onDigit, Modifier.weight(1f).fillMaxSize())
            CalculatorKey(
                label = CalculatorEngine.SYMBOL_ADD,
                style = KeyStyle.OPERATOR,
                isActive = activeTrailingOperator == CalculatorEngine.SYMBOL_ADD,
                testTag = "key_add",
                accessibilityLabel = keyAddDesc,
                onClick = { actions.onOperator(CalculatorEngine.SYMBOL_ADD) },
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
        }

        // Row 5: ±, 0, ., =
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            CalculatorKey(
                label = "±",
                style = KeyStyle.NUMBER,
                testTag = "key_negate",
                accessibilityLabel = keyNegateDesc,
                onClick = actions.onToggleSign,
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
            DigitKey("0", actions.onDigit, Modifier.weight(1f).fillMaxSize())
            CalculatorKey(
                label = ".",
                style = KeyStyle.NUMBER,
                testTag = "key_decimal",
                accessibilityLabel = keyDecimalDesc,
                onClick = actions.onDecimal,
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
            CalculatorKey(
                label = "=",
                style = KeyStyle.EQUALS,
                isStrongHaptic = true,
                testTag = "key_equals",
                accessibilityLabel = keyEqualsDesc,
                onClick = actions.onEquals,
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
        }
    }
}

@Composable
private fun DigitKey(
    digit: String,
    onDigit: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    CalculatorKey(
        label = digit,
        style = KeyStyle.NUMBER,
        testTag = "key_$digit",
        accessibilityLabel = digit,
        onClick = { onDigit(digit) },
        modifier = modifier,
    )
}

@Composable
private fun CalculatorKey(
    label: String,
    style: KeyStyle,
    testTag: String,
    accessibilityLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isActive: Boolean = false,
    isStrongHaptic: Boolean = false,
) {
    val palette = LocalCalculatorPalette.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "key_scale",
    )

    val targetBg = when (style) {
        KeyStyle.NUMBER -> palette.numberKeyBg
        KeyStyle.FUNCTION -> palette.functionKeyBg
        KeyStyle.OPERATOR -> if (isActive) palette.activeOperatorBg else palette.operatorKeyBg
        KeyStyle.EQUALS -> palette.equalsKeyBg
    }
    val targetContent = when (style) {
        KeyStyle.NUMBER -> palette.numberKeyText
        KeyStyle.FUNCTION -> palette.functionKeyText
        KeyStyle.OPERATOR -> if (isActive) palette.activeOperatorText else palette.operatorKeyText
        KeyStyle.EQUALS -> palette.equalsKeyText
    }

    val containerColor by animateColorAsState(
        targetValue = targetBg,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "key_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = targetContent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "key_fg",
    )

    val border: BorderStroke? = if (style == KeyStyle.NUMBER && !palette.isDark) {
        BorderStroke(1.dp, palette.keyBorder)
    } else if (style == KeyStyle.NUMBER && palette.isDark) {
        BorderStroke(1.dp, palette.keyBorder.copy(alpha = 0.7f))
    } else {
        null
    }

    val shape = RoundedCornerShape(24.dp)

    Surface(
        onClick = {
            haptic.performHapticFeedback(
                if (isStrongHaptic) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
            )
            onClick()
        },
        interactionSource = interactionSource,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = border,
        shadowElevation = if (style == KeyStyle.EQUALS) 4.dp else if (style == KeyStyle.NUMBER && !palette.isDark) 1.dp else 0.dp,
        modifier = modifier
            .heightIn(min = 52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { contentDescription = accessibilityLabel }
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(26.dp),
                )
            } else {
                val fontSize = when (style) {
                    KeyStyle.OPERATOR, KeyStyle.EQUALS -> 32.sp
                    KeyStyle.FUNCTION -> 22.sp
                    KeyStyle.NUMBER -> if (label == "±") 26.sp else 28.sp
                }
                val fontWeight = when (style) {
                    KeyStyle.EQUALS, KeyStyle.OPERATOR -> FontWeight.Medium
                    KeyStyle.FUNCTION -> FontWeight.SemiBold
                    KeyStyle.NUMBER -> FontWeight.Medium
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = fontSize,
                        fontWeight = fontWeight,
                        color = contentColor,
                        fontFeatureSettings = "tnum",
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}
