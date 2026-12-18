package com.example.clearspend

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

class DashboardViewModel(
    private val repository: TransactionRepository,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val today: () -> LocalDate = { LocalDate.now() }
) : ViewModel() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var loading = false
    private val _uiState = MutableStateFlow(DashboardUiState(month = YearMonth.from(today())))
    val uiState = _uiState.asStateFlow()
    private var undoSnapshot: FinanceSnapshot? = null

    init { load() }
    fun load() {
        if (_uiState.value.snapshot != null || loading) return
        loading = true
        _uiState.update { it.copy(isBusy = true, error = null) }
        scope.launch {
            try {
                val snapshot = withContext(io) { repository.load() }
                _uiState.update { it.copy(snapshot = snapshot, isBusy = false) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _uiState.update { it.copy(isBusy = false, error = "Unable to read local data. Please retry.") } }
            finally { loading = false }
        }
    }
    fun toggleBalanceVisibility() = _uiState.update { it.copy(isBalanceVisible = !it.isBalanceVisible) }
    fun refreshMonth() = _uiState.update { it.copy(month = YearMonth.from(today())) }
    fun clearMessage() {
        if (_uiState.value.isBusy) return
        undoSnapshot = null
        _uiState.update { it.copy(message = null, error = null, canUndo = false) }
    }
    override fun onCleared() { scope.cancel(); super.onCleared() }

    fun saveExpense(id: Long?, name: String, category: ExpenseCategory, cents: Long, date: LocalDate) {
        val current = _uiState.value.snapshot ?: return
        if (name.isBlank() || name.trim().length > 80 || cents !in 1..FinanceRules.MAX_AMOUNT_CENTS || date > today()) return
        if (id != null && current.expenses.none { it.id == id }) return
        val expense = Expense(id ?: current.nextId, name.trim(), category, cents, date)
        val expenses = if (id == null) current.expenses + expense else current.expenses.map { if (it.id == id) expense else it }
        persist(current.copy(expenses = expenses, nextId = if (id == null) current.nextId + 1 else current.nextId),
            if (id == null) "Expense saved" else "Expense updated")
    }
    fun deleteExpense(id: Long) {
        val current = _uiState.value.snapshot ?: return
        if (current.expenses.none { it.id == id }) return
        persist(current.copy(expenses = current.expenses.filterNot { it.id == id }), "Expense deleted")
    }
    fun setBudget(category: ExpenseCategory, cents: Long) {
        val current = _uiState.value.snapshot ?: return
        if (cents !in 1..FinanceRules.MAX_AMOUNT_CENTS) return
        persist(current.copy(limits = current.limits + (category to cents)), "Budget updated")
    }
    fun undo() {
        val previous = undoSnapshot ?: return
        persist(previous, "Change undone", isUndo = true)
    }
    private fun persist(next: FinanceSnapshot, message: String, isUndo: Boolean = false) {
        val state = _uiState.value
        val previous = state.snapshot ?: return
        if (state.isBusy) return
        _uiState.update { it.copy(isBusy = true, error = null) }
        scope.launch {
            try {
                withContext(io) { repository.save(next) }
                undoSnapshot = if (isUndo) null else previous
                _uiState.update { it.copy(snapshot = next, isBusy = false, message = message,
                    canUndo = undoSnapshot != null, month = YearMonth.from(today())) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _uiState.update { it.copy(isBusy = false, error = "Changes could not be saved. Try again.") } }
        }
    }
}
