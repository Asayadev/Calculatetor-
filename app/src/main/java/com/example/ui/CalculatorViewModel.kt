package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.domain.CalculatorEngine
import com.example.domain.EvalResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private var nextHistoryId = 1L

    fun onDigit(digit: String) {
        if (digit.length != 1 || !digit[0].isDigit()) return
        _uiState.update { state ->
            val base = if (state.isResultShown || state.error != null) "" else state.expression
            val updated = appendDigit(base, digit)
            buildState(state.copy(error = null, isResultShown = false, lastCompletedExpression = ""), updated)
        }
    }

    fun onDecimal() {
        _uiState.update { state ->
            val base = if (state.isResultShown || state.error != null) "" else state.expression
            val currentSegment = lastNumberSegment(base)
            if (currentSegment.contains('.')) return@update state
            val updated = when {
                base.isEmpty() -> "0."
                CalculatorEngine.isOperator(base.last()) || base.last() == '(' -> "${base}0."
                base.last() == ')' || base.last() == '%' -> "${base}×0."
                else -> "$base."
            }
            buildState(state.copy(error = null, isResultShown = false, lastCompletedExpression = ""), updated)
        }
    }

    fun onOperator(symbol: String) {
        if (symbol.length != 1 || !CalculatorEngine.isOperator(symbol[0])) return
        _uiState.update { state ->
            if (state.error != null) return@update state
            val base = state.expression
            if (base.isEmpty()) {
                return@update if (symbol == CalculatorEngine.SYMBOL_SUBTRACT) {
                    buildState(state.copy(isResultShown = false, lastCompletedExpression = ""), symbol)
                } else {
                    state
                }
            }
            if (base == CalculatorEngine.SYMBOL_SUBTRACT) {
                return@update if (symbol == CalculatorEngine.SYMBOL_ADD) {
                    buildState(state.copy(isResultShown = false), "")
                } else {
                    state
                }
            }

            val updated = when {
                CalculatorEngine.isOperator(base.last()) -> base.dropLast(1) + symbol
                base.last() == '.' -> base.dropLast(1) + symbol
                else -> base + symbol
            }
            buildState(
                state.copy(error = null, isResultShown = false, lastCompletedExpression = ""),
                updated,
            )
        }
    }

    fun onPercent() {
        _uiState.update { state ->
            if (state.error != null || state.expression.isEmpty()) return@update state
            val last = state.expression.last()
            if (last.isDigit() || last == ')' || last == '%') {
                val updated = state.expression + "%"
                buildState(state.copy(error = null, isResultShown = false, lastCompletedExpression = ""), updated)
            } else {
                state
            }
        }
    }

    fun onToggleSign() {
        _uiState.update { state ->
            if (state.error != null) return@update state
            val expr = state.expression
            if (expr.isEmpty()) {
                return@update buildState(state, CalculatorEngine.SYMBOL_SUBTRACT)
            }
            if (expr == CalculatorEngine.SYMBOL_SUBTRACT) {
                return@update buildState(state, "")
            }

            // If a wrapped negative operand like (−5) sits at the end, unwrap it.
            val wrappedNegRegex = Regex("""\(−(\d+(?:\.\d+)?)\)$""")
            val wrappedMatch = wrappedNegRegex.find(expr)
            if (wrappedMatch != null) {
                val updated = expr.substring(0, wrappedMatch.range.first) + wrappedMatch.groupValues[1]
                return@update buildState(state.copy(isResultShown = false, lastCompletedExpression = ""), updated)
            }

            // If the whole expression is just a negative number like −5, remove the sign.
            if (expr.startsWith(CalculatorEngine.SYMBOL_SUBTRACT) &&
                expr.drop(1).all { it.isDigit() || it == '.' }
            ) {
                val updated = expr.drop(1)
                return@update buildState(state.copy(isResultShown = false, lastCompletedExpression = ""), updated)
            }

            // Otherwise wrap the trailing numeric token with (−...).
            val trailingNumber = Regex("""(\d+(?:\.\d+)?)$""").find(expr)
            val updated = if (trailingNumber != null) {
                val prefix = expr.substring(0, trailingNumber.range.first)
                val num = trailingNumber.groupValues[1]
                if (prefix.isEmpty()) {
                    "${CalculatorEngine.SYMBOL_SUBTRACT}$num"
                } else {
                    "$prefix(${CalculatorEngine.SYMBOL_SUBTRACT}$num)"
                }
            } else {
                expr
            }
            buildState(state.copy(isResultShown = false, lastCompletedExpression = ""), updated)
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            if (state.error != null) {
                return@update buildState(state.copy(error = null, isResultShown = false, lastCompletedExpression = ""), "")
            }
            if (state.isResultShown) {
                return@update buildState(state.copy(isResultShown = false, lastCompletedExpression = ""), "")
            }
            if (state.expression.isEmpty()) return@update state
            val updated = state.expression.dropLast(1)
            buildState(state.copy(error = null), updated)
        }
    }

    fun onClear() {
        _uiState.update { state ->
            state.copy(
                expression = "",
                formattedExpression = "0",
                previewResult = "",
                lastCompletedExpression = "",
                isResultShown = false,
                error = null,
            )
        }
    }

    fun onEquals() {
        _uiState.update { state ->
            val expr = state.expression.trim()
            if (expr.isEmpty() || state.error != null) return@update state
            if (CalculatorEngine.isOperator(expr.last())) return@update state

            when (val result = CalculatorEngine.evaluate(expr)) {
                is EvalResult.Success -> {
                    val displayExpr = CalculatorEngine.formatExpressionDisplay(expr)
                    val shouldRecord = expr.drop(1).any {
                        CalculatorEngine.isOperator(it) || it == '%'
                    }
                    val updatedHistory = if (shouldRecord) {
                        val item = CalculationHistoryItem(
                            id = nextHistoryId++,
                            expressionDisplay = displayExpr,
                            rawExpression = expr,
                            formattedResult = result.formatted,
                            rawResult = result.raw,
                        )
                        (listOf(item) + state.history).take(MAX_HISTORY_ITEMS)
                    } else {
                        state.history
                    }
                    val rawNormalized = result.raw.replace("-", CalculatorEngine.SYMBOL_SUBTRACT)
                    state.copy(
                        expression = rawNormalized,
                        formattedExpression = result.formatted,
                        previewResult = "",
                        lastCompletedExpression = if (shouldRecord) "$displayExpr =" else "",
                        isResultShown = true,
                        error = null,
                        history = updatedHistory,
                    )
                }

                EvalResult.DivideByZero -> {
                    state.copy(
                        previewResult = "",
                        error = CalculatorError.DIVIDE_BY_ZERO,
                        isResultShown = false,
                    )
                }

                EvalResult.Invalid -> {
                    state.copy(
                        previewResult = "",
                        error = CalculatorError.INVALID_EXPRESSION,
                        isResultShown = false,
                    )
                }
            }
        }
    }

    fun onHistoryItemSelected(item: CalculationHistoryItem) {
        _uiState.update { state ->
            val rawNormalized = item.rawResult.replace("-", CalculatorEngine.SYMBOL_SUBTRACT)
            state.copy(
                expression = rawNormalized,
                formattedExpression = item.formattedResult,
                previewResult = "",
                lastCompletedExpression = "${item.expressionDisplay} =",
                isResultShown = true,
                error = null,
                isHistorySheetOpen = false,
            )
        }
    }

    fun onClearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun setHistorySheetOpen(open: Boolean) {
        _uiState.update { it.copy(isHistorySheetOpen = open) }
    }

    fun toggleTheme(currentlyDark: Boolean) {
        _uiState.update { it.copy(darkThemeOverride = !currentlyDark) }
    }

    private fun buildState(base: CalculatorUiState, newExpression: String): CalculatorUiState {
        val display = CalculatorEngine.formatExpressionDisplay(newExpression)
        val preview = CalculatorEngine.evaluatePreview(newExpression)?.formatted.orEmpty()
        return base.copy(
            expression = newExpression,
            formattedExpression = display,
            previewResult = preview,
        )
    }

    private fun appendDigit(expression: String, digit: String): String {
        if (expression.isEmpty()) return digit
        val last = expression.last()
        if (last == ')' || last == '%') {
            return "${expression}×$digit"
        }
        val segment = lastNumberSegment(expression)
        return when {
            segment == "0" -> expression.dropLast(1) + digit
            expression.length >= MAX_EXPRESSION_LENGTH -> expression
            else -> expression + digit
        }
    }

    private fun lastNumberSegment(expression: String): String {
        val sb = StringBuilder()
        for (i in expression.length - 1 downTo 0) {
            val ch = expression[i]
            if (ch.isDigit() || ch == '.') {
                sb.append(ch)
            } else {
                break
            }
        }
        return sb.reverse().toString()
    }

    companion object {
        private const val MAX_HISTORY_ITEMS = 50
        private const val MAX_EXPRESSION_LENGTH = 60
    }
}
