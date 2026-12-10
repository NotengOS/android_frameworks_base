/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.utils

import android.net.Uri

object NTQuickLookUtils {
    const val SWITCH_AUTHORITY = "com.nothing.quicklook.share"
    const val SWITCH_CALENDAR_KEY = "calendar"
    const val SWITCH_METHOD_QUERY = "queryQuickLookSettings"
    const val SWITCH_WEATHER_KEY = "weather"
    const val WEATHER_AUTHORITY = "com.nothing.weather.share"
    const val WEATHER_CURR_DES_KEY = "current_weather_description"
    const val WEATHER_CURR_ICON_KEY = "current_weather_icon"
    const val WEATHER_CURR_TEMP_KEY = "current_temp"
    const val WEATHER_IS_FORCE_REQUEST_KEY = "is_force_request"
    const val WEATHER_METHOD_QUERY = "query_weather_info"
    const val WEATHER_METHOD_QUERY_TEMP_UNIT = "query_weather_temp_unit"
    const val WEATHER_REQUEST_TYPE_KEY = "request_type"
    const val WEATHER_REQ_CURRENT_WITH_TODAY = "currentWithToday"
    const val WEATHER_RESPONSE_FAILURE = 2
    const val WEATHER_RESPONSE_NO_PERMISSION = 3
    const val WEATHER_RESPONSE_STATUS_KEY = "response_status"
    const val WEATHER_RESPONSE_SUCCESS = 1
    const val WEATHER_TEMP_UNIT_KEY = "temp_unit"
    const val WEATHER_TODAY_TEMP_MAX_KEY = "today_temp_max"
    const val WEATHER_TODAY_TEMP_MIN_KEY = "today_temp_min"

    @JvmField
    val SWITCH_SETTINGS_URI: Uri = Uri.parse("content://com.nothing.quicklook.share/query/switch_settings")

    @JvmField
    val CALENDAR_EVENTS_URL: Uri = Uri.parse("content://com.nothing.quicklook.share/calendar/instances/when")
}
