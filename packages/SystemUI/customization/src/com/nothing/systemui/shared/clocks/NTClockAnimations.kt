/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.systemui.shared.clocks

import com.android.systemui.plugins.keyguard.ui.clocks.ClockAnimations
import com.android.systemui.plugins.keyguard.ui.clocks.ClockAxisStyle
import com.android.systemui.plugins.keyguard.ui.clocks.ClockPositionAnimationArgs
import com.nothing.systemui.shared.clocks.view.NTClockView

class NTClockAnimations(
    val view: NTClockView,
    dozeFraction: Float,
    foldFractionValue: Float,
) : ClockAnimations {
    private val dozeState = NTClockAnimationState(dozeFraction)
    private val foldFraction = NTClockAnimationState(foldFractionValue)

    inner class NTClockAnimationState(private var fraction: Float) {
        var isActive: Boolean = fraction > 0.5f

        fun update(newFraction: Float): Boolean {
            val prevActive = isActive
            if (newFraction == fraction) {
                return prevActive
            }
            val nowActive = newFraction > fraction
            isActive = nowActive
            fraction = newFraction
            return prevActive != nowActive
        }
    }

    override fun charge() {}

    override fun onPositionAnimated(args: ClockPositionAnimationArgs) {}

    override fun doze(fraction: Float) {
        dozeState.update(fraction)
    }

    override fun enter() {}

    override fun fold(fraction: Float) {
        foldFraction.update(fraction)
    }

    override fun onPickerCarouselSwiping(swipingFraction: Float) {}

    override fun onFidgetTap(x: Float, y: Float) {}

    override fun onFontAxesChanged(style: ClockAxisStyle) {}
}
