package org.polyfrost.polytime.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.polyfrost.polytime.realTimeToGameTime
import org.polyfrost.polytime.toClockTime

class TimeConversionTest {

    @Test
    fun `hours convert to the nearest tick`() {
        assertEquals(6_000L, 12f.realTimeToGameTime() % 24_000L)
        assertEquals(18_000L, 24f.realTimeToGameTime() % 24_000L)
        for (tick in 0L..24_000L) assertEquals(tick + 18_000L, (tick / 1_000f).realTimeToGameTime())
    }

    @Test
    fun `hours show as a clock time`() {
        assertEquals("00:00:00", 0f.toClockTime())
        assertEquals("05:26:24", 5.44f.toClockTime())
        assertEquals("13:30:00", 13.5f.toClockTime())
        assertEquals("00:00:00", 24f.toClockTime())
    }
}
