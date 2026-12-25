package org.polyfrost.polytime.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.polyfrost.polytime.client.realtime.RealTimeData
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs

class RealTimeDataTest {

    @Test
    fun `the sky never jumps`() {
        for ((name, data) in days()) {
            var previous = data.toGameHour(1439 / 60f)
            for (minute in 0..<1440) {
                val current = data.toGameHour(minute / 60f)
                val step = abs(current - previous) % 24f
                assertTrue(minOf(step, 24f - step) < 0.5f, "$name jumps from $previous to $current at minute $minute")
                previous = current
            }
        }
    }

    @Test
    fun `the sun is highest at noon and lowest at solar midnight`() {
        for ((name, data) in days()) {
            assertEquals(12f, data.toGameHour(data.noon), 0.01f, name)
            assertEquals(0f, data.toGameHour(data.nadir) % 24f, 0.01f, name)
        }
    }

    @Test
    fun `a day without a sunset or solar midnight still has sun times`() {
        assertNotNull(dataAt(LONDON, LocalDate.of(2026, 12, 24)))
        assertNotNull(dataAt(REYKJAVIK, LocalDate.of(2026, 6, 17)))
    }

    @Test
    fun `polar days and nights keep the sun in place`() {
        assertEquals(6f, dataAt(TROMSO, LocalDate.of(2026, 6, 21))?.toGameHour(3f))
        assertEquals(6f, dataAt(Place(74.3, 20.0, "Europe/Oslo"), LocalDate.of(2027, 4, 30))?.toGameHour(3f))
        assertEquals(18f, dataAt(TROMSO, LocalDate.of(2026, 12, 21))?.toGameHour(12f))
    }

    // solar midnight before 0:00, after it, and a sunset after 0:00
    private fun days(): Map<String, RealTimeData> = mapOf(
        "London in December" to checkNotNull(dataAt(LONDON, LocalDate.of(2026, 12, 1))),
        "London in January" to checkNotNull(dataAt(LONDON, LocalDate.of(2026, 1, 10))),
        "Reykjavik in June" to checkNotNull(dataAt(REYKJAVIK, LocalDate.of(2026, 6, 20))),
    )

    private fun dataAt(place: Place, date: LocalDate): RealTimeData? =
        RealTimeData.at(place.latitude, place.longitude, date, ZoneId.of(place.zone))

    private class Place(val latitude: Double, val longitude: Double, val zone: String)

    private companion object {
        val LONDON = Place(51.5, -0.12, "Europe/London")
        val REYKJAVIK = Place(64.1, -21.9, "Atlantic/Reykjavik")
        val TROMSO = Place(69.6, 18.9, "Europe/Oslo")
    }
}
