package com.translia.dictionary.domain.util

data class ChecklistItem(
    val id: String,
    val description: String,
    val checked: Boolean = false
)

data class AgreementChecklist(
    val agreementId: String,
    val documentVerification: List<ChecklistItem> = emptyList(),
    val paymentConditions: List<ChecklistItem> = emptyList(),
    val importantClauses: List<ChecklistItem> = emptyList(),
    val signatures: List<ChecklistItem> = emptyList(),
    val renewalDetails: List<ChecklistItem> = emptyList()
)

data class ChecklistProgress(
    val total: Int,
    val completed: Int,
    val remaining: Int,
    val isComplete: Boolean,
    val completionPercent: Int,
    val pendingBySection: Map<String, List<String>>
)

object AgreementChecklistManager {

    fun progress(checklist: AgreementChecklist): ChecklistProgress {
        val sections = mapOf(
            "documentVerification" to checklist.documentVerification,
            "paymentConditions" to checklist.paymentConditions,
            "importantClauses" to checklist.importantClauses,
            "signatures" to checklist.signatures,
            "renewalDetails" to checklist.renewalDetails
        )
        val allItems = sections.values.flatten()
        val completed = allItems.count { it.checked }
        val total = allItems.size
        val pendingBySection = sections.mapValues { (_, items) ->
            items.filterNot { it.checked }.map { it.description }
        }.filterValues { it.isNotEmpty() }

        return ChecklistProgress(
            total = total,
            completed = completed,
            remaining = total - completed,
            isComplete = total > 0 && completed == total,
            completionPercent = if (total == 0) 0 else (completed * 100) / total,
            pendingBySection = pendingBySection
        )
    }

    fun checkItem(checklist: AgreementChecklist, itemId: String, checked: Boolean = true): AgreementChecklist {
        fun update(items: List<ChecklistItem>) = items.map { item ->
            if (item.id == itemId) item.copy(checked = checked) else item
        }
        return checklist.copy(
            documentVerification = update(checklist.documentVerification),
            paymentConditions = update(checklist.paymentConditions),
            importantClauses = update(checklist.importantClauses),
            signatures = update(checklist.signatures),
            renewalDetails = update(checklist.renewalDetails)
        )
    }
}
