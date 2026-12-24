package com.example.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

sealed interface EvalResult {
    data class Success(
        val value: BigDecimal,
        val formatted: String,
        val raw: String,
    ) : EvalResult

    data object DivideByZero : EvalResult
    data object Invalid : EvalResult
}

object CalculatorEngine {

    const val SYMBOL_ADD = "+"
    const val SYMBOL_SUBTRACT = "−"
    const val SYMBOL_MULTIPLY = "×"
    const val SYMBOL_DIVIDE = "÷"
    const val SYMBOL_PERCENT = "%"

    private val OPERATORS = setOf('+', '−', '×', '÷')
    private val MATH_CONTEXT = MathContext(15, RoundingMode.HALF_UP)
    private val SCIENTIFIC_HIGH = BigDecimal("1E12")
    private val SCIENTIFIC_LOW = BigDecimal("1E-7")

    fun isOperator(ch: Char): Boolean = ch in OPERATORS

    fun evaluate(expression: String): EvalResult {
        val cleaned = expression
            .replace(",", "")
            .replace("-", "−")
            .replace("*", "×")
            .replace("/", "÷")
            .replace(" ", "")
            .trim()

        if (cleaned.isEmpty()) return EvalResult.Invalid

        // Strip trailing operator or decimal point for live preview only via evaluatePreview.
        return try {
            val parser = ExpressionParser(cleaned)
            val result = parser.parse()
            if (!parser.isAtEnd()) {
                EvalResult.Invalid
            } else {
                val normalized = normalize(result)
                EvalResult.Success(
                    value = normalized,
                    formatted = formatResult(normalized),
                    raw = formatRaw(normalized),
                )
            }
        } catch (_: ArithmeticException) {
            EvalResult.DivideByZero
        } catch (_: IllegalArgumentException) {
            EvalResult.Invalid
        }
    }

    fun evaluatePreview(expression: String): EvalResult.Success? {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) return null
        val lastChar = trimmed.last()
        // Only show live preview when expression contains a binary operator or percent
        val hasCalculation = trimmed.drop(1).any { isOperator(it) || it == '%' }
        if (!hasCalculation) return null
        if (isOperator(lastChar) || lastChar == '.' || lastChar == '(') return null

