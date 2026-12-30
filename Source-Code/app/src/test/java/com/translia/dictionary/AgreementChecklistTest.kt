package com.translia.dictionary

import com.translia.dictionary.domain.util.AgreementChecklist
import com.translia.dictionary.domain.util.AgreementChecklistManager
import com.translia.dictionary.domain.util.ChecklistItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgreementChecklistTest {

    private fun sampleChecklist() = AgreementChecklist(
        agreementId = "AGR-1",
        documentVerification = listOf(
            ChecklistItem("d1", "Landlord ID verified"),
            ChecklistItem("d2", "Property ownership proof")
        ),
        paymentConditions = listOf(
            ChecklistItem("p1", "Advance amount confirmed"),
            ChecklistItem("p2", "Monthly due date agreed")
        ),
        importantClauses = listOf(
            ChecklistItem("c1", "Notice period reviewed"),
            ChecklistItem("c2", "Lock-in period reviewed")
        ),
        signatures = listOf(
            ChecklistItem("s1", "Landlord signature"),
            ChecklistItem("s2", "Tenant signature")
        ),
        renewalDetails = listOf(
            ChecklistItem("r1", "Renewal notice window noted")
        )
    )

    @Test
    fun reportsInitialProgressAndPendingSections() {
        val progress = AgreementChecklistManager.progress(sampleChecklist())

        assertEquals(9, progress.total)
        assertEquals(0, progress.completed)
        assertEquals(9, progress.remaining)
        assertEquals(0, progress.completionPercent)
        assertFalse(progress.isComplete)
        assertEquals(5, progress.pendingBySection.size)
        assertEquals(listOf("Landlord ID verified", "Property ownership proof"), progress.pendingBySection["documentVerification"])
    }

    @Test
    fun checksItemsAndAchievesCompletion() {
        var checklist = sampleChecklist()
        checklist = AgreementChecklistManager.checkItem(checklist, "d1")
        checklist = AgreementChecklistManager.checkItem(checklist, "p1")
        val partial = AgreementChecklistManager.progress(checklist)

        assertEquals(2, partial.completed)
        assertEquals(7, partial.remaining)
        assertEquals(22, partial.completionPercent)
        assertFalse(partial.isComplete)

        listOf("d2", "p2", "c1", "c2", "s1", "s2", "r1").forEach {
            checklist = AgreementChecklistManager.checkItem(checklist, it)
        }
        val complete = AgreementChecklistManager.progress(checklist)

        assertEquals(9, complete.completed)
        assertEquals(0, complete.remaining)
        assertEquals(100, complete.completionPercent)
        assertTrue(complete.isComplete)
        assertTrue(complete.pendingBySection.isEmpty())
    }

    @Test
    fun unchecksItemWhenRequested() {
        var checklist = AgreementChecklistManager.checkItem(sampleChecklist(), "s1")
        checklist = AgreementChecklistManager.checkItem(checklist, "s1", checked = false)
        assertTrue(checklist.signatures.none { it.checked })
    }
}
