package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.CalculatorScreen
import com.example.ui.CalculatorViewModel
import com.example.ui.components.KeypadActions
import com.example.ui.theme.CalculatorTheme

class MainActivity : ComponentActivity() {

    private val viewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = state.darkThemeOverride ?: systemDark

            LaunchedEffect(isDarkTheme) {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            val keypadActions = remember(viewModel) {
                KeypadActions(
                    onDigit = viewModel::onDigit,
                    onDecimal = viewModel::onDecimal,
                    onOperator = viewModel::onOperator,
                    onPercent = viewModel::onPercent,
                    onToggleSign = viewModel::onToggleSign,
                    onBackspace = viewModel::onBackspace,
                    onClear = viewModel::onClear,
                    onEquals = viewModel::onEquals,
                )
            }

            CalculatorTheme(darkTheme = isDarkTheme) {
                CalculatorScreen(
                    state = state,
                    isDarkTheme = isDarkTheme,
                    actions = keypadActions,
                    onHistoryItemSelected = viewModel::onHistoryItemSelected,
                    onClearHistory = viewModel::onClearHistory,
                    onSetHistorySheetOpen = viewModel::setHistorySheetOpen,
                    onToggleTheme = { viewModel.toggleTheme(isDarkTheme) },
                )
            }
        }
    }
}