        return evaluate(trimmed) as? EvalResult.Success
    }

    /** Formats a live expression string with thousands commas inside each numeric segment. */
    fun formatExpressionDisplay(expression: String): String {
        if (expression.isEmpty()) return "0"
        val sb = StringBuilder(expression.length + 8)
        var i = 0
        while (i < expression.length) {
            val ch = expression[i]
            if (ch.isDigit() || ch == '.') {
                val start = i
                while (i < expression.length && (expression[i].isDigit() || expression[i] == '.')) {
                    i++
                }
                sb.append(formatNumberToken(expression.substring(start, i)))
            } else if (isOperator(ch)) {
                val prev = expression.getOrNull(i - 1)
                val isUnaryMinus = ch == '−' && (prev == null || prev == '(' || isOperator(prev))
                if (isUnaryMinus) {
                    sb.append('−')
                } else {
                    sb.append(' ').append(ch).append(' ')
                }
                i++
            } else {
                sb.append(ch)
                i++
            }
        }
        return sb.toString()
    }

    private fun formatNumberToken(token: String): String {
        val dotIndex = token.indexOf('.')
        val integerPart = if (dotIndex >= 0) token.substring(0, dotIndex) else token
        val fractionalPart = if (dotIndex >= 0) token.substring(dotIndex) else ""

        if (integerPart.isEmpty()) return fractionalPart

        val formattedInt = StringBuilder()
        var count = 0
        for (i in integerPart.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0) {
                formattedInt.append(',')
            }
            formattedInt.append(integerPart[i])
            count++
        }
        return formattedInt.reverse().toString() + fractionalPart
    }

    fun formatResult(value: BigDecimal): String {
        val absValue = value.abs()
        if (absValue.compareTo(BigDecimal.ZERO) == 0) return "0"

        if (absValue >= SCIENTIFIC_HIGH || absValue < SCIENTIFIC_LOW) {
            val symbols = DecimalFormatSymbols(Locale.US)
            val formatter = DecimalFormat("0.######E0", symbols)
            return formatter.format(value)
                .replace("E-", "e−")
                .replace("E", "e+")
        }

        val plain = value.toPlainString()
        val isNegative = plain.startsWith("-")
        val unsigned = if (isNegative) plain.substring(1) else plain
        val formatted = formatNumberToken(unsigned)
        return if (isNegative) "−$formatted" else formatted
    }

    fun formatRaw(value: BigDecimal): String {
        val absValue = value.abs()
        if (absValue.compareTo(BigDecimal.ZERO) == 0) return "0"
        return if (absValue >= SCIENTIFIC_HIGH || absValue < SCIENTIFIC_LOW) {
            value.stripTrailingZeros().toString()
        } else {
            value.stripTrailingZeros().toPlainString()
        }
    }

    private fun normalize(value: BigDecimal): BigDecimal {
        val rounded = value.round(MATH_CONTEXT).stripTrailingZeros()
        return if (rounded.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else rounded
    }

    private class ExpressionParser(private val input: String) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= input.length

        fun parse(): BigDecimal = parseAdditive()

        private fun parseAdditive(): BigDecimal {
            var left = parseMultiplicative()
            while (pos < input.length) {
                val op = input[pos]
                if (op != '+' && op != '−') break
                pos++
                val percentStart = pos
                var right = parseMultiplicative()
                // Support everyday percentage arithmetic: e.g., 200 + 10% = 220
                if (wasTrailingPercent(percentStart, pos)) {
                    right = left.multiply(right, MATH_CONTEXT)
                }
                left = if (op == '+') {
                    left.add(right, MATH_CONTEXT)
                } else {
                    left.subtract(right, MATH_CONTEXT)
                }
            }
            return left
        }

        private fun parseMultiplicative(): BigDecimal {
            var left = parseUnary()
            while (pos < input.length) {
                val op = input[pos]
                if (op != '×' && op != '÷') break
                pos++
                val right = parseUnary()
                left = if (op == '×') {
                    left.multiply(right, MATH_CONTEXT)
                } else {
                    if (right.compareTo(BigDecimal.ZERO) == 0) {
                        throw ArithmeticException("Division by zero")
                    }
                    left.divide(right, MATH_CONTEXT)
                }
            }
            return left
        }

        private fun parseUnary(): BigDecimal {
            if (pos < input.length && input[pos] == '−') {
                pos++
                return parseUnary().negate()
            }
            if (pos < input.length && input[pos] == '+') {
                pos++
                return parseUnary()
            }
            return parsePostfix()
        }

        private fun parsePostfix(): BigDecimal {
            var value = parsePrimary()
            while (pos < input.length && input[pos] == '%') {
                pos++
                value = value.divide(BigDecimal(100), MATH_CONTEXT)
            }
            return value
        }

        private fun parsePrimary(): BigDecimal {
            if (pos >= input.length) throw IllegalArgumentException("Unexpected end")

            if (input[pos] == '(') {
                pos++
                val value = parseAdditive()
                if (pos >= input.length || input[pos] != ')') {
                    throw IllegalArgumentException("Missing closing parenthesis")
                }
                pos++
                return value
            }

            val start = pos
            var hasDot = false
            while (pos < input.length) {
                val ch = input[pos]
                if (ch.isDigit()) {
                    pos++
                } else if (ch == '.' && !hasDot) {
                    hasDot = true
                    pos++
                } else {
                    break
                }
            }

            if (start == pos) throw IllegalArgumentException("Expected number at $pos")
            val numberStr = input.substring(start, pos)
            if (numberStr == ".") throw IllegalArgumentException("Standalone decimal")
            return BigDecimal(numberStr)
        }

        /**
         * Returns true when the sub-expression between [start] and [end] is simply
         * a single number literal followed by '%' (e.g., "10%"), so "200 + 10%"
         * evaluates as 200 + (200 * 0.10).
         */
        private fun wasTrailingPercent(start: Int, end: Int): Boolean {
            if (end <= start + 1 || input[end - 1] != '%') return false
            val body = input.substring(start, end - 1)
            return body.isNotEmpty() && body.all { it.isDigit() || it == '.' }
        }
    }
}
