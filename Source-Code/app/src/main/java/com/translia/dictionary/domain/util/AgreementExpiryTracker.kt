package com.translia.dictionary.domain.util

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class AgreementStatus {
    ACTIVE,
    EXPIRING_SOON,
    EXPIRED
}

data class AgreementRecord(
    val startDate: LocalDate,
    val expiryDate: LocalDate,
    val renewalReminderDays: Long = 30
)

data class AgreementTrackerResult(
    val startDate: LocalDate,
    val expiryDate: LocalDate,
    val status: AgreementStatus,
    val daysUntilExpiry: Long,
    val renewalReminderDate: LocalDate,
    val isRenewalReminderDue: Boolean
)

object AgreementExpiryTracker {

    fun track(agreement: AgreementRecord, today: LocalDate = LocalDate.now()): AgreementTrackerResult {
        require(!agreement.expiryDate.isBefore(agreement.startDate)) {
            "Expiry date cannot be before start date"
        }
        require(agreement.renewalReminderDays >= 0) {
            "Renewal reminder days cannot be negative"
        }

        val daysUntilExpiry = ChronoUnit.DAYS.between(today, agreement.expiryDate)
        val renewalReminderDate = agreement.expiryDate.minusDays(agreement.renewalReminderDays)
        val isExpired = today.isAfter(agreement.expiryDate)
        val isRenewalReminderDue = !isExpired && !today.isBefore(renewalReminderDate)

        val status = when {
            isExpired -> AgreementStatus.EXPIRED
            isRenewalReminderDue -> AgreementStatus.EXPIRING_SOON
            else -> AgreementStatus.ACTIVE
        }

        return AgreementTrackerResult(
            startDate = agreement.startDate,
            expiryDate = agreement.expiryDate,
            status = status,
            daysUntilExpiry = daysUntilExpiry,
            renewalReminderDate = renewalReminderDate,
            isRenewalReminderDue = isRenewalReminderDue
        )
    }
}
