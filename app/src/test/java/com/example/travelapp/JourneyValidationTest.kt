package com.example.travelapp.ui.utils

import org.junit.Assert.*
import org.junit.Test

class JourneyValidationTest {

    @Test
    fun `journey title validation returns false when empty`() {
        val title = ""
        assertFalse(validateJourneyTitle(title))
    }

    @Test
    fun `journey title validation returns true when valid`() {
        val title = "Trip to Rome"
        assertTrue(validateJourneyTitle(title))
    }

    private fun validateJourneyTitle(title: String): Boolean {
        return title.isNotBlank()
    }
}
