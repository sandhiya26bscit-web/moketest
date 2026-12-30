package com.translia.dictionary.domain.util

enum class RepairStatus {
    PENDING,
    SCHEDULED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}

data class RepairRecord(
    val id: String,
    val propertyId: String,
    val reportedProblem: String,
    val reportedAtEpochMs: Long,
    val repairDateEpochMs: Long? = null,
    val completedWork: String = "",
    val maintenanceExpense: Double = 0.0,
    val status: RepairStatus = RepairStatus.PENDING,
    val notes: String = ""
)

data class RepairHistorySummary(
    val total: Int,
    val pendingCount: Int,
    val completedCount: Int,
    val totalMaintenanceExpense: Double,
    val byStatus: Map<RepairStatus, Int>,
    val history: List<RepairRecord>,
    val pendingRepairs: List<RepairRecord>
)

object RepairHistoryTracker {

    fun recordRepair(
        id: String,
        propertyId: String,
        reportedProblem: String,
        reportedAtEpochMs: Long,
        repairDateEpochMs: Long? = null,
        maintenanceExpense: Double = 0.0,
        notes: String = ""
    ): RepairRecord {
        require(id.isNotBlank()) { "Repair ID cannot be blank" }
        require(propertyId.isNotBlank()) { "Property ID cannot be blank" }
        require(reportedProblem.isNotBlank()) { "Reported problem cannot be blank" }
        require(reportedAtEpochMs > 0) { "Reported time must be valid" }
        require(maintenanceExpense >= 0) { "Maintenance expense cannot be negative" }
        if (repairDateEpochMs != null) {
            require(repairDateEpochMs >= reportedAtEpochMs) { "Repair date cannot be before reported date" }
        }

        return RepairRecord(
            id = id.trim(),
            propertyId = propertyId.trim(),
            reportedProblem = reportedProblem.trim(),
            reportedAtEpochMs = reportedAtEpochMs,
            repairDateEpochMs = repairDateEpochMs,
            maintenanceExpense = maintenanceExpense,
            status = if (repairDateEpochMs == null) RepairStatus.PENDING else RepairStatus.SCHEDULED,
            notes = notes.trim()
        )
    }

    fun markCompleted(record: RepairRecord, completedWork: String, completedAtEpochMs: Long): RepairRecord {
        require(completedWork.isNotBlank()) { "Completed work description cannot be blank" }
        require(completedAtEpochMs >= record.reportedAtEpochMs) { "Completion time cannot be before reported date" }
        return record.copy(
            status = RepairStatus.COMPLETED,
            completedWork = completedWork.trim(),
            repairDateEpochMs = completedAtEpochMs
        )
    }

    fun updateStatus(record: RepairRecord, status: RepairStatus): RepairRecord {
        return record.copy(status = status)
    }

    fun summarize(records: List<RepairRecord>): RepairHistorySummary {
        val byStatus = RepairStatus.values().associateWith { status ->
            records.count { it.status == status }
        }
        val pendingStatuses = setOf(RepairStatus.PENDING, RepairStatus.SCHEDULED, RepairStatus.IN_PROGRESS)
        return RepairHistorySummary(
            total = records.size,
            pendingCount = records.count { it.status in pendingStatuses },
            completedCount = byStatus[RepairStatus.COMPLETED] ?: 0,
            totalMaintenanceExpense = records.sumOf { it.maintenanceExpense },
            byStatus = byStatus,
            history = records.sortedByDescending { it.reportedAtEpochMs },
            pendingRepairs = records.filter { it.status in pendingStatuses }.sortedByDescending { it.reportedAtEpochMs }
        )
    }

    fun repairsForProperty(records: List<RepairRecord>, propertyId: String): List<RepairRecord> {
        return records
            .filter { it.propertyId == propertyId }
            .sortedByDescending { it.reportedAtEpochMs }
    }
}
