/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.systemui.shared.clocks.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.icu.text.DateFormat
import android.icu.text.DisplayContext
import android.icu.util.TimeZone
import android.os.Handler
import android.os.Looper
import android.os.SystemProperties
import android.text.TextUtils
import android.util.AttributeSet
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.android.systemui.customization.R
import com.android.systemui.plugins.keyguard.data.model.AlarmData
import com.nothing.quicklook.calendar.CalendarSimpleData
import com.nothing.quicklook.calendar.CalendarUtils
import com.nothing.quicklook.weather.WeatherData
import com.nothing.quicklook.weather.WeatherUtils
import com.nothing.systemui.shared.clocks.util.NTFontUtils
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class OldQuickLookClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : NTClockView(context, attrs, defStyleAttr, defStyleRes) {

    override val clockTag: String = "OLDQuickLookClockView"
    val ALARM_VISIBILITY_HOURS: Int = 12

    private var calendarData: CalendarSimpleData? = null
    private val currentTime = Date()
    private val uiHandler = Handler(Looper.getMainLooper())
    private var isDarkTheme: Boolean? = null
    private var lastText: String? = null
    private var nextAlarm: String = ""
    private var parentWidth: Int = -1
    private var parentHeight: Int = -1
    private var weatherData: WeatherData? = null
    private val datePattern: String = context.getString(R.string.nt_system_ui_aod_date_pattern)

    override fun drawClock(canvas: Canvas) {}

    protected fun updateDateInfo() {
        uiHandler.postDelayed({
            val formattedDate = getFormattedDateLocked()
            Log.d(clockTag, "updateDateInfo: $formattedDate")
            if (formattedDate != lastText) {
                lastText = formattedDate
                findViewById<TextView>(R.id.date_text_view)?.text = lastText
            }
            refreshInfo(calendarData, weatherData)
        }, 100L)
    }

    protected fun getFormattedDateLocked(): String? {
        val locale = Locale.getDefault()
        Log.d(clockTag, " getFormattedDateLocked:$locale")
        val formatter = DateFormat.getInstanceForSkeleton(datePattern, locale)
        formatter.setContext(DisplayContext.CAPITALIZATION_FOR_BEGINNING_OF_SENTENCE)
        currentTime.time = System.currentTimeMillis()
        return formatter.format(currentTime)
    }

    override fun refreshTime() {
        super.refreshTime()
        val time = timeStr
        if (time.isNotEmpty()) {
            findViewById<TextView>(R.id.clock_text_view)?.text = time
        }
        refreshInfo(calendarData, weatherData)
        updateDateInfo()
        requestLayout()
    }

    override fun onCalendarDataChanged(data: CalendarSimpleData?) {
        Log.d(clockTag, "onCalendarDataChanged: $data")
        if (calendarData == data) return
        calendarData = data
        refreshInfo(data, weatherData)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val child = getChildAt(0) ?: return
        val top = (height - child.measuredHeight) / 2
        child.layout(0, top, child.measuredWidth, top + child.measuredHeight)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        Log.d(clockTag, " onAttachedToWindow:")
        refreshUI()
    }

    fun refreshUI() {
        val textPaddingTop = (resources.getDimension(R.dimen.old_clock_text_padding_top) * scaleRatio).toInt()
        val textMarginTop = (resources.getDimension(R.dimen.old_clock_text_margin_top) * scaleRatio).toInt()
        val oneLineMarginTop = (resources.getDimension(R.dimen.old_one_line_info_clock_text_margin_top) * scaleRatio).toInt()
        val textMarginBottom = (resources.getDimension(R.dimen.old_clock_text_margin_bottom) * scaleRatio).toInt()
        val infoPadding = (resources.getDimension(R.dimen.old_clock_info_text_padding) * scaleRatio).toInt()
        val weatherPadding = (resources.getDimension(R.dimen.old_clock_weather_info_text_padding) * scaleRatio).toInt()
        val iconSize = (resources.getDimension(R.dimen.old_clock_icon_primary_size) * scaleRatio).toInt()
        val alarmIconSize = (resources.getDimension(R.dimen.old_clock_alarm_icon_primary_size) * scaleRatio).toInt()
        val primaryTextSize = resources.getDimension(R.dimen.old_clock_primary_text_size) * scaleRatio
        val secondaryTextSize = resources.getDimension(R.dimen.old_clock_secondary_text_size) * scaleRatio

        findViewById<TextView>(R.id.clock_text_view)?.let { clockView ->
            clockView.setTextSize(0, primaryTextSize)
            val lp = clockView.layoutParams as LinearLayout.LayoutParams
            lp.width = LinearLayout.LayoutParams.WRAP_CONTENT
            lp.height = primaryTextSize.toInt()
            lp.topMargin = if (weatherData != null || calendarData?.isEventVisible == true) {
                textMarginTop
            } else {
                oneLineMarginTop
            }
            lp.bottomMargin = textMarginBottom
            clockView.setPadding(0, textPaddingTop, 0, 0)
            clockView.layoutParams = lp
        }

        findViewById<TextView>(R.id.placeholder_text_view)?.let { ph ->
            ph.setTextSize(0, secondaryTextSize)
            val lp = ph.layoutParams as LinearLayout.LayoutParams
            lp.bottomMargin = infoPadding
            ph.layoutParams = lp
        }

        findViewById<LinearLayout>(R.id.date_container_view)?.let { dc ->
            val lp = dc.layoutParams as LinearLayout.LayoutParams
            lp.bottomMargin = infoPadding
            dc.layoutParams = lp
        }

        findViewById<TextView>(R.id.date_text_view)?.let { dateView ->
            dateView.setTextSize(0, secondaryTextSize)
            val lp = dateView.layoutParams as LinearLayout.LayoutParams
            lp.marginEnd = infoPadding
            dateView.layoutParams = lp
        }

        findViewById<TextView>(R.id.alarm_info)?.setTextSize(0, secondaryTextSize)

        findViewById<ImageView>(R.id.alarm_icon_view)?.let { alarmIcon ->
            val lp = alarmIcon.layoutParams as LinearLayout.LayoutParams
            lp.width = alarmIconSize
            lp.height = alarmIconSize
            lp.marginEnd = infoPadding
            alarmIcon.layoutParams = lp
        }

        findViewById<ImageView>(R.id.weather_icon_view)?.let { weatherIcon ->
            val lp = weatherIcon.layoutParams as LinearLayout.LayoutParams
            lp.width = iconSize
            lp.height = iconSize
            lp.marginEnd = weatherPadding
            weatherIcon.layoutParams = lp
        }

        findViewById<TextView>(R.id.weather_info_text_view)?.setTextSize(0, secondaryTextSize)

        findViewById<TextView>(R.id.calendar_title)?.let { calTitle ->
            calTitle.setTextSize(0, secondaryTextSize)
            val lp = calTitle.layoutParams as LinearLayout.LayoutParams
            lp.bottomMargin = infoPadding
            calTitle.layoutParams = lp
        }

        findViewById<TextView>(R.id.calendar_info)?.setTextSize(0, secondaryTextSize)

        val hPad = getClockPaddingHorizontal().toInt()
        findViewById<LinearLayout>(R.id.container_layout)?.setPadding(hPad, 0, hPad, 0)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (isSnapshotClockView && (parentWidth < 0 || parentHeight < 0)) {
            parentWidth = MeasureSpec.getSize(widthMeasureSpec)
            parentHeight = MeasureSpec.getSize(heightMeasureSpec)
            setMeasuredDimension(parentWidth, parentHeight)
        }
        measureChildren(widthMeasureSpec, heightMeasureSpec)
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    override fun onThemeChanged(isDarkTheme: Boolean) {
        if (this.isDarkTheme == isDarkTheme) return
        this.isDarkTheme = isDarkTheme
        refreshColor()
    }

    override fun onWeatherDataChanged(data: WeatherData?) {
        if (weatherData == data) return
        weatherData = data
        Log.d(clockTag, " onWeatherDataChanged:$data parent:$parent")
        refreshInfo(calendarData, data)
    }

    override fun refreshColor() {
        val doze = isDoze || isScreenOff
        val dm = resources.displayMetrics
        var containerW = minOf(dm.widthPixels, dm.heightPixels)
        if (isSnapshotClockView && parentWidth >= 0) {
            containerW = parentWidth
        } else if (width > 0) {
            containerW = width
        }
        val containerH = (resources.getDimension(R.dimen.old_clock_height) * scaleRatio).toInt()
        findViewById<LinearLayout>(R.id.container_layout)?.let { container ->
            container.layoutParams = container.layoutParams.apply {
                width = containerW
                height = containerH
            }
        }

        val fgColor = if (seedColor != null && !isSnapshotClockView) {
            if (doze && (metadataSelectedColorId == DARK_SEED_COLOR || seedColor == Color.BLACK)) {
                Color.WHITE
            } else {
                seedColor!!
            }
        } else if (isRegionDark != false || doze) {
            Color.WHITE
        } else {
            Color.BLACK
        }

        findViewById<TextView>(R.id.clock_text_view)?.setTextColor(fgColor)
        findViewById<TextView>(R.id.date_text_view)?.setTextColor(fgColor)
        findViewById<TextView>(R.id.placeholder_text_view)?.setTextColor(fgColor)
        findViewById<TextView>(R.id.weather_info_text_view)?.setTextColor(fgColor)
        findViewById<TextView>(R.id.calendar_title)?.setTextColor(fgColor)
        findViewById<TextView>(R.id.calendar_info)?.setTextColor(fgColor)
        findViewById<TextView>(R.id.alarm_info)?.setTextColor(fgColor)
        findViewById<ImageView>(R.id.alarm_icon_view)?.colorFilter =
            PorterDuffColorFilter(fgColor, PorterDuff.Mode.SRC_IN)
        findViewById<ImageView>(R.id.weather_icon_view)?.colorFilter =
            PorterDuffColorFilter(fgColor, PorterDuff.Mode.SRC_IN)
    }

    private fun refreshInfo(calendar: CalendarSimpleData?, weather: WeatherData?) {
        val temp = weather?.temp ?: Int.MIN_VALUE
        val phrase = weather?.phrase ?: ""
        val weatherIcon = WeatherUtils.getWeatherIcon(weather?.iconType ?: 0)
        val hasWeatherObj = weather != null
        val hasValidWeather = temp != Int.MIN_VALUE && phrase.isNotEmpty() && weatherIcon != 0
        val hasCalendar = calendar != null && calendar.isEventVisible

        Log.d(clockTag, "refreshInfo hasCalendar:$hasCalendar hasWeather:$hasWeatherObj")
        if (hasCalendar) {
            findViewById<TextView>(R.id.calendar_title)?.text = calendar?.title
            val location = calendar?.location ?: ""
            var info = CalendarUtils.getCalenderWidgetTime(context, calendar!!)
            if (location.isNotEmpty()) {
                info = "$info $location"
            }
            findViewById<TextView>(R.id.calendar_info)?.text = info
            findViewById<View>(R.id.calendar_info_container_view)?.visibility = View.VISIBLE
            findViewById<View>(R.id.weather_container_view)?.visibility = View.GONE
            findViewById<TextView>(R.id.placeholder_text_view)?.visibility = View.GONE
            findViewById<LinearLayout>(R.id.date_container_view)?.visibility = View.GONE
        } else if (hasWeatherObj) {
            if (hasValidWeather) {
                findViewById<ImageView>(R.id.weather_icon_view)?.setImageResource(weatherIcon)
                findViewById<TextView>(R.id.weather_info_text_view)?.text = "$temp° $phrase"
                findViewById<View>(R.id.weather_container_view)?.visibility = View.VISIBLE
                findViewById<TextView>(R.id.placeholder_text_view)?.visibility = View.GONE
            } else {
                findViewById<View>(R.id.weather_container_view)?.visibility = View.GONE
                findViewById<TextView>(R.id.placeholder_text_view)?.visibility = View.VISIBLE
            }
            findViewById<LinearLayout>(R.id.date_container_view)?.visibility = View.VISIBLE
            findViewById<View>(R.id.calendar_info_container_view)?.visibility = View.GONE
        } else {
            findViewById<TextView>(R.id.placeholder_text_view)?.visibility = View.GONE
            findViewById<LinearLayout>(R.id.date_container_view)?.visibility = View.VISIBLE
            findViewById<View>(R.id.calendar_info_container_view)?.visibility = View.GONE
            findViewById<View>(R.id.weather_container_view)?.visibility = View.GONE
        }

        val ndotSupported = NTFontUtils.isNdotFontSupport()
        findViewById<TextView>(R.id.calendar_title)?.includeFontPadding = false
        findViewById<TextView>(R.id.calendar_info)?.includeFontPadding = ndotSupported
        findViewById<TextView>(R.id.weather_info_text_view)?.includeFontPadding = ndotSupported
        findViewById<TextView>(R.id.placeholder_text_view)?.includeFontPadding = ndotSupported
        findViewById<TextView>(R.id.date_text_view)?.includeFontPadding = ndotSupported
        findViewById<TextView>(R.id.alarm_info)?.includeFontPadding = ndotSupported

        findViewById<TextView>(R.id.clock_text_view)?.typeface = NTFontUtils.getNdot57()
        val textTypeface = NTFontUtils.getTextTypeface()
        findViewById<TextView>(R.id.calendar_title)?.typeface = textTypeface
        findViewById<TextView>(R.id.calendar_info)?.typeface = textTypeface
        findViewById<TextView>(R.id.weather_info_text_view)?.typeface = textTypeface
        findViewById<TextView>(R.id.placeholder_text_view)?.typeface = textTypeface
        findViewById<TextView>(R.id.date_text_view)?.typeface = textTypeface
        findViewById<TextView>(R.id.alarm_info)?.typeface = textTypeface

        refreshColor()
        refreshUI()
    }

    override fun refreshFormat(use24HourFormat: Boolean, newLocale: Locale) {
        super.refreshFormat(use24HourFormat, newLocale)
        updateDateInfo()
        Log.d(clockTag, "refreshFormat: $lastText")
    }

    override fun onDateChanged() {
        super.onDateChanged()
        updateDateInfo()
        Log.d(clockTag, "onDateChanged: $lastText")
    }

    override fun onTimeZoneChanged(timeZone: TimeZone) {
        super.onTimeZoneChanged(timeZone)
        updateDateInfo()
    }

    override fun getClockHeight(): Int {
        return (resources.getDimension(R.dimen.old_clock_height) * scaleRatio).toInt()
    }

    override fun onAlarmDataChanged(data: AlarmData) {
        super.onAlarmDataChanged(data)
        val within = withinNHoursLocked(data, ALARM_VISIBILITY_HOURS)
        Log.d(clockTag, " onAlarmDataChanged:$data withinNHoursLocked:$within parent:$parent")
        nextAlarm = if (within) {
            val pattern = if (android.text.format.DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm"
            android.text.format.DateFormat.format(pattern, data.nextAlarmMillis!!).toString()
        } else {
            ""
        }
        val visibility = if (TextUtils.isEmpty(nextAlarm)) View.GONE else View.VISIBLE
        findViewById<ImageView>(R.id.alarm_icon_view)?.visibility = visibility
        findViewById<TextView>(R.id.alarm_info)?.let { alarmView ->
            alarmView.visibility = visibility
            alarmView.text = nextAlarm
        }
        refreshInfo(calendarData, weatherData)
    }

    private fun withinNHoursLocked(data: AlarmData?, hours: Int): Boolean {
        val nextMillis = data?.nextAlarmMillis ?: return false
        val limit = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(hours.toLong())
        return nextMillis <= limit
    }

    override fun setCustomizeSnapshotRatio() {
        snapshotRatio = SystemProperties.getInt("customization.old_quick_look", 470) / 1000.0f
        scaleRatio *= snapshotRatio
        refreshUI()
    }
}
