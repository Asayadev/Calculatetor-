package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CalculatorEngine
import com.example.ui.components.CalculatorDisplay
import com.example.ui.components.CalculatorKeypad
import com.example.ui.components.HistoryPanelContent
import com.example.ui.components.KeypadActions
import com.example.ui.theme.LocalCalculatorPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    isDarkTheme: Boolean,
    actions: KeypadActions,
    onHistoryItemSelected: (CalculationHistoryItem) -> Unit,
    onClearHistory: () -> Unit,
    onSetHistorySheetOpen: (Boolean) -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCalculatorPalette.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.copied_to_clipboard)

    val activeTrailingOperator = remember(state.expression, state.error) {
        if (state.error != null || state.expression.isEmpty()) {
            null
        } else {
            val last = state.expression.last()
            if (CalculatorEngine.isOperator(last)) last.toString() else null
        }
    }

    val handleCopy: (String) -> Unit = { rawText ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Calculator result", rawText))
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(copiedMessage)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val isExpandedLayout = maxWidth >= 700.dp

            if (isExpandedLayout) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // Main calculator pane
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CalculatorTopBar(
                            hasHistory = state.history.isNotEmpty(),
                            isDarkTheme = isDarkTheme,
                            showHistoryButton = false,
                            onHistoryClick = {},
                            onToggleTheme = onToggleTheme,
                        )
                        CalculatorDisplay(
                            state = state,
                            onCopyResult = handleCopy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.36f),
                        )
                        CalculatorKeypad(
                            activeTrailingOperator = activeTrailingOperator,
                            actions = actions,
                            modifier = Modifier
                                .widthIn(max = 520.dp)
                                .fillMaxWidth()
                                .weight(0.64f)
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                        )
                    }

                    VerticalDivider(color = palette.subtleDivider, thickness = 1.dp)

                    // Supporting history pane
                    HistoryPanelContent(
                        history = state.history,
                        onSelectItem = onHistoryItemSelected,
                        onClearAll = onClearHistory,
                        modifier = Modifier
                            .weight(0.8f)
                            .fillMaxHeight()
                            .padding(top = 12.dp),
                    )
                }
            } else {
                // Compact portrait layout
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.displayTop),
                    ) {
                        CalculatorTopBar(
                            hasHistory = state.history.isNotEmpty(),
                            isDarkTheme = isDarkTheme,
                            showHistoryButton = true,
                            onHistoryClick = { onSetHistorySheetOpen(true) },
                            onToggleTheme = onToggleTheme,
                        )
                    }

                    CalculatorDisplay(
                        state = state,
                        onCopyResult = handleCopy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.34f),
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    CalculatorKeypad(
                        activeTrailingOperator = activeTrailingOperator,
                        actions = actions,
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                            .weight(0.66f)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    )
                }

                if (state.isHistorySheetOpen) {
                    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
                    ModalBottomSheet(
                        onDismissRequest = { onSetHistorySheetOpen(false) },
                        sheetState = sheetState,
                        containerColor = MaterialTheme.colorScheme.background,
                    ) {
                        HistoryPanelContent(
                            history = state.history,
                            onSelectItem = onHistoryItemSelected,
                            onClearAll = onClearHistory,
                            onClose = { onSetHistorySheetOpen(false) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(bottom = 16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorTopBar(
    hasHistory: Boolean,
    isDarkTheme: Boolean,
    showHistoryButton: Boolean,
    onHistoryClick: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showHistoryButton) {
                IconButton(
                    onClick = onHistoryClick,
                    modifier = Modifier.testTag("history_button"),
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = stringResource(R.string.action_history),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                        if (hasHistory) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(2.dp))

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("theme_toggle_button"),
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = stringResource(R.string.action_toggle_theme),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
