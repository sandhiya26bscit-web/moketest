package com.translia.dictionary.domain.util

data class RentalBudget(
    val monthlyRent: Double,
    val utilities: Double = 0.0,
    val maintenanceExpenses: Double = 0.0,
    val deposits: Double = 0.0,
    val oneTimeCosts: Double = 0.0
)

data class RentalBudgetBreakdown(
    val monthlyRent: Double,
    val utilities: Double,
    val maintenanceExpenses: Double,
    val estimatedMonthlySpending: Double,
    val deposits: Double,
    val oneTimeCosts: Double,
    val upfrontTotal: Double,
    val firstMonthTotal: Double
)

object RentalBudgetPlanner {

    fun calculate(budget: RentalBudget): RentalBudgetBreakdown {
        require(budget.monthlyRent >= 0) { "Monthly rent cannot be negative" }
        require(budget.utilities >= 0) { "Utilities cannot be negative" }
        require(budget.maintenanceExpenses >= 0) { "Maintenance expenses cannot be negative" }
        require(budget.deposits >= 0) { "Deposits cannot be negative" }
        require(budget.oneTimeCosts >= 0) { "One-time costs cannot be negative" }

        val estimatedMonthlySpending = budget.monthlyRent + budget.utilities + budget.maintenanceExpenses
        val upfrontTotal = budget.deposits + budget.oneTimeCosts

        return RentalBudgetBreakdown(
            monthlyRent = budget.monthlyRent,
            utilities = budget.utilities,
            maintenanceExpenses = budget.maintenanceExpenses,
            estimatedMonthlySpending = estimatedMonthlySpending,
            deposits = budget.deposits,
            oneTimeCosts = budget.oneTimeCosts,
            upfrontTotal = upfrontTotal,
            firstMonthTotal = estimatedMonthlySpending + upfrontTotal
        )
    }

    fun projectedSpending(budget: RentalBudget, months: Int): Double {
        require(months > 0) { "Months must be at least 1" }
        val breakdown = calculate(budget)
        return breakdown.estimatedMonthlySpending * months + breakdown.upfrontTotal
    }
}
