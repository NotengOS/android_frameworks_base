/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.quicklook.weather

import com.android.systemui.customization.R
import kotlin.math.ceil

object WeatherUtils {
    private val SUNNY_CASE_ICON_TYPES = intArrayOf(1, 2)
    private val CLOUDY_CASE_ICON_TYPES = intArrayOf(7)
    private val HAZY_SUNSHINE_CASE_ICON_TYPES = intArrayOf(5)
    private val MOSTLY_CLOUDY_CASE_ICON_TYPES = intArrayOf(3, 4, 6)
    private val OVERCAST_CASE_ICON_TYPES = intArrayOf(8)
    private val FOG_CASE_ICON_TYPES = intArrayOf(11)
    private val RAIN_CASE_ICON_TYPES = intArrayOf(12, 13, 14, 18, 39, 40)
    private val THUNDERSTORM_CASE_ICON_TYPES = intArrayOf(15, 16, 17, 41, 42)
    private val SNOW_CASE_ICON_TYPES = intArrayOf(19, 20, 21, 22, 23, 24, 26, 29, 43, 44)
    private val SLEET_CASE_ICON_TYPES = intArrayOf(25)
    private val WINDY_CASE_ICON_TYPES = intArrayOf(32)
    private val CLEAR_NIGHT_CASE_ICON_TYPES = intArrayOf(33, 34)
    private val CLOUDY_NIGHT_CASE_ICON_TYPES = intArrayOf(35, 36, 38)
    private val HAZY_NIGHT_CASE_ICON_TYPES = intArrayOf(37)
    private val HOT_TEMPERATURE_CASE_ICON_TYPES = intArrayOf(30)
    private val COLD_TEMPERATURE_CASE_ICON_TYPES = intArrayOf(31)

    fun celsiusToFahrenheit(celsius: Int): Int = ceil(32.0 + (celsius * 1.8)).toInt()

    fun getWeatherIcon(type: Int): Int = when (type) {
        in SUNNY_CASE_ICON_TYPES -> R.drawable.ic_widget_sunny
        in CLOUDY_CASE_ICON_TYPES -> R.drawable.ic_widget_cloudy
        in HAZY_SUNSHINE_CASE_ICON_TYPES -> R.drawable.ic_widget_hazy_sunshine
        in MOSTLY_CLOUDY_CASE_ICON_TYPES -> R.drawable.ic_widget_partly_cloudy
        in OVERCAST_CASE_ICON_TYPES -> R.drawable.ic_widget_overcast
        in FOG_CASE_ICON_TYPES -> R.drawable.ic_widget_fog
        in RAIN_CASE_ICON_TYPES -> R.drawable.ic_widget_rainy
        in THUNDERSTORM_CASE_ICON_TYPES -> R.drawable.ic_widget_thunderstorms
        in SNOW_CASE_ICON_TYPES -> R.drawable.ic_widget_snow
        in SLEET_CASE_ICON_TYPES -> R.drawable.ic_widget_sleet
        in WINDY_CASE_ICON_TYPES -> R.drawable.ic_widget_windy
        in CLEAR_NIGHT_CASE_ICON_TYPES -> R.drawable.ic_widget_clear_night
        in CLOUDY_NIGHT_CASE_ICON_TYPES -> R.drawable.ic_widget_cloudy_night
        in HAZY_NIGHT_CASE_ICON_TYPES -> R.drawable.ic_widget_hazy_night
        in HOT_TEMPERATURE_CASE_ICON_TYPES -> R.drawable.ic_widget_hot
        in COLD_TEMPERATURE_CASE_ICON_TYPES -> R.drawable.ic_widget_cold
        else -> 0
    }
}
