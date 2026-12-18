package com.example.clearspend

import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.clearspend.ui.theme.ClearSpendTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ClearSpendFlowTest {
    @get:Rule val compose = createComposeRule()

    @Test fun recordPurchaseAndUndo() {
        val vm = DashboardViewModel(TransactionRepository())
        compose.setContent {
            val state by vm.uiState.collectAsState()
            ClearSpendTheme { ClearSpendApp(state, vm) }
        }
        compose.waitUntil(10_000) { vm.uiState.value.snapshot != null }
        compose.onNodeWithText("€60 left").assertExists()
        compose.onNodeWithText("＋  Add expense").performClick()
        compose.onNodeWithText("Expense name").performTextInput("Vinyl record")
        compose.onNodeWithText("Amount (€)").performTextInput("35")
        compose.onNodeWithText("Save expense").performClick()
        compose.waitUntil(10_000) { vm.uiState.value.budget(ExpenseCategory.MUSIC).remainingCents == 2500L }
        compose.onNodeWithText("€25 left").assertExists()
        compose.onNodeWithText("Undo").performClick()
        compose.waitUntil(10_000) { vm.uiState.value.budget(ExpenseCategory.MUSIC).remainingCents == 6000L }
        compose.onNodeWithText("€60 left").assertExists()
    }

    @Test fun balanceVisibility() {
        val vm = DashboardViewModel(TransactionRepository())
        compose.setContent {
            val state by vm.uiState.collectAsState()
            ClearSpendTheme { ClearSpendApp(state, vm) }
        }
        compose.waitUntil(10_000) { vm.uiState.value.snapshot != null }
        compose.onNodeWithContentDescription("Hide balance").performClick()
        compose.onNodeWithContentDescription("Balance hidden").assertExists()
        compose.onNodeWithContentDescription("Show balance").performClick()
        compose.onNodeWithText("€1,319.70").assertExists()
    }
}
