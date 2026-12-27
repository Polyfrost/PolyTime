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
        title = "polytime.config.enabled",
    )
    @JvmStatic
    var isEnabled = false

    @Checkbox(
        title = "polytime.config.use_irl_time",
    )
    @JvmStatic
    var isIrlTime = false

    @Checkbox(
        title = "polytime.config.use_irl_lunar_phase",
    )
    @JvmStatic
    var irlLunarPhases = false

    @Dropdown(
        title = "polytime.config.moon_phase",
        options = ["polytime.config.moon_phase.option.default", "polytime.config.moon_phase.option.full_moon", "polytime.config.moon_phase.option.waning_gibbous", "polytime.config.moon_phase.option.last_quarter", "polytime.config.moon_phase.option.waning_crescent", "polytime.config.moon_phase.option.new_moon", "polytime.config.moon_phase.option.waxing_crescent", "polytime.config.moon_phase.option.first_quarter", "polytime.config.moon_phase.option.waxing_gibbous"],
    )
    var moonPhase = 0

    @JvmStatic
    val moonPhaseOverride: Int
        get() = if (irlLunarPhases) RealTimeHandler.currentLunarPhase else moonPhase - 1

    @RadioButton(
        title = "polytime.config.display_time",
        options = ["polytime.config.display_time.option.clock", "polytime.config.display_time.option.ticks"],
    )
    private var displayTime = 0

    internal val showRawTicks: Boolean
        get() = displayTime == 1

    @Slider(
        title = "polytime.config.time",
        description = "polytime.config.time.description",
        min = 0f,
        max = 24f,
        step = 0.05f,
        formatter = MinecraftTimeFormatter::class
    )
    var time = 12f

    // A radio button would apply a preset as soon as controller or keyboard focus reached it.
    @Dropdown(
        title = "polytime.config.presets",
        options = ["polytime.config.presets.option.sunrise", "polytime.config.presets.option.day", "polytime.config.presets.option.sunset", "polytime.config.presets.option.night"],
    )
    @Suppress("UnusedPrivateProperty") // OneConfig reads and writes it through its option
    private var presets = -1

    @Checkbox(
        title = "polytime.config.fast_time",
    )
    var fastTime = false

    @Slider(
        title = "polytime.config.fast_speed",
        min = 0.1f,
        max = 100f,
        step = 0.1f
    )
    var fastSpeed = 10f

    @Keybind(
        title = "polytime.config.forward_key_bind",
        description = "polytime.config.forward_key_bind.description",
    )
    var forwardKeyBind = KeybindHelper.builder().key(InputConstants.KEY_RBRACKET).action(Consumer<Boolean> { timeDirection += if (it) 1 else -1 }).register()

    @Keybind(
        title = "polytime.config.backward_keybind",
        description = "polytime.config.backward_keybind.description",
    )
    var backwardKeybind = KeybindHelper.builder().key(InputConstants.KEY_LBRACKET).action(Consumer<Boolean> { timeDirection -= if (it) 1 else -1 }).register()

    @Slider(
        title = "polytime.config.keybind_speed",
        description = "polytime.config.keybind_speed.description",
        min = 0.1f,
        max = 12f,
        step = 0.1f
    )
    var keybindSpeed = 1f

    private var timeDirection = 0

    init {
        eventHandler { _: TickEvent.End ->
            if (timeDirection != 0) time = (time + timeDirection * keybindSpeed / 20f).coerceIn(0f, 24f)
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
