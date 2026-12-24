package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.CalculatorError
import com.example.ui.CalculatorUiState
import com.example.ui.theme.LocalCalculatorPalette

@Composable
fun CalculatorDisplay(
    state: CalculatorUiState,
    onCopyResult: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCalculatorPalette.current
    val scrollState = rememberScrollState()
    val displayText = state.formattedExpression
    val errorText = when (state.error) {
        CalculatorError.DIVIDE_BY_ZERO -> stringResource(R.string.error_divide_by_zero)
        CalculatorError.INVALID_EXPRESSION -> stringResource(R.string.error_invalid_expression)
        null -> null
    }

    LaunchedEffect(displayText) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val primaryFontSize = computePrimaryFontSize(displayText.length, state.isResultShown)
    val expressionLabel = stringResource(R.string.label_expression)
    val previewLabel = stringResource(R.string.label_result_preview)
    val copyLabel = stringResource(R.string.action_copy_result)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(palette.displayTop, palette.displayBottom),
                ),
            )
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End,
    ) {
        // Completed expression breadcrumb (e.g., "125 × 8 =")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = state.lastCompletedExpression.isNotEmpty() && errorText == null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut(),
            ) {
                Text(
                    text = state.lastCompletedExpression,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Normal,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.testTag("completed_expression_text"),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Main readout — horizontally scrollable for very long expressions, tap to copy
        val canCopy = displayText.isNotEmpty() && displayText != "0" && errorText == null
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(
                    enabled = canCopy,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { onCopyResult(displayText.replace(",", "")) },
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            if (state.isResultShown && canCopy) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = copyLabel,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(18.dp),
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f, fill = true)
                    .horizontalScroll(scrollState),
                contentAlignment = Alignment.CenterEnd,
            ) {
                AnimatedContent(
                    targetState = displayText,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "display_readout",
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = primaryFontSize,
                            lineHeight = primaryFontSize * 1.12f,
                            fontWeight = if (state.isResultShown) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = if (errorText != null) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        },
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .semantics { contentDescription = "$expressionLabel: $text" }
                            .testTag("display_text"),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Live preview or inline error indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            when {
                errorText != null -> {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        modifier = Modifier.testTag("error_text"),
                    )
                }

                state.previewResult.isNotEmpty() -> {
                    Text(
                        text = "= ${state.previewResult}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Normal,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .semantics { contentDescription = "$previewLabel: ${state.previewResult}" }
                            .testTag("preview_text"),
                    )
                }
            }
        }
    }
}

private fun computePrimaryFontSize(length: Int, isResult: Boolean): TextUnit {
    return when {
        length <= 7 -> if (isResult) 66.sp else 62.sp
        length <= 10 -> 50.sp
        length <= 13 -> 40.sp
        length <= 17 -> 34.sp
        else -> 28.sp
    }
}
