package com.example.clearspend

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

enum class ExpenseCategory(val title: String, val symbol: String) {
    MUSIC("Music", "♫"), FOOD("Food & drink", "☕"), TRANSPORT("Transport", "↔"),
    SHOPPING("Shopping", "◇"), OTHER("Other", "•")
}

data class Expense(val id: Long, val name: String, val category: ExpenseCategory,
                   val cents: Long, val date: LocalDate)
data class FinanceSnapshot(val openingBalanceCents: Long, val expenses: List<Expense>,
                           val limits: Map<ExpenseCategory, Long>, val nextId: Long)
data class BudgetSummary(val category: ExpenseCategory, val limitCents: Long, val spentCents: Long) {
    val remainingCents: Long get() = limitCents - spentCents
    val progress: Float get() = if (limitCents <= 0L) 0f else
        (spentCents.toDouble() / limitCents).coerceIn(0.0, 1.0).toFloat()
}

object FinanceRules {
    const val MAX_AMOUNT_CENTS = 100_000_000L
    fun parseAmount(text: String): Long? = try {
        val raw = text.trim().replace(',', '.')
        if (!raw.matches(Regex("[0-9]{1,7}(\\.[0-9]{1,2})?"))) null
        else BigDecimal(raw).movePointRight(2).longValueExact()
            .takeIf { it in 1..MAX_AMOUNT_CENTS }
    } catch (_: ArithmeticException) { null }
    fun money(cents: Long, compact: Boolean = false): String {
        val value = BigDecimal.valueOf(cents, 2).abs()
        val number = if (compact && cents % 100L == 0L) String.format(Locale.US, "%,d", value.longValueExact())
        else String.format(Locale.US, "%,.2f", value)
        return (if (cents < 0) "−€" else "€") + number
    }
    fun inputAmount(cents: Long): String = BigDecimal.valueOf(cents, 2)
        .setScale(2, RoundingMode.UNNECESSARY).toPlainString()
    fun balance(snapshot: FinanceSnapshot): Long = snapshot.openingBalanceCents - snapshot.expenses.sumOf { it.cents }
    fun budget(snapshot: FinanceSnapshot, category: ExpenseCategory, month: YearMonth): BudgetSummary =
        BudgetSummary(category, snapshot.limits[category] ?: 0L,
            snapshot.expenses.filter { it.category == category && YearMonth.from(it.date) == month }.sumOf { it.cents })
    fun initial(today: LocalDate = LocalDate.now()): FinanceSnapshot {
        val sameMonth = today.withDayOfMonth(1)
        return FinanceSnapshot(138_770L, listOf(
            Expense(1, "Music purchases", ExpenseCategory.MUSIC, 6_000, sameMonth),
            Expense(2, "Train", ExpenseCategory.TRANSPORT, 500, today),
            Expense(3, "Coffee", ExpenseCategory.FOOD, 300, today)
        ), linkedMapOf(ExpenseCategory.MUSIC to 12_000L,
            ExpenseCategory.FOOD to 20_000L, ExpenseCategory.TRANSPORT to 10_000L,
            ExpenseCategory.SHOPPING to 15_000L, ExpenseCategory.OTHER to 10_000L), 4L)
    }
}
