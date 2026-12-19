package org.polyfrost.polytime

import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToLong

val irlTime: Float
    get() {
        val calendar: Calendar = Calendar.getInstance()
        return calendar.get(Calendar.HOUR_OF_DAY) +
                calendar.get(Calendar.MINUTE) / 60f +
                calendar.get(Calendar.SECOND) / 3600f +
                calendar.get(Calendar.MILLISECOND) / 3600000f
    }

fun Float.isWithinPeriod(periodStart: Float, periodEnd: Float): Boolean {
    var current = this
    var end = periodEnd
    if (end < periodStart) {
        end += 24f
        if (current < periodStart) {
            current += 24f
        }
    }

    return current in periodStart..end
}

fun Float.realTimeToGameTime(): Long {
    return (this * 1_000f).roundToLong() + 18_000L
}

fun Float.toClockTime(): String {
    val seconds = (this * 3_600f).roundToLong() % 86_400L
    return String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3_600, seconds / 60 % 60, seconds % 60)
}

fun map(x: Float, inMin: Float, inMax: Float, outMin: Float, outMax: Float): Float {
    return (x - inMin) * (outMax - outMin) / (inMax - inMin) + outMin
}
