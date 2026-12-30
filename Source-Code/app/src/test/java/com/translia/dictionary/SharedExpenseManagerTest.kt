package com.translia.dictionary

import com.translia.dictionary.domain.util.ExpenseCategory
import com.translia.dictionary.domain.util.SharedExpenseManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SharedExpenseManagerTest {

    @Test
    fun addsAndSummarizesExpensesByCategory() {
        val electricity = SharedExpenseManager.addExpense(
            id = "e1", category = ExpenseCategory.ELECTRICITY, amount = 1200.0,
            paidBy = "Ravi", dateEpochMs = 1_700_000_100_000L, description = "December bill",
            sharedAmong = listOf("Ravi", "Anita")
        )
        val water = SharedExpenseManager.addExpense(
            id = "e2", category = ExpenseCategory.WATER, amount = 600.0,
            paidBy = "Anita", dateEpochMs = 1_700_000_200_000L,
            sharedAmong = listOf("Ravi", "Anita")
        )
        val maintenance = SharedExpenseManager.addExpense(
            id = "e3", category = ExpenseCategory.MAINTENANCE, amount = 900.0,
            paidBy = "Ravi", dateEpochMs = 1_700_000_300_000L,
            sharedAmong = listOf("Ravi", "Anita")
        )
        val sharedPayment = SharedExpenseManager.addExpense(
            id = "e4", category = ExpenseCategory.SHARED_PAYMENT, amount = 400.0,
            paidBy = "Anita", dateEpochMs = 1_700_000_400_000L,
            sharedAmong = listOf("Ravi", "Anita")
        )

        val summary = SharedExpenseManager.summarize(listOf(electricity, water, maintenance, sharedPayment))

        assertEquals(3100.0, summary.totalAmount, 0.001)
        assertEquals(4, summary.entryCount)
        assertEquals(1200.0, summary.byCategory[ExpenseCategory.ELECTRICITY]!!, 0.001)
        assertEquals(600.0, summary.byCategory[ExpenseCategory.WATER]!!, 0.001)
        assertEquals(900.0, summary.byCategory[ExpenseCategory.MAINTENANCE]!!, 0.001)
        assertEquals(400.0, summary.byCategory[ExpenseCategory.SHARED_PAYMENT]!!, 0.001)
        assertEquals(600.0, electricity.perPersonShare, 0.001)
    }

    @Test
    fun splitsSharedPaymentsEvenlyAndOrdersHistory() {
        val older = SharedExpenseManager.addExpense(
            id = "old", category = ExpenseCategory.ELECTRICITY, amount = 300.0,
            paidBy = "Ravi", dateEpochMs = 1_700_000_000_000L,
            sharedAmong = listOf("Ravi", "Anita", "Sam")
        )
        val newer = SharedExpenseManager.addExpense(
            id = "new", category = ExpenseCategory.WATER, amount = 150.0,
            paidBy = "Anita", dateEpochMs = 1_700_001_000_000L,
            sharedAmong = listOf("Ravi", "Anita", "Sam")
        )

        val summary = SharedExpenseManager.summarize(listOf(older, newer))

        assertEquals(150.0, summary.perPersonTotal["Ravi"]!!, 0.001)
        assertEquals(150.0, summary.perPersonTotal["Anita"]!!, 0.001)
        assertEquals(150.0, summary.perPersonTotal["Sam"]!!, 0.001)
        assertEquals("new", summary.history.first().id)
    }

    @Test
    fun filtersHistoryByDateRangeAndCategory() {
        val e1 = SharedExpenseManager.addExpense(
            id = "e1", category = ExpenseCategory.ELECTRICITY, amount = 100.0,
            paidBy = "Ravi", dateEpochMs = 1_700_000_100_000L
        )
        val e2 = SharedExpenseManager.addExpense(
            id = "e2", category = ExpenseCategory.ELECTRICITY, amount = 200.0,
            paidBy = "Anita", dateEpochMs = 1_700_000_500_000L
        )
        val e3 = SharedExpenseManager.addExpense(
            id = "e3", category = ExpenseCategory.WATER, amount = 300.0,
            paidBy = "Ravi", dateEpochMs = 1_700_000_900_000L
        )
        val all = listOf(e1, e2, e3)

        val ranged = SharedExpenseManager.expenseHistory(all, 1_700_000_400_000L, 1_700_000_600_000L)
        val electricity = SharedExpenseManager.expensesForCategory(all, ExpenseCategory.ELECTRICITY)

        assertEquals(1, ranged.size)
        assertEquals("e2", ranged.first().id)
        assertEquals(2, electricity.size)
        assertTrue(electricity.all { it.category == ExpenseCategory.ELECTRICITY })
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonPositiveAmount() {
        SharedExpenseManager.addExpense(
            id = "bad", category = ExpenseCategory.MAINTENANCE, amount = 0.0,
            paidBy = "Ravi", dateEpochMs = 1_700_000_000_000L
        )
    }
}
