/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.systemui.shared.clocks

import android.content.res.Resources
import android.icu.util.TimeZone
import android.text.format.DateFormat
import com.android.systemui.plugins.keyguard.data.model.AlarmData
import com.android.systemui.plugins.keyguard.data.model.WeatherData
import com.android.systemui.plugins.keyguard.data.model.ZenData
import com.android.systemui.plugins.keyguard.ui.clocks.ClockEvents
import com.android.systemui.plugins.keyguard.ui.clocks.TimeFormatKind
import com.nothing.quicklook.calendar.CalendarSimpleData
import com.nothing.systemui.shared.clocks.view.NTClockView
import java.util.Locale

class NTClockEvents(
    private val view: NTClockView,
    private val snapshot: NTClockView? = null,
    private val large: NTClockView? = null,
) : ClockEvents {
    override fun onUiModeChanged(resources: Resources) {}

    override fun onWeatherDataChanged(data: WeatherData) {}

    override fun onZenDataChanged(data: ZenData) {}

    override fun onAlarmDataChanged(data: AlarmData) {
        view.onAlarmDataChanged(data)
        snapshot?.onAlarmDataChanged(data)
        large?.onAlarmDataChanged(data)
    }

    override fun onCalendarDataChanged(data: CalendarSimpleData?) {
        view.onCalendarDataChanged(data)
        snapshot?.onCalendarDataChanged(data)
        large?.onCalendarDataChanged(data)
    }

    override fun onLocaleChanged(locale: Locale) {
        val is24Hour = DateFormat.is24HourFormat(view.context)
        view.refreshFormat(is24Hour, locale)
        snapshot?.refreshFormat(is24Hour, locale)
        large?.refreshFormat(is24Hour, locale)
    }

    override fun onTimeFormatChanged(formatKind: TimeFormatKind) {
        val is24Hour = formatKind == TimeFormatKind.FULL_DAY
        view.onTimeFormatChanged(is24Hour)
        snapshot?.onTimeFormatChanged(is24Hour)
        large?.onTimeFormatChanged(is24Hour)
    }

    override fun onTimeZoneChanged(timeZone: TimeZone) {
        val is24Hour = DateFormat.is24HourFormat(view.context)
        view.onTimeZoneChanged(timeZone)
        view.refreshFormat(is24Hour)
        snapshot?.onTimeZoneChanged(timeZone)
        snapshot?.refreshFormat(is24Hour)
        large?.onTimeZoneChanged(timeZone)
        large?.refreshFormat(is24Hour)
    }

    override fun onWeatherDataChanged(data: com.nothing.quicklook.weather.WeatherData?) {
        view.onWeatherDataChanged(data)
        snapshot?.onWeatherDataChanged(data)
        large?.onWeatherDataChanged(data)
    }

    override fun onDateChanged() {
        view.onDateChanged()
        snapshot?.onDateChanged()
        large?.onDateChanged()
    }
}
