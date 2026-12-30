package com.translia.dictionary.domain.util

enum class ExpenseCategory {
    ELECTRICITY,
    WATER,
    MAINTENANCE,
    SHARED_PAYMENT,
    OTHER
}

data class ExpenseEntry(
    val id: String,
    val category: ExpenseCategory,
    val amount: Double,
    val paidBy: String,
    val description: String = "",
    val dateEpochMs: Long,
    val sharedAmong: List<String> = emptyList()
) {
    val perPersonShare: Double
        get() = if (sharedAmong.isEmpty()) amount else amount / sharedAmong.size
}

data class ExpenseSummary(
    val totalAmount: Double,
    val entryCount: Int,
    val byCategory: Map<ExpenseCategory, Double>,
    val perPersonTotal: Map<String, Double>,
    val history: List<ExpenseEntry>
)

object SharedExpenseManager {

    fun addExpense(
        id: String,
        category: ExpenseCategory,
        amount: Double,
        paidBy: String,
        dateEpochMs: Long,
        description: String = "",
        sharedAmong: List<String> = emptyList()
    ): ExpenseEntry {
        require(id.isNotBlank()) { "Expense ID cannot be blank" }
        require(amount > 0) { "Amount must be positive" }
        require(paidBy.isNotBlank()) { "Payer cannot be blank" }
        require(dateEpochMs > 0) { "Date must be valid" }
        require(sharedAmong.all { it.isNotBlank() }) { "Participant names cannot be blank" }

        return ExpenseEntry(
            id = id,
            category = category,
            amount = amount,
            paidBy = paidBy.trim(),
            description = description.trim(),
            dateEpochMs = dateEpochMs,
            sharedAmong = sharedAmong.map { it.trim() }.distinct()
        )
    }

    fun summarize(expenses: List<ExpenseEntry>): ExpenseSummary {
        val byCategory = ExpenseCategory.values().associateWith { category ->
            expenses.filter { it.category == category }.sumOf { it.amount }
        }
        val perPersonTotal = mutableMapOf<String, Double>()
        expenses.forEach { expense ->
            val participants = expense.sharedAmong.ifEmpty { listOf(expense.paidBy) }
            val share = expense.amount / participants.size
            participants.forEach { person ->
                perPersonTotal[person] = (perPersonTotal[person] ?: 0.0) + share
            }
        }
        val history = expenses.sortedByDescending { it.dateEpochMs }
        return ExpenseSummary(
            totalAmount = expenses.sumOf { it.amount },
            entryCount = expenses.size,
            byCategory = byCategory,
            perPersonTotal = perPersonTotal.toMap(),
            history = history
        )
    }

    fun expensesForCategory(expenses: List<ExpenseEntry>, category: ExpenseCategory): List<ExpenseEntry> {
        return expenses.filter { it.category == category }.sortedByDescending { it.dateEpochMs }
    }

    fun expenseHistory(expenses: List<ExpenseEntry>, fromEpochMs: Long = 0, toEpochMs: Long = Long.MAX_VALUE): List<ExpenseEntry> {
        require(fromEpochMs <= toEpochMs) { "From date must not be after to date" }
        return expenses
            .filter { it.dateEpochMs in fromEpochMs..toEpochMs }
            .sortedByDescending { it.dateEpochMs }
    }
}
