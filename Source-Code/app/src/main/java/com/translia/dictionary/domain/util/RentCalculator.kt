package com.translia.dictionary.domain.util

data class RentBreakdown(
    val monthlyRent: Double,
    val advanceAmount: Double,
    val maintenanceCharges: Double,
    val additionalFees: Double,
    val totalPayable: Double
)

object RentCalculator {

    fun calculate(
        monthlyRent: Double,
        advanceAmount: Double = 0.0,
        maintenanceCharges: Double = 0.0,
        additionalFees: Double = 0.0,
        months: Int = 1
    ): RentBreakdown {
        require(monthlyRent >= 0) { "Monthly rent cannot be negative" }
        require(advanceAmount >= 0) { "Advance amount cannot be negative" }
        require(maintenanceCharges >= 0) { "Maintenance charges cannot be negative" }
        require(additionalFees >= 0) { "Additional fees cannot be negative" }
        require(months > 0) { "Months must be at least 1" }

        val rentTotal = monthlyRent * months
        val totalPayable = rentTotal + advanceAmount + maintenanceCharges + additionalFees

        return RentBreakdown(
            monthlyRent = monthlyRent,
            advanceAmount = advanceAmount,
            maintenanceCharges = maintenanceCharges,
            additionalFees = additionalFees,
            totalPayable = totalPayable
        )
    }
}
