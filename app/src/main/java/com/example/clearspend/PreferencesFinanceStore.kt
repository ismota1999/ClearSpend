package com.example.clearspend

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class PreferencesFinanceStore(context: Context) : FinanceStore {
    private val preferences = context.applicationContext.getSharedPreferences("clearspend_finance_v2", Context.MODE_PRIVATE)
    override fun load(): FinanceSnapshot? {
        val raw = preferences.getString("snapshot", null) ?: return null
        val root = JSONObject(raw)
        require(root.getInt("version") == 1) { "Unsupported saved data version" }
        val array = root.getJSONArray("expenses")
        val expenses = (0 until array.length()).map { index ->
            val entry = array.getJSONObject(index)
            Expense(entry.getLong("id"), entry.getString("name"),
                ExpenseCategory.valueOf(entry.getString("category")), entry.getLong("cents"),
                LocalDate.parse(entry.getString("date")))
        }
        val limitsJson = root.getJSONObject("limits")
        val limits = ExpenseCategory.entries.associateWith { limitsJson.getLong(it.name) }
        return FinanceSnapshot(root.getLong("openingBalanceCents"), expenses, limits, root.getLong("nextId"))
    }
    override fun save(snapshot: FinanceSnapshot) {
        val expenses = JSONArray()
        snapshot.expenses.forEach { expense ->
            expenses.put(JSONObject().put("id", expense.id).put("name", expense.name)
                .put("category", expense.category.name).put("cents", expense.cents)
                .put("date", expense.date.toString()))
        }
        val limits = JSONObject()
        snapshot.limits.forEach { (category, cents) -> limits.put(category.name, cents) }
        val root = JSONObject().put("version", 1).put("openingBalanceCents", snapshot.openingBalanceCents)
            .put("nextId", snapshot.nextId).put("expenses", expenses).put("limits", limits)
        check(preferences.edit().putString("snapshot", root.toString()).commit()) { "Could not save your changes" }
    }
}
