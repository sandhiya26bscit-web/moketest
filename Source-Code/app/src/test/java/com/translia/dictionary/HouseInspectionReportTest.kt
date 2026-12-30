package com.translia.dictionary

import com.translia.dictionary.domain.util.ConditionRating
import com.translia.dictionary.domain.util.DamageItem
import com.translia.dictionary.domain.util.FurnitureItem
import com.translia.dictionary.domain.util.HouseInspectionReport
import com.translia.dictionary.domain.util.HouseInspectionReportValidator
import com.translia.dictionary.domain.util.PhotoRecord
import com.translia.dictionary.domain.util.RoomInspection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HouseInspectionReportTest {

    @Test
    fun buildsReportWithRoomsFurnitureDamagesNotesAndPhotos() {
        val report = HouseInspectionReport(
            propertyId = "PROP-101",
            inspectorName = "Ravi",
            inspectedAtEpochMs = 1_700_000_000_000L,
            generalNotes = "Overall move-in inspection completed.",
            photos = listOf(PhotoRecord("photos/front.jpg", "Front view")),
            rooms = listOf(
                RoomInspection(
                    roomName = "Living Room",
                    condition = ConditionRating.GOOD,
                    furniture = listOf(
                        FurnitureItem("Sofa", ConditionRating.GOOD, "Minor wear"),
                        FurnitureItem("TV Stand", ConditionRating.FAIR, "Small scratch")
                    ),
                    damages = listOf(
                        DamageItem("North wall", "Paint peeling", ConditionRating.POOR, PhotoRecord("photos/living-wall.jpg"))
                    ),
                    notes = "Needs paint touch-up.",
                    photos = listOf(PhotoRecord("photos/living.jpg"))
                ),
                RoomInspection(
                    roomName = "Bedroom",
                    condition = ConditionRating.EXCELLENT,
                    furniture = listOf(FurnitureItem("Bed", ConditionRating.EXCELLENT)),
                    notes = "No issues."
                )
            )
        )

        val validated = HouseInspectionReportValidator.validate(report)

        assertEquals(2, validated.rooms.size)
        assertEquals(1, validated.totalDamages)
        assertEquals(3, validated.totalPhotos)
        assertEquals("Living Room", validated.rooms.first().roomName)
        assertEquals("Sofa", validated.rooms.first().furniture.first().name)
        assertEquals("Paint peeling", validated.rooms.first().damages.first().description)
        assertEquals("Overall move-in inspection completed.", validated.generalNotes)
    }

    @Test
    fun flagsRoomsNeedingAttention() {
        val report = HouseInspectionReport(
            propertyId = "PROP-202",
            inspectorName = "Anita",
            inspectedAtEpochMs = 1_700_000_100_000L,
            rooms = listOf(
                RoomInspection(
                    roomName = "Kitchen",
                    condition = ConditionRating.POOR,
                    notes = "Leak under sink"
                ),
                RoomInspection(
                    roomName = "Bathroom",
                    condition = ConditionRating.GOOD,
                    damages = listOf(DamageItem("Ceiling", "Water stain"))
                ),
                RoomInspection(
                    roomName = "Guest Room",
                    condition = ConditionRating.GOOD
                )
            )
        )

        val flagged = HouseInspectionReportValidator.validate(report).roomsNeedingAttention()

        assertEquals(2, flagged.size)
        assertTrue(flagged.any { it.roomName == "Kitchen" })
        assertTrue(flagged.any { it.roomName == "Bathroom" })
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMissingRoomName() {
        HouseInspectionReportValidator.validate(
            HouseInspectionReport(
                propertyId = "PROP-303",
                inspectorName = "Inspector",
                inspectedAtEpochMs = 1_700_000_200_000L,
                rooms = listOf(RoomInspection(roomName = "", condition = ConditionRating.GOOD))
            )
        )
    }
}
