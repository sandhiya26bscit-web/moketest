package com.translia.dictionary

import com.translia.dictionary.domain.util.RentCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class RentCalculatorTest {

    @Test
    fun calculatesTotalWithAllComponents() {
        val result = RentCalculator.calculate(
            monthlyRent = 12000.0,
            advanceAmount = 24000.0,
            maintenanceCharges = 1500.0,
            additionalFees = 500.0
        )

        assertEquals(12000.0, result.monthlyRent, 0.001)
        assertEquals(24000.0, result.advanceAmount, 0.001)
        assertEquals(1500.0, result.maintenanceCharges, 0.001)
        assertEquals(500.0, result.additionalFees, 0.001)
        assertEquals(38000.0, result.totalPayable, 0.001)
    }

    @Test
    fun calculatesTotalForMultipleMonths() {
        val result = RentCalculator.calculate(
            monthlyRent = 10000.0,
            advanceAmount = 20000.0,
            maintenanceCharges = 1000.0,
            additionalFees = 250.0,
            months = 3
        )

        assertEquals(51250.0, result.totalPayable, 0.001)
    }

    @Test
    fun defaultsOptionalChargesToZero() {
        val result = RentCalculator.calculate(monthlyRent = 8000.0)

        assertEquals(0.0, result.advanceAmount, 0.001)
        assertEquals(0.0, result.maintenanceCharges, 0.001)
        assertEquals(0.0, result.additionalFees, 0.001)
        assertEquals(8000.0, result.totalPayable, 0.001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeMonthlyRent() {
        RentCalculator.calculate(monthlyRent = -1.0)
    }
}
