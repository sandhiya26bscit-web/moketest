package com.translia.dictionary

import com.translia.dictionary.domain.util.AgreementExpiryTracker
import com.translia.dictionary.domain.util.AgreementRecord
import com.translia.dictionary.domain.util.AgreementStatus
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgreementExpiryTrackerTest {

    @Test
    fun activeAgreementBeforeReminderWindow() {
        val record = AgreementRecord(
            startDate = LocalDate.of(2026, 1, 1),
            expiryDate = LocalDate.of(2026, 12, 31),
            renewalReminderDays = 30
        )

        val result = AgreementExpiryTracker.track(record, today = LocalDate.of(2026, 6, 1))

        assertEquals(AgreementStatus.ACTIVE, result.status)
        assertEquals(213, result.daysUntilExpiry)
        assertEquals(LocalDate.of(2026, 12, 1), result.renewalReminderDate)
        assertFalse(result.isRenewalReminderDue)
    }

    @Test
    fun marksReminderDueAndExpiringSoonWithinWindow() {
        val record = AgreementRecord(
            startDate = LocalDate.of(2026, 1, 1),
            expiryDate = LocalDate.of(2026, 12, 31),
            renewalReminderDays = 30
        )

        val result = AgreementExpiryTracker.track(record, today = LocalDate.of(2026, 12, 15))

        assertEquals(AgreementStatus.EXPIRING_SOON, result.status)
        assertEquals(16, result.daysUntilExpiry)
        assertTrue(result.isRenewalReminderDue)
    }

    @Test
    fun marksAgreementExpiredAfterExpiryDate() {
        val record = AgreementRecord(
            startDate = LocalDate.of(2025, 1, 1),
            expiryDate = LocalDate.of(2025, 12, 31),
            renewalReminderDays = 30
        )

        val result = AgreementExpiryTracker.track(record, today = LocalDate.of(2026, 1, 1))

        assertEquals(AgreementStatus.EXPIRED, result.status)
        assertEquals(-1, result.daysUntilExpiry)
        assertFalse(result.isRenewalReminderDue)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsExpiryBeforeStart() {
        AgreementExpiryTracker.track(
            AgreementRecord(
                startDate = LocalDate.of(2026, 5, 1),
                expiryDate = LocalDate.of(2026, 4, 1)
            ),
            today = LocalDate.of(2026, 4, 15)
        )
    }
}
