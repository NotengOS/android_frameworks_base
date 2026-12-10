/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.systemui.shared.clocks

import android.content.Context
import android.icu.util.TimeZone
import android.util.Log
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.android.systemui.plugins.keyguard.VRectF
import com.android.systemui.plugins.keyguard.ui.clocks.ClockConfig
import com.android.systemui.plugins.keyguard.ui.clocks.ClockController
import com.android.systemui.plugins.keyguard.ui.clocks.ClockEventListeners
import com.android.systemui.plugins.keyguard.ui.clocks.ClockEvents
import com.android.systemui.plugins.keyguard.ui.clocks.ClockMessageBuffers
import com.android.systemui.plugins.keyguard.ui.clocks.ClockTickRate
import com.nothing.systemui.shared.clocks.view.NTClockView
import java.io.PrintWriter

class NTClockController(
    context: Context,
    clockType: NTClockType,
    private val seedColor: Int?,
    private val metadataSelectedColorId: String,
    layoutInflater: LayoutInflater,
    messageBuffers: ClockMessageBuffers? = null,
) : ClockController {
    override val smallClock: NTClockFaceController
    override val largeClock: NTClockFaceController
    val snapshotClock: NTClockFaceController
    override val events: ClockEvents
    override val eventListeners: ClockEventListeners = ClockEventListeners()
    override val config: ClockConfig

    init {
        val parent = FrameLayout(context)
        val tickRate =
            if (clockType == NTClockType.GRAPHIC || clockType == NTClockType.MICROGRAPHICS) {
                ClockTickRate.PER_SECOND
            } else {
                ClockTickRate.PER_MINUTE
            }
        val hasCustomWeather = clockType == NTClockType.MICROGRAPHICS

        val smallView = layoutInflater.inflate(clockType.viewId, parent, false) as NTClockView
        smallClock = NTClockFaceController(
            view = smallView,
            clockViewId = "lockscreen_clock_view",
            clockTickRate = tickRate,
            messageBuffer = messageBuffers?.smallClockMessageBuffer,
            isSnapshotClock = false,
            isLargeClock = false,
            hasCustomWeatherDataDisplay = hasCustomWeather,
        )

        val largeView = layoutInflater.inflate(clockType.viewId, parent, false) as NTClockView
        largeClock = NTClockFaceController(
            view = largeView,
            clockViewId = "lockscreen_clock_view_large",
            clockTickRate = tickRate,
            messageBuffer = messageBuffers?.smallClockMessageBuffer,
            isSnapshotClock = false,
            isLargeClock = true,
            hasCustomWeatherDataDisplay = hasCustomWeather,
        )

        val snapshotView = layoutInflater.inflate(clockType.viewId, parent, false) as NTClockView
        snapshotClock = NTClockFaceController(
            view = snapshotView,
            clockViewId = "lockscreen_clock_snapview",
            clockTickRate = tickRate,
            messageBuffer = messageBuffers?.smallClockMessageBuffer,
            isSnapshotClock = true,
            isLargeClock = false,
            hasCustomWeatherDataDisplay = hasCustomWeather,
        )

        events = NTClockEvents(smallClock.view, snapshotClock.view, largeClock.view)

        smallClock.onClockFaceChangedCallback = { fireSmallClockBounds() }
        smallClock.view.onClockHeightChangedCallback = { fireSmallClockBounds() }

        config = ClockConfig(
            id = context.getString(clockType.clockId),
            name = "",
            description = "",
        )
    }

    override fun dump(pw: PrintWriter) {
        pw.print("smallClock=")
        smallClock.view.dump(pw)
    }

    override fun initialize(isDarkTheme: Boolean, dozeFraction: Float, foldFraction: Float) {
        Log.d(
            "NTClockController",
            "initialize() isDarkTheme = $isDarkTheme, dozeFraction = $dozeFraction, foldFraction = $foldFraction",
        )
        smallClock.animations = NTClockAnimations(smallClock.view, dozeFraction, foldFraction)
        largeClock.events.onThemeChanged(
            largeClock.theme.copy(
                isDarkTheme = isDarkTheme,
                seedColor = seedColor,
                metadataSelectedColorId = metadataSelectedColorId,
            ),
        )
        smallClock.events.onThemeChanged(
            smallClock.theme.copy(
                isDarkTheme = isDarkTheme,
                seedColor = seedColor,
                metadataSelectedColorId = metadataSelectedColorId,
            ),
        )
        events.onTimeZoneChanged(TimeZone.getDefault())
        smallClock.events.onTimeTick()
        largeClock.events.onTimeTick()
        snapshotClock.events.onThemeChanged(
            snapshotClock.theme.copy(isDarkTheme = isDarkTheme),
        )
        snapshotClock.events.onTimeTick()
        smallClock.events.onClockFaceChanged(true, true, true)
        largeClock.events.onClockFaceChanged(true, true, true)
        snapshotClock.events.onClockFaceChanged(true, true, true)
    }

    private fun fireSmallClockBounds() {
        val clockHeight = smallClock.view.getClockHeight().toFloat()
        eventListeners.fire {
            onBoundsChanged(VRectF(0.0f, 0.0f, 0.0f, clockHeight), isLargeClock = false)
        }
    }
}
