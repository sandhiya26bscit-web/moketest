package com.translia.dictionary

import com.translia.dictionary.domain.util.RentalBudget
import com.translia.dictionary.domain.util.RentalBudgetPlanner
import org.junit.Assert.assertEquals
import org.junit.Test

class RentalBudgetPlannerTest {

    @Test
    fun calculatesMonthlySpendingAndUpfrontCosts() {
        val breakdown = RentalBudgetPlanner.calculate(
            RentalBudget(
                monthlyRent = 15000.0,
                utilities = 2000.0,
                maintenanceExpenses = 1000.0,
                deposits = 30000.0,
                oneTimeCosts = 5000.0
            )
        )

        assertEquals(15000.0, breakdown.monthlyRent, 0.001)
        assertEquals(2000.0, breakdown.utilities, 0.001)
        assertEquals(1000.0, breakdown.maintenanceExpenses, 0.001)
        assertEquals(18000.0, breakdown.estimatedMonthlySpending, 0.001)
        assertEquals(30000.0, breakdown.deposits, 0.001)
        assertEquals(5000.0, breakdown.oneTimeCosts, 0.001)
        assertEquals(35000.0, breakdown.upfrontTotal, 0.001)
        assertEquals(53000.0, breakdown.firstMonthTotal, 0.001)
    }

    @Test
    fun defaultsOptionalCostsToZero() {
        val breakdown = RentalBudgetPlanner.calculate(RentalBudget(monthlyRent = 9000.0))

        assertEquals(0.0, breakdown.utilities, 0.001)
        assertEquals(0.0, breakdown.maintenanceExpenses, 0.001)
        assertEquals(0.0, breakdown.deposits, 0.001)
        assertEquals(9000.0, breakdown.estimatedMonthlySpending, 0.001)
        assertEquals(9000.0, breakdown.firstMonthTotal, 0.001)
    }

    @Test
    fun projectsSpendingAcrossMonths() {
        val budget = RentalBudget(
            monthlyRent = 10000.0,
            utilities = 1500.0,
            maintenanceExpenses = 500.0,
            deposits = 20000.0
        )

        assertEquals(56000.0, RentalBudgetPlanner.projectedSpending(budget, months = 3), 0.001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeMonthlyRent() {
        RentalBudgetPlanner.calculate(RentalBudget(monthlyRent = -100.0))
    }
}
