package com.example.travelapp.ui.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class JourneyDataTest {

    @Test
    fun `journey data initializes correctly`() {
        val journeyData = JourneyData(
            journeyId = "123",
            journeyTitle = "Trip to Rome",
            departureLocation = "London",
            destination = "Rome",
            departureDate = "2024-06-15",
            returnDate = "2024-06-20",
            notes = "Important trip"
        )

        assertEquals("123", journeyData.journeyId)
        assertEquals("Trip to Rome", journeyData.journeyTitle)
        assertEquals("London", journeyData.departureLocation)
        assertEquals("Rome", journeyData.destination)
        assertEquals("2025-06-15", journeyData.departureDate)
        assertEquals("2025-06-20", journeyData.returnDate)
        assertEquals("Important trip", journeyData.notes)
    }
}
