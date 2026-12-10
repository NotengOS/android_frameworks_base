/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.systemui.shared.clocks

import android.graphics.Point
import androidx.constraintlayout.widget.ConstraintSet
import com.android.systemui.customization.clocks.view.DefaultClockFaceLayout
import com.android.systemui.log.core.MessageBuffer
import com.android.systemui.plugins.keyguard.VRect
import com.android.systemui.plugins.keyguard.ui.clocks.ClockFaceConfig
import com.android.systemui.plugins.keyguard.ui.clocks.ClockFaceController
import com.android.systemui.plugins.keyguard.ui.clocks.ClockFaceEvents
import com.android.systemui.plugins.keyguard.ui.clocks.ClockPreviewConfig
import com.android.systemui.plugins.keyguard.ui.clocks.ClockTickRate
import com.android.systemui.plugins.keyguard.ui.clocks.ClockViewIds
import com.android.systemui.plugins.keyguard.ui.clocks.ThemeConfig
import com.nothing.systemui.shared.clocks.view.NTClockView

class NTClockFaceController(
    override val view: NTClockView,
    clockViewId: String,
    clockTickRate: ClockTickRate = ClockTickRate.PER_MINUTE,
    messageBuffer: MessageBuffer? = null,
    isSnapshotClock: Boolean = false,
    isLargeClock: Boolean = false,
    hasCustomWeatherDataDisplay: Boolean = false,
) : ClockFaceController {
    override var animations: NTClockAnimations = NTClockAnimations(view, 0.0f, 0.0f)
    override val config: ClockFaceConfig = ClockFaceConfig(
        tickRate = clockTickRate,
        hasCustomWeatherDataDisplay = hasCustomWeatherDataDisplay,
    )
    override var theme: ThemeConfig = ThemeConfig(
        isDarkTheme = true,
        seedColor = view.resources.getColor(android.R.color.white, null),
    )

    var onClockFaceChangedCallback: (() -> Unit)? = null

    override val events: ClockFaceEvents = object : ClockFaceEvents {
        override fun onSecondaryDisplayChanged(onSecondaryDisplay: Boolean) {}

        @Deprecated("No longer necessary, pending removal")
        override fun onTargetRegionChanged(targetRegion: VRect) {}

        override fun onTimeTick() {
            view.refreshTime()
        }

        override fun onThemeChanged(theme: ThemeConfig) {
            this@NTClockFaceController.theme = theme
            view.onThemeChanged(theme)
        }

        override fun onFontSettingChanged(fontSizePx: Float) {
            view.onFontSettingChanged()
        }

        override fun onDozeChanged(dozing: Boolean) {
            view.onDozeChanged(dozing)
        }

        override fun onScreenOff(screenOff: Boolean) {
            view.onScreenOff(screenOff)
        }

        override fun onStartedWakingUp() {
            view.onStartedWakingUp()
        }

        override fun onStartedGoingToSleep(isKeyguardVisible: Boolean) {
            view.onStartedGoingToSleep(isKeyguardVisible)
        }

        override fun onDozeAmountChanged(linear: Float, eased: Float) {
            view.onDozeAmountChanged(linear, eased)
        }

        override fun onWakefulnessStateChanged(isWakingUp: Boolean, tapPosition: Point) {
            view.onWakefulnessStateChanged(isWakingUp, tapPosition)
        }

        override fun onClockFaceChanged(
            isCentered: Boolean,
            isNormalSize: Boolean,
            isClockFaceTransitionEnabled: Boolean,
        ) {
            if (isSnapshotClock) {
                view.onClockFaceChanged(true, true, true)
            } else {
                view.onClockFaceChanged(isCentered, isNormalSize, isClockFaceTransitionEnabled)
            }
            onClockFaceChangedCallback?.invoke()
        }
    }

    override val layout: DefaultClockFaceLayout = object : DefaultClockFaceLayout(view) {
        override fun applyPreviewConstraints(
            clockPreviewConfig: ClockPreviewConfig,
            constraints: ConstraintSet,
        ): ConstraintSet {
            super.applyPreviewConstraints(clockPreviewConfig, constraints)
            return constraints.apply {
                constrainHeight(
                    ClockViewIds.LOCKSCREEN_CLOCK_VIEW_SMALL,
                    ConstraintSet.WRAP_CONTENT,
                )
                connect(
                    ClockViewIds.LOCKSCREEN_CLOCK_VIEW_SMALL,
                    ConstraintSet.START,
                    ConstraintSet.PARENT_ID,
                    ConstraintSet.START,
                    0,
                )
            }
        }
    }.apply {
        views[0].id = if (isLargeClock) {
            ClockViewIds.LOCKSCREEN_CLOCK_VIEW_LARGE
        } else {
            ClockViewIds.LOCKSCREEN_CLOCK_VIEW_SMALL
        }
    }

    init {
        view.setIsSnapshotClockView(isSnapshotClock)
        if (messageBuffer != null) {
            view.messageBuffer = messageBuffer
        }
    }

    override fun updateClockface(
        isCentered: Boolean,
        isNormalSize: Boolean,
        isClockFaceTransitionEnabled: Boolean,
    ) {
        events.onClockFaceChanged(isCentered, isNormalSize, isClockFaceTransitionEnabled)
    }
}
