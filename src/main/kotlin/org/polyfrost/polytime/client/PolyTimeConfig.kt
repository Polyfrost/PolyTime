package org.polyfrost.polytime.client

import androidx.compose.runtime.mutableIntStateOf
import com.mojang.blaze3d.platform.InputConstants
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.ValueFormatter
import org.polyfrost.oneconfig.api.config.v1.annotations.Checkbox
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown
import org.polyfrost.oneconfig.api.config.v1.annotations.Keybind
import org.polyfrost.oneconfig.api.config.v1.annotations.RadioButton
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.event.v1.eventHandler
import org.polyfrost.oneconfig.api.event.v1.events.TickEvent
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindHelper
import org.polyfrost.polytime.PolyTimeConstants
import org.polyfrost.polytime.client.realtime.RealTimeHandler
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.function.Consumer

object PolyTimeConfig : Config("${PolyTimeConstants.ID}.json", "/assets/polytime/polytime_dark.svg", PolyTimeConstants.NAME, Category.QOL) {
    // TODO
    // @Info(
    //     text = "Credits to Fyu for the original TimeChanger mod.",
    //     type = InfoType.INFO,
    //     size = 2,
    //     category = "Time"
    // )
    // private var credits = false

    @Switch(
        title = "Enabled",
    ) @JvmStatic var isEnabled = false

    @Checkbox(
        title = "Use IRL time",
    ) @JvmStatic
    var isIrlTime = false

    @Checkbox(
        title = "Use IRL lunar phase",
    ) @JvmStatic
    var irlLunarPhases = false

    @Dropdown(
        title = "Moon phase",
        options = ["Default", "Full Moon", "Waning Gibbous", "Last Quarter", "Waning Crescent", "New Moon", "Waxing Crescent", "First Quarter", "Waxing Gibbous"],
    )
    var moonPhase = 0

    @JvmStatic
    val moonPhaseOverride: Int
        get() = if (irlLunarPhases) RealTimeHandler.currentLunarPhase else moonPhase - 1

    @RadioButton(
        title = "Display time",
        options = ["HH:MM:SS", "-1300-22700"],
    )
    private var displayTime = 0

    private val displayTimeState = mutableIntStateOf(0)

    internal val showRawTicks: Boolean
        get() {
            // Observe the selected format so the number field refreshes immediately.
            displayTimeState.intValue
            return displayTime == 1
        }

    @Slider(
        title = "Time",
        description = "Drag in 30-tick steps from -1300 to 22700",
        min = -1300f, max = 22700f, step = 30f,
        formatter = MinecraftTimeFormatter::class
    )
    var time = -1300f
        set(value) {
            field = Math.round(value.coerceIn(-1300f, 22700f)).toFloat()
        }

    @RadioButton(
        title = "PRESETS",
        options = ["SUNRISE", "DAY", "SUNSET", "NIGHT"],
    )
    private var presets = -1

    @Checkbox(
        title = "Fast Time",
    )
    var fastTime = false

    @Slider(
        title = "Speed",
        min = 0.1f, max = 100f, step = 0.1f
    )
    var fastSpeed = 10f

    @Keybind(
        title = "Forward Key Bind",
        description = "Moves time forwards while held.",
    )
    var forwardKeyBind = KeybindHelper.builder().key(InputConstants.KEY_RBRACKET).action(Consumer<Boolean> { timeDirection += if (it) 1 else -1 }).register()

    @Keybind(
        title = "Backward Key Bind",
        description = "Moves time backwards while held.",
    )
    var backwardKeybind = KeybindHelper.builder().key(InputConstants.KEY_LBRACKET).action(Consumer<Boolean> { timeDirection -= if (it) 1 else -1 }).register()

    @Slider(
        title = "Key Bind Speed",
        description = "In-game hours per second while a key bind is held.",
        min = 0.1f, max = 12f, step = 0.1f
    )
    var keybindSpeed = 1f

    private var timeDirection = 0

    init {
        eventHandler { _: TickEvent.End ->
            if (timeDirection != 0) time = (time + timeDirection * keybindSpeed / 0.02f).coerceIn(-1300f, 22700f)
        }

        addDependency("moonPhase", "IRL Lunar Phase") { if (irlLunarPhases) Property.Display.DISABLED else Property.Display.SHOWN }

        addDependency("time", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("time", "Fast Time") { if (fastTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("presets", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("presets", "Fast Time") { if (fastTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("fastTime", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("fastSpeed", "fastTime")

        addDependency("forwardKeyBind", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("backwardKeybind", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("keybindSpeed", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }

        addCallback<Boolean>("isIrlTime") { enabled ->
            if (enabled) RealTimeHandler.populateTime()
            false
        }

        addCallback<Int>("displayTime") { format ->
            displayTimeState.intValue = format
            false
        }

        addCallback<Int>("presets") { preset ->
            val ticks = when (preset) {
                0 -> -560f
                1 -> 3020f
                2 -> 12880f
                3 -> 14810f
                else -> null
            }
            if (ticks != null) getProperty("time").setAs(ticks)
            // Treat presets as actions, allowing the same preset to be selected again.
            true
        }
    }
}

/** Displays the Minecraft day clock while keeping the underlying slider value in ticks. */
class MinecraftTimeFormatter : ValueFormatter {
    override fun format(value: Number): String {
        if (PolyTimeConfig.showRawTicks) return Math.round(value.toDouble()).toString()

        // Minecraft tick zero is 06:00, and one full day is 24,000 ticks.
        val ticks = Math.floorMod(Math.round(value.toDouble()) + 6000L, 24000L)
        val seconds = ticks * 86400L / 24000L
        return LocalTime.ofSecondOfDay(seconds).format(CLOCK_FORMAT)
    }

    companion object {
        private val CLOCK_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT)
    }
}
