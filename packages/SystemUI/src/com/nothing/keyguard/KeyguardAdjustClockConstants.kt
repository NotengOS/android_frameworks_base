/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.keyguard

import android.content.Context
import android.net.Uri
import android.provider.Settings
import com.nothing.NTFeaturesSystemUIUtils

object KeyguardAdjustClockConstants {
    const val CLOCK_ALIGNMENT = "clock_alignment"
    const val CLOCK_SIZE = "clock_text_size"
    const val CLOCKFACE_TRANSITION = "enable_dynamic_clockface_transition"
    const val ALIGNMENT_CENTER = 0
    const val ALIGNMENT_LEFT = 1
    const val CLOCK_SIZE_NORMAL = 0
    const val CLOCK_SIZE_SMALL = 1
    const val DISABLE_CLOCKFACE_TRANSITION = 0
    const val ENABLE_CLOCKFACE_TRANSITION = 1

    @JvmField
    val URI_CLOCK_ALIGNMENT: Uri = Settings.Secure.getUriFor(CLOCK_ALIGNMENT)
    @JvmField
    val URI_CLOCK_SIZE: Uri = Settings.Secure.getUriFor(CLOCK_SIZE)
    @JvmField
    val URI_CLOCKFACE_TRANSITION: Uri = Settings.Secure.getUriFor(CLOCKFACE_TRANSITION)

    @JvmStatic
    fun getAlignmentState(context: Context): Int {
        return Settings.Secure.getIntForUser(
            context.contentResolver,
            CLOCK_ALIGNMENT,
            ALIGNMENT_CENTER,
            -2,
        )
    }

    @JvmStatic
    fun getSizeState(context: Context): Int {
        return Settings.Secure.getIntForUser(
            context.contentResolver,
            CLOCK_SIZE,
            CLOCK_SIZE_NORMAL,
            -2,
        )
    }

    @JvmStatic
    fun isClockFaceTransitionEnabled(context: Context): Boolean {
        if (!NTFeaturesSystemUIUtils.isSupportClockFaceTransition()) {
            return false
        }
        return Settings.Secure.getIntForUser(
            context.contentResolver,
            CLOCKFACE_TRANSITION,
            ENABLE_CLOCKFACE_TRANSITION,
            -2,
        ) == ENABLE_CLOCKFACE_TRANSITION
    }
}
