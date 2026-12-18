package com.example.clearspend

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** Pure JVM regression checks. ViewModel/UI integration checks live in androidTest. */
class DashboardViewModelTest {
    private val date = LocalDate.of(2026, 12, 18)
    private val month = YearMonth.from(date)
    private val initial = FinanceRules.initial(date)
    private val purchase = Expense(4, "Vinyl record", ExpenseCategory.MUSIC, 3500, date)
    @Test fun demoStartsAt60Remaining() {
        assertEquals(6000L, FinanceRules.budget(initial, ExpenseCategory.MUSIC, month).remainingCents)
        assertEquals(131970L, FinanceRules.balance(initial))
    }
    @Test fun recordPurchaseMatchesPortfolio() {
        val next = initial.copy(expenses = initial.expenses + purchase)
        val budget = FinanceRules.budget(next, ExpenseCategory.MUSIC, month)
        assertEquals(9500L, budget.spentCents)
        assertEquals(2500L, budget.remainingCents)
        assertEquals(128470L, FinanceRules.balance(next))
    }
    @Test fun editAndDeleteRecalculate() {
        val edited = initial.copy(expenses = initial.expenses + purchase.copy(cents = 4000))
        assertEquals(2000L, FinanceRules.budget(edited, ExpenseCategory.MUSIC, month).remainingCents)
        assertEquals(6000L, FinanceRules.budget(edited.copy(expenses = edited.expenses.filterNot { it.id == 4L }), ExpenseCategory.MUSIC, month).remainingCents)
    }
    @Test fun pastMonthsExcludedFromBudgetButNotBalance() {
        val prior = initial.copy(expenses = initial.expenses + purchase.copy(date = date.minusMonths(1)))
        assertEquals(6000L, FinanceRules.budget(prior, ExpenseCategory.MUSIC, month).remainingCents)
        assertEquals(128470L, FinanceRules.balance(prior))
    }
    @Test fun inputUsesExactCents() {
        assertEquals(3500L, FinanceRules.parseAmount("35")!!)
        assertEquals(199L, FinanceRules.parseAmount("1,99")!!)
        assertNull(FinanceRules.parseAmount("0"))
        assertNull(FinanceRules.parseAmount("-1"))
        assertNull(FinanceRules.parseAmount("2.999"))
        assertNull(FinanceRules.parseAmount("1000000.01"))
    }
    @Test fun overBudgetDoesNotOverflowProgress() {
        val next = initial.copy(expenses = initial.expenses + purchase.copy(cents = 10000))
        val budget = FinanceRules.budget(next, ExpenseCategory.MUSIC, month)
        assertEquals(-4000L, budget.remainingCents)
        assertEquals(1f, budget.progress, 0f)
    }
    @Test fun hidingBalanceDoesNotChangeFinancialData() {
        val state = DashboardUiState(snapshot = initial, isBusy = false, month = month)
        val hidden = state.copy(isBalanceVisible = false)
        assertEquals(state.balanceCents, hidden.balanceCents)
        assertEquals(state.expenses, hidden.expenses)
        assertFalse(hidden.isBalanceVisible)
    }
    @Test fun repositoryPersistsAndReloads() {
        val store = InMemoryFinanceStore()
        val repo = TransactionRepository(store) { date }
        val saved = repo.load().copy(expenses = initial.expenses + purchase, nextId = 5)
        repo.save(saved)
        assertEquals(saved, TransactionRepository(store) { date }.load())
    }
}
