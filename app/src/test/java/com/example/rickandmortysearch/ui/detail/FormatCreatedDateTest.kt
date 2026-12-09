package com.example.rickandmortysearch.ui.detail

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale

class FormatCreatedDateTest {

    @Test
    fun `formats the API timestamp as a long date`() {
        assertEquals(
            "November 4, 2017",
            formatCreatedDate("2017-11-04T18:48:46.250Z", Locale.US, ZoneOffset.UTC),
        )
    }

    @Test
    fun `uses the given time zone for the calendar day`() {
        assertEquals(
            "November 5, 2017",
            formatCreatedDate("2017-11-04T18:48:46.250Z", Locale.US, ZoneId.of("Asia/Tokyo")),
        )
    }

    @Test
    fun `falls back to the raw text when it cannot be parsed`() {
        assertEquals("not a date", formatCreatedDate("not a date", Locale.US, ZoneOffset.UTC))
    }
}
