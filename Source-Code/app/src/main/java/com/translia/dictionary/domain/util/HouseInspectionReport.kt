package com.translia.dictionary.domain.util

enum class ConditionRating {
    EXCELLENT,
    GOOD,
    FAIR,
    POOR,
    DAMAGED
}

data class PhotoRecord(
    val filePath: String,
    val caption: String = ""
)

data class FurnitureItem(
    val name: String,
    val status: ConditionRating,
    val notes: String = ""
)

data class DamageItem(
    val location: String,
    val description: String,
    val severity: ConditionRating = ConditionRating.DAMAGED,
    val photo: PhotoRecord? = null
)

data class RoomInspection(
    val roomName: String,
    val condition: ConditionRating,
    val furniture: List<FurnitureItem> = emptyList(),
    val damages: List<DamageItem> = emptyList(),
    val notes: String = "",
    val photos: List<PhotoRecord> = emptyList()
)

data class HouseInspectionReport(
    val propertyId: String,
    val inspectorName: String,
    val inspectedAtEpochMs: Long,
    val rooms: List<RoomInspection>,
    val generalNotes: String = "",
    val photos: List<PhotoRecord> = emptyList()
) {
    val totalDamages: Int
        get() = rooms.sumOf { it.damages.size }

    val totalPhotos: Int
        get() = photos.size + rooms.sumOf { room -> room.photos.size + room.damages.count { it.photo != null } }

    fun roomsNeedingAttention(): List<RoomInspection> {
        return rooms.filter { room ->
            room.condition == ConditionRating.POOR ||
                room.condition == ConditionRating.DAMAGED ||
                room.damages.isNotEmpty() ||
                room.furniture.any { it.status == ConditionRating.POOR || it.status == ConditionRating.DAMAGED }
        }
    }
}

object HouseInspectionReportValidator {

    fun validate(report: HouseInspectionReport): HouseInspectionReport {
        require(report.propertyId.isNotBlank()) { "Property ID cannot be blank" }
        require(report.inspectorName.isNotBlank()) { "Inspector name cannot be blank" }
        require(report.inspectedAtEpochMs > 0) { "Inspection time must be valid" }
        require(report.rooms.isNotEmpty()) { "At least one room inspection is required" }

        report.rooms.forEach { room ->
            require(room.roomName.isNotBlank()) { "Room name cannot be blank" }
            room.furniture.forEach { item ->
                require(item.name.isNotBlank()) { "Furniture name cannot be blank" }
            }
            room.damages.forEach { damage ->
                require(damage.location.isNotBlank()) { "Damage location cannot be blank" }
                require(damage.description.isNotBlank()) { "Damage description cannot be blank" }
            }
            room.photos.forEach { photo ->
                require(photo.filePath.isNotBlank()) { "Photo path cannot be blank" }
            }
        }
        report.photos.forEach { photo ->
            require(photo.filePath.isNotBlank()) { "Photo path cannot be blank" }
        }
        return report
    }
}
