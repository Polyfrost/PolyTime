package org.polyfrost.polytime.client.realtime

import org.apache.logging.log4j.LogManager
import org.polyfrost.polytime.isWithinPeriod
import org.polyfrost.polytime.map
import org.shredzone.commons.suncalc.SunTimes
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

data class RealTimeData(
    val isAlwaysUp: Boolean,
    val isAlwaysDown: Boolean,
    val sunrise: Float,
    val sunset: Float,
    val noon: Float,
    val nadir: Float
) {
    companion object {
        private val logger = LogManager.getLogger(RealTimeData::class.java)

        fun at(latitude: Double, longitude: Double, date: LocalDate, zone: ZoneId): RealTimeData? {
            val times = SunTimes.compute()
                .at(latitude, longitude)
                .on(date)
                // some days have no sunset or solar midnight, since both can move past 0:00
                .limit(Duration.ofDays(2))
                .timezone(zone)
                .execute()
            val noon = times.noon ?: return null.also { logger.error("Noon time is null") }
            val nadir = times.nadir ?: return null.also { logger.error("Nadir time is null") }

            // next to a polar day or night, the sun can rise without setting or the other way round
            return RealTimeData(
                isAlwaysUp = times.set == null && !times.isAlwaysDown,
                isAlwaysDown = times.rise == null && !times.isAlwaysUp,
                sunrise = times.rise ?: noon,
                sunset = times.set ?: noon,
                noon,
                nadir
            )
        }

        private fun ZonedDateTime.parse(): Float {
            return hour + minute / 60f + second / 3600f
        }
    }

    constructor(
        isAlwaysUp: Boolean,
        isAlwaysDown: Boolean,
        sunrise: ZonedDateTime,
        sunset: ZonedDateTime,
        noon: ZonedDateTime,
        nadir: ZonedDateTime
    ) : this(
        isAlwaysUp,
        isAlwaysDown,
        sunrise.parse(),
        sunset.parse(),
        noon.parse(),
        nadir.parse()
    )

    fun toGameHour(hour: Float): Float = when {
        isAlwaysUp -> 6f
        isAlwaysDown -> 18f
        hour.isWithinPeriod(sunrise, noon) -> hour.calculateMappedTime(sunrise, noon, 5f, 12f)
        hour.isWithinPeriod(noon, sunset) -> hour.calculateMappedTime(noon, sunset, 12f, 19f)
        hour.isWithinPeriod(sunset, nadir) -> hour.calculateMappedTime(sunset, nadir, 19f, 24f)
        else -> hour.calculateMappedTime(nadir, sunrise, 0f, 5f)
    }

    private fun Float.calculateMappedTime(periodStart: Float, periodEnd: Float, gameStart: Float, gameEnd: Float): Float {
        var current = this
        var periodEndWrapped = periodEnd
        if (periodEndWrapped < periodStart) {
            periodEndWrapped += 24f
            if (current < periodStart) current += 24f
        }

        return map(current, periodStart, periodEndWrapped, gameStart, gameEnd)
    }
}
