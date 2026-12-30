package com.translia.dictionary

import com.translia.dictionary.domain.util.ComplaintManager
import com.translia.dictionary.domain.util.ComplaintPriority
import com.translia.dictionary.domain.util.ComplaintStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ComplaintManagerTest {

    @Test
    fun submitsComplaintWithNotesAndTracksStatusTransitions() {
        val initial = ComplaintManager.submitComplaint(
            id = "C-001",
            propertyId = "PROP-1",
            issueTitle = "Leaking kitchen sink",
            issueDescription = "Water drips continuously beneath the sink.",
            reportedBy = "Ravi",
            priority = ComplaintPriority.HIGH,
            notes = listOf("Photo attached"),
            createdAtEpochMs = 1_700_000_000_000L
        )

        assertEquals(ComplaintStatus.SUBMITTED, initial.status)
        assertEquals(listOf("Photo attached"), initial.notes)

        val withNote = ComplaintManager.addNote(initial, "Landlord notified", 1_700_000_100_000L)
        val inProgress = ComplaintManager.updateStatus(withNote, ComplaintStatus.IN_PROGRESS, 1_700_000_200_000L)
        val resolved = ComplaintManager.updateStatus(inProgress, ComplaintStatus.RESOLVED, 1_700_000_300_000L)

        assertEquals(2, resolved.notes.size)
        assertEquals("Landlord notified", resolved.notes[1])
        assertEquals(ComplaintStatus.IN_PROGRESS, inProgress.status)
        assertEquals(ComplaintStatus.RESOLVED, resolved.status)
        assertEquals(1_700_000_300_000L, resolved.updatedAtEpochMs)
    }

    @Test
    fun summarizesComplaintsAndOrdersHistory() {
        val c1 = ComplaintManager.submitComplaint(
            id = "C-1", propertyId = "PROP-1", issueTitle = "Broken fan",
            issueDescription = "Bedroom fan stopped working", reportedBy = "Ravi",
            createdAtEpochMs = 1_700_000_100_000L
        )
        val c2 = ComplaintManager.submitComplaint(
            id = "C-2", propertyId = "PROP-2", issueTitle = "Low water pressure",
            issueDescription = "Bathroom tap has weak flow", reportedBy = "Anita",
            createdAtEpochMs = 1_700_000_200_000L
        )
        val resolved = ComplaintManager.updateStatus(c1, ComplaintStatus.RESOLVED, 1_700_000_300_000L)
        val all = listOf(resolved, c2)

        val summary = ComplaintManager.summarize(all)

        assertEquals(2, summary.total)
        assertEquals(1, summary.open)
        assertEquals(1, summary.resolved)
        assertEquals(1, summary.byStatus[ComplaintStatus.SUBMITTED])
        assertEquals(1, summary.byStatus[ComplaintStatus.RESOLVED])
        assertEquals("C-2", summary.history.first().id)
        assertEquals(1, ComplaintManager.complaintsForProperty(all, "PROP-1").size)
        assertTrue(ComplaintManager.complaintsForProperty(all, "PROP-1").first().id == "C-1")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBlankIssueTitle() {
        ComplaintManager.submitComplaint(
            id = "C-BAD", propertyId = "PROP-1", issueTitle = "  ",
            issueDescription = "Something broke", reportedBy = "Ravi",
            createdAtEpochMs = 1_700_000_000_000L
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNoteWithEarlierTimestamp() {
        val c = ComplaintManager.submitComplaint(
            id = "C-3", propertyId = "PROP-1", issueTitle = "Crack in wall",
            issueDescription = "Visible crack near window", reportedBy = "Ravi",
            createdAtEpochMs = 1_700_000_500_000L
        )
        ComplaintManager.addNote(c, "Too early", 1_700_000_000_000L)
    }
}
