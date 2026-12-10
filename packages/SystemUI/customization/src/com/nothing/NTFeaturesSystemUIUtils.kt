/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing

import android.os.SystemProperties
import com.nothing.sdk.features.NtFeaturesUtils

object NTFeaturesSystemUIUtils {
    const val NTF_ASTEROIDS = "NTF_ASTEROIDS"
    const val NTF_COMMUNITY_KEYGUARD_CLOCK = "NTF_COMMUNITY_KEYGUARD_CLOCK"
    const val NTF_DYNAMIC_CLOCKFACE_TRANSITION = "NTF_DYNAMIC_CLOCKFACE_TRANSITION"

    private var supportCEKeyguardClock: Boolean? = null
    private var supportClockFaceTransition: Boolean? = null

    @JvmStatic
    fun isSupportCEKeyguardClock(): Boolean {
        if (supportCEKeyguardClock == null) {
            supportCEKeyguardClock = NtFeaturesUtils.isSupport(NTF_COMMUNITY_KEYGUARD_CLOCK)
        }
        if (supportCEKeyguardClock == true) {
            return true
        }
        return SystemProperties.get("ro.phone.shell.persist_color") == "Community Edition" &&
            NtFeaturesUtils.isSupport(NTF_ASTEROIDS)
    }

    fun isSupportClockFaceTransition(): Boolean {
        supportClockFaceTransition?.let { return it }
        val supported = NtFeaturesUtils.isSupport(NTF_DYNAMIC_CLOCKFACE_TRANSITION)
        supportClockFaceTransition = supported
        return supported
    }
}
