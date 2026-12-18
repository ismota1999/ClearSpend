package com.example.clearspend

import java.time.LocalDate

class TransactionRepository(
    private val store: FinanceStore = InMemoryFinanceStore(),
    private val today: () -> LocalDate = { LocalDate.now() }
) {
    fun load(): FinanceSnapshot = store.load() ?: FinanceRules.initial(today()).also(store::save)
    fun save(snapshot: FinanceSnapshot) = store.save(snapshot)
}
