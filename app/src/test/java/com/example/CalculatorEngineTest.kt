package com.example

import com.example.domain.CalculatorEngine
import com.example.domain.EvalResult
import com.example.ui.CalculatorError
import com.example.ui.CalculatorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    @Test
    fun exactDecimalAddition() {
        val result = CalculatorEngine.evaluate("0.1+0.2") as EvalResult.Success
        assertEquals("0.3", result.formatted)
    }

    @Test
    fun respectsOperatorPrecedence() {
        val result = CalculatorEngine.evaluate("2+3×4") as EvalResult.Success
        assertEquals("14", result.formatted)
    }

    @Test
    fun handlesEverydayPercentages() {
        val addPct = CalculatorEngine.evaluate("200+10%") as EvalResult.Success
        assertEquals("220", addPct.formatted)

        val subPct = CalculatorEngine.evaluate("200−10%") as EvalResult.Success
        assertEquals("180", subPct.formatted)

        val standalone = CalculatorEngine.evaluate("50%") as EvalResult.Success
        assertEquals("0.5", standalone.formatted)
    }

    @Test
    fun formatsLargeNumbersWithCommas() {
        val result = CalculatorEngine.evaluate("1234567+1") as EvalResult.Success
        assertEquals("1,234,568", result.formatted)
    }

    @Test
    fun returnsDivideByZeroError() {
        val result = CalculatorEngine.evaluate("9÷0")
        assertTrue(result is EvalResult.DivideByZero)
    }

    @Test
    fun formatsExpressionWithSpacesAndCommas() {
        assertEquals("1,250 × 40", CalculatorEngine.formatExpressionDisplay("1250×40"))
    }

    @Test
    fun viewModelTracksHistoryAndClearsCleanly() {
        val vm = CalculatorViewModel()
        vm.onDigit("1")
        vm.onDigit("2")
        vm.onOperator(CalculatorEngine.SYMBOL_ADD)
        vm.onDigit("8")
        assertEquals("20", vm.uiState.value.previewResult)

        vm.onEquals()
        assertEquals("20", vm.uiState.value.formattedExpression)
        assertTrue(vm.uiState.value.isResultShown)
        assertEquals(1, vm.uiState.value.history.size)

        vm.onOperator(CalculatorEngine.SYMBOL_DIVIDE)
        vm.onDigit("0")
        vm.onEquals()
        assertEquals(CalculatorError.DIVIDE_BY_ZERO, vm.uiState.value.error)

        vm.onClear()
        assertEquals("0", vm.uiState.value.formattedExpression)
        assertNull(vm.uiState.value.error)
    }
}
