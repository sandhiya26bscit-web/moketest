package com.translia.dictionary

import com.translia.dictionary.domain.util.RepairHistoryTracker
import com.translia.dictionary.domain.util.RepairStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RepairHistoryTrackerTest {

    @Test
    fun recordsProblemAndMarksRepairCompleted() {
        val pending = RepairHistoryTracker.recordRepair(
            id = "R-001",
            propertyId = "PROP-1",
            reportedProblem = "Bathroom geyser not heating",
            reportedAtEpochMs = 1_700_000_000_000L,
            maintenanceExpense = 2500.0,
            notes = "Tenant reported cold water"
        )

        assertEquals(RepairStatus.PENDING, pending.status)
        assertNull(pending.repairDateEpochMs)
        assertEquals(2500.0, pending.maintenanceExpense, 0.001)

        val completed = RepairHistoryTracker.markCompleted(
            pending,
            "Replaced heating element",
            1_700_000_500_000L
        )

        assertEquals(RepairStatus.COMPLETED, completed.status)
        assertEquals("Replaced heating element", completed.completedWork)
        assertEquals(1_700_000_500_000L, completed.repairDateEpochMs)
    }

    @Test
    fun summarizesExpensesCompletedWorkAndPendingRepairs() {
        val r1 = RepairHistoryTracker.recordRepair(
            id = "R-1", propertyId = "PROP-1", reportedProblem = "Leaky tap",
            reportedAtEpochMs = 1_700_000_100_000L, maintenanceExpense = 500.0
        )
        val completed = RepairHistoryTracker.markCompleted(r1, "Replaced washer", 1_700_000_200_000L)
        val r2 = RepairHistoryTracker.recordRepair(
            id = "R-2", propertyId = "PROP-1", reportedProblem = "Broken window latch",
            reportedAtEpochMs = 1_700_000_300_000L,
            repairDateEpochMs = 1_700_000_400_000L,
            maintenanceExpense = 800.0
        )
        val inProgress = RepairHistoryTracker.updateStatus(r2, RepairStatus.IN_PROGRESS)
        val all = listOf(completed, inProgress)

        val summary = RepairHistoryTracker.summarize(all)

        assertEquals(2, summary.total)
        assertEquals(1, summary.pendingCount)
        assertEquals(1, summary.completedCount)
        assertEquals(1300.0, summary.totalMaintenanceExpense, 0.001)
        assertEquals(1, summary.pendingRepairs.size)
        assertEquals("R-2", summary.pendingRepairs.first().id)
        assertEquals("R-2", summary.history.first().id)
        assertEquals(2, RepairHistoryTracker.repairsForProperty(all, "PROP-1").size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeMaintenanceExpense() {
        RepairHistoryTracker.recordRepair(
            id = "R-BAD", propertyId = "PROP-1", reportedProblem = "Cracked tile",
            reportedAtEpochMs = 1_700_000_000_000L, maintenanceExpense = -50.0
        )
    }
}
