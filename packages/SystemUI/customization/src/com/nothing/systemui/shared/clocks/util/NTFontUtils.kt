/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.systemui.shared.clocks.util

import android.graphics.Typeface
import android.os.SystemProperties
import java.util.Locale

object NTFontUtils {
    private val NDOT_SUPPORTED_LANGUAGES = hashSetOf(
        Locale.ENGLISH.language,
        Locale.FRANCE.language,
        Locale.GERMAN.language,
        Locale.ITALIAN.language,
        "af", "da", "es", "et", "fi", "tl", "nb", "sv", "nl",
        "ru", "uk", "bg", "sr", "be", "mk", "pt",
    )

    @JvmStatic
    fun isNdotFontSupport(): Boolean {
        val lang = Locale.getDefault().language
        return ("ja" == lang && SystemProperties.get("persist.sys.ndot.ja", "") == "1") ||
            NDOT_SUPPORTED_LANGUAGES.contains(Locale(lang).language)
    }

    @JvmStatic
    fun getNdot55(): Typeface = Typeface.create("NDot55", Typeface.NORMAL)

    @JvmStatic
    fun getNdot57(): Typeface = Typeface.create("NDot57", Typeface.NORMAL)

    @JvmStatic
    fun getNdot77(): Typeface = Typeface.create("NDot77JPExtended", Typeface.NORMAL)

    @JvmStatic
    fun getTextTypeface(): Typeface {
        if (!isNdotFontSupport()) {
            return Typeface.DEFAULT
        }
        return if (Locale.getDefault().language == "ja") getNdot77() else getNdot55()
    }
}
