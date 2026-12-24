package com.example.ui

import androidx.compose.runtime.Immutable

@Immutable
data class CalculationHistoryItem(
    val id: Long,
    val expressionDisplay: String,
    val rawExpression: String,
    val formattedResult: String,
    val rawResult: String,
)

enum class CalculatorError {
    DIVIDE_BY_ZERO,
    INVALID_EXPRESSION,
}

@Immutable
data class CalculatorUiState(
    val expression: String = "",
    val formattedExpression: String = "0",
    val previewResult: String = "",
    val lastCompletedExpression: String = "",
    val isResultShown: Boolean = false,
    val error: CalculatorError? = null,
    val history: List<CalculationHistoryItem> = emptyList(),
    val isHistorySheetOpen: Boolean = false,
    val darkThemeOverride: Boolean? = null,
)
