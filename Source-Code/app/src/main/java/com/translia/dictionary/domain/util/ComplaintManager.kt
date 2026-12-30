package com.translia.dictionary.domain.util

enum class ComplaintStatus {
    SUBMITTED,
    IN_REVIEW,
    IN_PROGRESS,
    RESOLVED,
    CLOSED
}

enum class ComplaintPriority {
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}

data class Complaint(
    val id: String,
    val propertyId: String,
    val issueTitle: String,
    val issueDescription: String,
    val reportedBy: String,
    val priority: ComplaintPriority = ComplaintPriority.MEDIUM,
    val notes: List<String> = emptyList(),
    val status: ComplaintStatus = ComplaintStatus.SUBMITTED,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long = createdAtEpochMs
)

data class ComplaintSummary(
    val total: Int,
    val open: Int,
    val resolved: Int,
    val byStatus: Map<ComplaintStatus, Int>,
    val history: List<Complaint>
)

object ComplaintManager {

    fun submitComplaint(
        id: String,
        propertyId: String,
        issueTitle: String,
        issueDescription: String,
        reportedBy: String,
        priority: ComplaintPriority = ComplaintPriority.MEDIUM,
        notes: List<String> = emptyList(),
        createdAtEpochMs: Long
    ): Complaint {
        require(id.isNotBlank()) { "Complaint ID cannot be blank" }
        require(propertyId.isNotBlank()) { "Property ID cannot be blank" }
        require(issueTitle.isNotBlank()) { "Issue title cannot be blank" }
        require(issueDescription.isNotBlank()) { "Issue description cannot be blank" }
        require(reportedBy.isNotBlank()) { "Reporter cannot be blank" }
        require(createdAtEpochMs > 0) { "Created time must be valid" }

        return Complaint(
            id = id.trim(),
            propertyId = propertyId.trim(),
            issueTitle = issueTitle.trim(),
            issueDescription = issueDescription.trim(),
            reportedBy = reportedBy.trim(),
            priority = priority,
            notes = notes.map { it.trim() }.filter { it.isNotEmpty() },
            status = ComplaintStatus.SUBMITTED,
            createdAtEpochMs = createdAtEpochMs,
            updatedAtEpochMs = createdAtEpochMs
        )
    }

    fun addNote(complaint: Complaint, note: String, atEpochMs: Long): Complaint {
        require(note.isNotBlank()) { "Note cannot be blank" }
        require(atEpochMs >= complaint.updatedAtEpochMs) { "Note time cannot be before last update" }
        return complaint.copy(
            notes = complaint.notes + note.trim(),
            updatedAtEpochMs = atEpochMs
        )
    }

    fun updateStatus(complaint: Complaint, status: ComplaintStatus, atEpochMs: Long): Complaint {
        require(atEpochMs >= complaint.updatedAtEpochMs) { "Update time cannot be before last update" }
        return complaint.copy(status = status, updatedAtEpochMs = atEpochMs)
    }

    fun summarize(complaints: List<Complaint>): ComplaintSummary {
        val byStatus = ComplaintStatus.values().associateWith { status ->
            complaints.count { it.status == status }
        }
        return ComplaintSummary(
            total = complaints.size,
            open = complaints.count { it.status != ComplaintStatus.RESOLVED && it.status != ComplaintStatus.CLOSED },
            resolved = byStatus[ComplaintStatus.RESOLVED] ?: 0,
            byStatus = byStatus,
            history = complaints.sortedByDescending { it.createdAtEpochMs }
        )
    }

    fun complaintsForProperty(complaints: List<Complaint>, propertyId: String): List<Complaint> {
        return complaints
            .filter { it.propertyId == propertyId }
            .sortedByDescending { it.createdAtEpochMs }
    }
}
