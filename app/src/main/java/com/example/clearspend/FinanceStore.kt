package com.example.clearspend

/** Small, offline demo storage. One snapshot is written atomically; no bank data is stored. */
interface FinanceStore {
    fun load(): FinanceSnapshot?
    fun save(snapshot: FinanceSnapshot)
}

class InMemoryFinanceStore(initial: FinanceSnapshot? = null) : FinanceStore {
    private var snapshot = initial
    override fun load() = snapshot
    override fun save(snapshot: FinanceSnapshot) { this.snapshot = snapshot }
}

