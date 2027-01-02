package org.polyfrost.polytime.client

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
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.OptionWidgets
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindHelper
import org.polyfrost.polytime.PolyTimeConstants
import org.polyfrost.polytime.client.realtime.RealTimeHandler
import org.polyfrost.polytime.realTimeToGameTime
import org.polyfrost.polytime.toClockTime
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
    )
    @JvmStatic
    var isEnabled = false

    @Checkbox(
        title = "Use IRL time",
    )
    @JvmStatic
    var isIrlTime = false

    @Checkbox(
        title = "Use IRL lunar phase",
    )
    @JvmStatic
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
        options = ["Clock", "Ticks"],
    )
    private var displayTime = 0

    internal val showRawTicks: Boolean
        get() = displayTime == 1

    @Slider(
        title = "Time",
        description = "Type a time in hours, like 13.5 for 13:30.",
        min = 0f,
        max = 24f,
        step = 0.05f,
        formatter = MinecraftTimeFormatter::class
    )
    var time = 12f

    // A radio button would apply a preset as soon as controller or keyboard focus reached it.
    @Dropdown(
        title = "Presets",
        options = ["Sunrise", "Day", "Sunset", "Night"],
    )
    @Suppress("UnusedPrivateProperty") // OneConfig reads and writes it through its option
    private var presets = -1

    @Checkbox(
        title = "Fast Time",
    )
    var fastTime = false

    @Slider(
        title = "Speed",
        min = 0.1f,
        max = 100f,
        step = 0.1f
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
        min = 0.1f,
        max = 12f,
        step = 0.1f
    )
    var keybindSpeed = 1f

    private var timeDirection = 0

    init {
        eventHandler { _: TickEvent.End ->
            if (timeDirection != 0 && isEnabled && !isIrlTime && !fastTime) time = (time + timeDirection * keybindSpeed / 20f).coerceIn(0f, 24f)
        }

        disableAllUnless("isEnabled")
        addDependency("moonPhase", "IRL Lunar Phase") { if (irlLunarPhases) Property.Display.DISABLED else Property.Display.SHOWN }

        addDependency("time", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("time", "Fast Time") { if (fastTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("presets", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("presets", "Fast Time") { if (fastTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("fastTime", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("fastSpeed", "fastTime")
        addDependency("fastSpeed", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }

        addDependency("forwardKeyBind", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("backwardKeybind", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("keybindSpeed", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("forwardKeyBind", "Fast Time") { if (fastTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("backwardKeybind", "Fast Time") { if (fastTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("keybindSpeed", "Fast Time") { if (fastTime) Property.Display.DISABLED else Property.Display.SHOWN }

        addCallback<Boolean>("isIrlTime") { enabled ->
            if (enabled && isEnabled) RealTimeHandler.populateTime()
            false
        }

        addCallback<Int>("displayTime") {
            refreshOptions("time")
            false
        }

        addCallback<Int>("presets") { preset ->
            val hours = when (preset) {
                0 -> 5.44f
                1 -> 9.02f
                2 -> 18.88f
                3 -> 20.81f
                else -> null
            }
            if (hours != null) {
                getProperty("time").setAs(hours)
                refreshOptions("time", "presets")
            }
            // Treat presets as actions, allowing the same preset to be selected again.
            true
        }
    }

    // OneConfig has no stable way to redraw an option after another one changed it
    @OptIn(ExperimentalOneConfigUiApi::class)
    private fun refreshOptions(vararg options: String) {
        options.forEach { OptionWidgets.refresh(getProperty(it)) }
    }
}

class MinecraftTimeFormatter : ValueFormatter {
    override fun format(value: Number): String {
        val hours = value.toFloat()
        return if (PolyTimeConfig.showRawTicks) (hours.realTimeToGameTime() % 24_000L).toString() else hours.toClockTime()
    }
}
