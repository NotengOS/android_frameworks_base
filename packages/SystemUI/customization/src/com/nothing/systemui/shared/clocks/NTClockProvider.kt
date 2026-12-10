/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.systemui.shared.clocks

import android.content.Context
import android.content.res.Resources
import android.os.SystemProperties
import android.os.Vibrator
import android.util.Log
import android.view.LayoutInflater
import com.android.systemui.customization.R
import com.android.systemui.plugins.keyguard.ui.clocks.ClockFontAxis.Companion.merge
import com.android.systemui.plugins.keyguard.ui.clocks.ClockMessageBuffers
import com.android.systemui.plugins.keyguard.ui.clocks.ClockMetadata
import com.android.systemui.plugins.keyguard.ui.clocks.ClockPickerConfig
import com.android.systemui.plugins.keyguard.ui.clocks.ClockProvider
import com.android.systemui.plugins.keyguard.ui.clocks.ClockSettings
import com.android.systemui.shared.clocks.controller.FlexClockController.Companion.getDefaultAxes
import com.nothing.NTFeaturesSystemUIUtils
import com.nothing.sdk.features.NtFeaturesUtils

class NTClockProvider(
    private val context: Context,
    private val layoutInflater: LayoutInflater,
    private val resources: Resources,
    private val vibrator: Vibrator? = null,
) : ClockProvider {
    private val tag = "NTClockProvider"
    private var messageBuffers: ClockMessageBuffers? = null
    private val isCEVersion: Boolean =
        SystemProperties.get("ro.phone.shell.persist_color") == "Community Edition" &&
            SystemProperties.get("ro.product.device") == "Asteroids"
    var supportOldQuicklook: Boolean

    init {
        Log.d(tag, "init")
        supportOldQuicklook = supportOldQuicklook()
    }

    override fun createClock(ctx: Context, settings: ClockSettings): NTClockController {
        val clockId = settings.clockId
        val clockType = when (clockId) {
            context.getString(NTClockType.NTYPE_16B.clockId) -> NTClockType.NTYPE_16B
            context.getString(NTClockType.GRAPHIC.clockId) -> NTClockType.GRAPHIC
            context.getString(NTClockType.OLD_QUICKLOOK.clockId) -> NTClockType.OLD_QUICKLOOK
            context.getString(NTClockType.GENERAL.clockId) -> NTClockType.GENERAL
            context.getString(NTClockType.SPACE_AGE.clockId) -> NTClockType.SPACE_AGE
            context.getString(NTClockType.POLYLINE.clockId) -> NTClockType.POLYLINE
            context.getString(NTClockType.NDOT_16B.clockId) -> NTClockType.NDOT_16B
            context.getString(NTClockType.LONDON_UG_16B.clockId) -> NTClockType.LONDON_UG_16B
            context.getString(NTClockType.NSEGMENTS.clockId) -> NTClockType.NSEGMENTS
            context.getString(NTClockType.GOOEY.clockId) -> NTClockType.GOOEY
            context.getString(NTClockType.MICROGRAPHICS.clockId) -> NTClockType.MICROGRAPHICS
            else -> NTClockType.NTYPE_16B
        }
        val selectedColorId = settings.metadata.optString("metadataSelectedColorId", "DEFAULT")
        return NTClockController(
            context = context,
            clockType = clockType,
            seedColor = settings.seedColor,
            metadataSelectedColorId = selectedColorId,
            layoutInflater = layoutInflater,
            messageBuffers = messageBuffers,
        )
    }

    override fun getClockPickerConfig(settings: ClockSettings): ClockPickerConfig {
        if (getClocks().none { it.clockId == settings.clockId }) {
            throw IllegalArgumentException("${settings.clockId} is unsupported by $tag")
        }
        val fontAxes = getDefaultAxes(settings).merge(settings.axes)
        Log.d(tag, " getClockPickerConfig:${settings.clockId}")
        return ClockPickerConfig(
            id = settings.clockId ?: "DEFAULT",
            name = resources.getString(R.string.clock_default_name),
            description = resources.getString(R.string.clock_default_description),
            thumbnail = resources.getDrawable(R.drawable.clock_default_thumbnail, null),
            isReactiveToTone = true,
            axes = fontAxes,
        )
    }

    override fun getClocks(): List<ClockMetadata> {
        val list = mutableListOf<ClockMetadata>()
        if (isCEVersion) {
            list.add(ClockMetadata(context.getString(NTClockType.NSEGMENTS.clockId)))
        }
        list.add(ClockMetadata(context.getString(NTClockType.NTYPE_16B.clockId)))
        list.add(ClockMetadata(context.getString(NTClockType.GOOEY.clockId)))
        list.add(ClockMetadata(context.getString(NTClockType.MICROGRAPHICS.clockId)))
        list.add(ClockMetadata(context.getString(NTClockType.NDOT_16B.clockId)))
        list.add(ClockMetadata(context.getString(NTClockType.GRAPHIC.clockId)))
        list.add(ClockMetadata(context.getString(NTClockType.GENERAL.clockId)))
        list.add(ClockMetadata(context.getString(NTClockType.LONDON_UG_16B.clockId)))
        if (supportOldQuicklook) {
            list.add(ClockMetadata(context.getString(NTClockType.OLD_QUICKLOOK.clockId)))
        }
        list.add(
            ClockMetadata(
                clockId = context.getString(NTClockType.SPACE_AGE.clockId),
                supportTransition = NtFeaturesUtils.isSupport(
                    "NTF_KEYGUARD_SPACE_AGE_CLOCKFACE_SUPPORT_TRANSITION",
                ),
            ),
        )
        list.add(ClockMetadata(context.getString(NTClockType.POLYLINE.clockId)))
        if (!isCEVersion && NtFeaturesUtils.isSupport(NTFeaturesSystemUIUtils.NTF_COMMUNITY_KEYGUARD_CLOCK)) {
            list.add(
                ClockMetadata(
                    clockId = context.getString(NTClockType.NSEGMENTS.clockId),
                    supportTransition = true,
                ),
            )
        }
        return list
    }

    override fun initialize(buffers: ClockMessageBuffers?) {
        messageBuffers = buffers
    }

    private fun supportOldQuicklook(): Boolean = NtFeaturesUtils.isSupport("NTF_SUPPORT_OLD_QUICKLOOK")
}
