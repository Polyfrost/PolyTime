package org.polyfrost.polytime.client

import com.llamalad7.mixinextras.injector.wrapoperation.Operation
//? if >= 1.21.11 {
import net.minecraft.client.Minecraft
//?}
import org.polyfrost.polytime.client.realtime.RealTimeHandler
import org.polyfrost.polytime.realTimeToGameTime

object PolyTimeClient {
    @JvmStatic
    val currentTime: Long
        get() = if (PolyTimeConfig.isIrlTime) {
            RealTimeHandler.currentTime?.realTimeToGameTime() ?: NO_TIME
        } else if (PolyTimeConfig.fastTime) {
            (System.currentTimeMillis() * 0.02 * PolyTimeConfig.fastSpeed % 24000).toLong()
        } else {
            PolyTimeConfig.time.realTimeToGameTime()
        }

    const val NO_TIME = -1L

    private var overriding = false

    @JvmStatic
    val shouldOverride: Boolean
        get() = overriding && PolyTimeConfig.isEnabled

    @JvmStatic
    fun overriding(original: Operation<Void>, vararg args: Any?) {
        val previous = overriding
        val flips = !previous && PolyTimeConfig.isEnabled
        overriding = true
        if (flips) invalidateTimeCaches()
        try {
            original.call(*args)
        } finally {
            overriding = previous
            if (flips) invalidateTimeCaches()
        }
    }

    private fun invalidateTimeCaches() {
        //? if >= 1.21.11 {
        Minecraft.getInstance().level?.environmentAttributes()?.invalidateTickCache()
        //?}
    }

    @JvmStatic
    fun adjustTicks(ticks: Long): Long {
        val time = currentTime
        return if (time == NO_TIME) ticks else ticks - Math.floorMod(ticks, 24000L) + Math.floorMod(time, 24000L)
    }

    fun initialize() {
        PolyTimeConfig.preload()
        RealTimeHandler.initialize()
    }
}
