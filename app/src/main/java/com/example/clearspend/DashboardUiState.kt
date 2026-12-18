package com.example.clearspend

import java.time.YearMonth

data class DashboardUiState(
    val snapshot: FinanceSnapshot? = null,
    val isBalanceVisible: Boolean = true,
    val month: YearMonth = YearMonth.now(),
    val isBusy: Boolean = true,
    val message: String? = null,
    val error: String? = null,
    val canUndo: Boolean = false
) {
    val balanceCents: Long get() = snapshot?.let(FinanceRules::balance) ?: 0L
    val expenses: List<Expense> get() = snapshot?.expenses.orEmpty()
        .sortedWith(compareByDescending<Expense> { it.date }.thenByDescending { it.id })
    fun budget(category: ExpenseCategory): BudgetSummary = snapshot?.let { FinanceRules.budget(it, category, month) }
        ?: BudgetSummary(category, 0, 0)
}
