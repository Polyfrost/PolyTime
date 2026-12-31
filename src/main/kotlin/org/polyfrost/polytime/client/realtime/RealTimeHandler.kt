package org.polyfrost.polytime.client.realtime

import net.minecraft.client.Minecraft
import org.apache.logging.log4j.LogManager
import org.polyfrost.oneconfig.api.notifications.v1.Notifications
import org.polyfrost.oneconfig.api.platform.v1.Platform
import org.polyfrost.oneconfig.utils.v1.JsonUtils
import org.polyfrost.oneconfig.utils.v1.Multithreading
import org.polyfrost.polytime.client.PolyTimeConfig
import org.polyfrost.polytime.irlTime
import org.shredzone.commons.suncalc.MoonIllumination
import org.shredzone.commons.suncalc.MoonPhase
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar
import java.util.concurrent.atomic.AtomicBoolean

object RealTimeHandler {
    private val logger = LogManager.getLogger(RealTimeHandler::class.java)

    private val currentlyUpdatingTime = AtomicBoolean(false)

    @Volatile
    private var sunData: RealTimeData? = null

    @Volatile
    private var sunDataExpiresAt = 0L

    @Volatile
    private var failureNotified = false

    @Volatile
    private var nextTimeUpdateAttempt = 0L

    private const val TIME_UPDATE_RETRY_INTERVAL_MS = 30L * 1000L

    private var cachedLunarPhase = 0
    private var lastLunarPhaseUpdate = 0L
    private const val LUNAR_PHASE_UPDATE_INTERVAL_MS = 60L * 60L * 1000L

    @JvmStatic
    val currentLunarPhase: Int
        get() {
            val now = System.currentTimeMillis()

            if (now - lastLunarPhaseUpdate >= LUNAR_PHASE_UPDATE_INTERVAL_MS) {
                populateCurrentLunarPhase()
                lastLunarPhaseUpdate = now
            }

            return cachedLunarPhase
        }

    val currentTime: Float?
        get() {
            val sunData = sunData
            if (sunData == null) {
                populateTime()
                return null
            }

            if (System.currentTimeMillis() >= sunDataExpiresAt) {
                populateTime() // keep using yesterday's data until the refresh lands
            }

            return sunData.toGameHour(irlTime)
        }

    fun initialize() {
        if (!PolyTimeConfig.isIrlTime) {
            return
        }

        populateTime()
    }

    fun populateTime() {
        if (System.currentTimeMillis() < nextTimeUpdateAttempt) {
            return
        }

        if (!currentlyUpdatingTime.compareAndSet(false, true)) {
            return
        }

        try {
            Multithreading.submit(::fetchTime)
        } catch (e: Exception) {
            logger.error("Failed to schedule real-time data fetch", e)
            onFetchFailed()
            currentlyUpdatingTime.set(false)
        }
    }

    private fun fetchTime() {
        var updateSucceeded = false

        try {
            val (longitude, latitude) = obtainLongitudeLatitude() ?: return
            val data = RealTimeData.at(latitude, longitude, LocalDate.now(), ZoneId.systemDefault())
                ?: return logger.error("Failed to obtain real-time data")
            sunDataExpiresAt = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            sunData = data
            nextTimeUpdateAttempt = 0L
            updateSucceeded = true
            logger.info("Obtained real-time data: $data")
        } catch (e: Exception) {
            logger.error("Failed to obtain real-time data", e)
        } finally {
            if (!updateSucceeded) {
                onFetchFailed()
            }
            currentlyUpdatingTime.set(false)
        }
    }

    private fun onFetchFailed() {
        nextTimeUpdateAttempt = System.currentTimeMillis() + TIME_UPDATE_RETRY_INTERVAL_MS

        if (sunData == null && !failureNotified) {
            failureNotified = true
            Minecraft.getInstance().execute {
                Notifications.error(
                    "PolyTime",
                    Platform.i18n().translateString("polytime.notification.location_failed", TIME_UPDATE_RETRY_INTERVAL_MS / 1000)
                )
            }
        }
    }

    private fun populateCurrentLunarPhase() {
        val illumination = MoonIllumination.compute()
            .today()
            .timezone(Calendar.getInstance().timeZone)
            .execute()
        cachedLunarPhase = when (illumination.closestPhase) {
            MoonPhase.Phase.FULL_MOON -> 0
            MoonPhase.Phase.WANING_GIBBOUS -> 1
            MoonPhase.Phase.LAST_QUARTER -> 2
            MoonPhase.Phase.WANING_CRESCENT -> 3
            MoonPhase.Phase.NEW_MOON -> 4
            MoonPhase.Phase.WAXING_CRESCENT -> 5
            MoonPhase.Phase.FIRST_QUARTER -> 6
            MoonPhase.Phase.WAXING_GIBBOUS -> 7
            else -> 0
        }

        logger.info("Obtained lunar phase: $cachedLunarPhase")
    }

    private fun obtainLongitudeLatitude(): Pair<Double, Double>? {
        val json = JsonUtils.parseFromUrl("http://ip-api.com/json/")?.asJsonObject
        if (json == null) {
            logger.error("Failed to obtain JSON from ip-api.com")
            return null
        }

        if (!json.has("lat") || !json.has("lon")) {
            logger.error("ip-api.com did not return longitude and latitude values")
            return null
        }

        try {
            val longitude = json.get("lon").asDouble
            val latitude = json.get("lat").asDouble
            return Pair(longitude, latitude)
        } catch (e: Exception) {
            logger.error("Failed to obtain latitude and longitude from ip-api.com JSON", e)
            return null
        }
    }
}
