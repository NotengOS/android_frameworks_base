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
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.android.systemui.customization.R
import com.nothing.quicklook.calendar.CalendarSimpleData
import com.nothing.quicklook.calendar.CalendarUtils
import com.nothing.quicklook.weather.WeatherData
import com.nothing.quicklook.weather.WeatherUtils

class QuickLookClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : NTClockView(context, attrs, defStyleAttr, defStyleRes) {

    override val clockTag: String = "QuickLookClockView"

    private var calendarData: CalendarSimpleData? = null
    private var isDarkTheme: Boolean? = null
    private var weatherData: WeatherData? = null

    override fun drawClock(canvas: Canvas) {
        val time = timeStr
        if (time.isNotEmpty()) {
            findViewById<TextView>(R.id.clock_text_view)?.text = time
        }
    }

    override fun onCalendarDataChanged(data: CalendarSimpleData?) {
        if (calendarData == data) return
        calendarData = data
        refreshInfo(data, weatherData)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val child = getChildAt(0) ?: return
        val left = (width - child.measuredWidth) / 2
        val top = (height - child.measuredHeight) / 2
        child.layout(left, top, left + child.measuredWidth, top + child.measuredHeight)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        measureChildren(widthMeasureSpec, heightMeasureSpec)
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)

        val textPadding = (resources.getDimension(R.dimen.clock_text_padding) * scaleRatio).toInt()
        val iconSize = (resources.getDimension(R.dimen.clock_icon_primary_size) * scaleRatio).toInt()
        val primaryTextSize = resources.getDimension(R.dimen.clock_text_primary_size) * scaleRatio
        val secondaryTextSize = resources.getDimension(R.dimen.clock_text_secondary_size) * scaleRatio

        findViewById<FrameLayout>(R.id.info_container_view)?.let { info ->
            val lp = info.layoutParams
            info.setPadding(textPadding, textPadding, textPadding, textPadding)
            info.layoutParams = lp
            info.layoutDirection =
                if (info.resources.configuration.layoutDirection != View.LAYOUT_DIRECTION_RTL) {
                    View.LAYOUT_DIRECTION_LTR
                } else {
                    View.LAYOUT_DIRECTION_RTL
                }
        }

        findViewById<ImageView>(R.id.weather_icon_view)?.let { icon ->
            icon.layoutParams = icon.layoutParams.apply {
                width = iconSize
                height = iconSize
            }
        }

        findViewById<TextView>(R.id.clock_text_view)?.setTextSize(0, primaryTextSize)
        findViewById<TextView>(R.id.weather_placeholder_text_view)?.setTextSize(0, primaryTextSize)
        findViewById<TextView>(R.id.info_placeholder_text_view)?.setTextSize(0, primaryTextSize)
        findViewById<TextView>(R.id.info_top_text_view)?.setTextSize(0, secondaryTextSize)
        findViewById<TextView>(R.id.info_bottom_text_view)?.setTextSize(0, secondaryTextSize)
    }

    override fun onThemeChanged(isDarkTheme: Boolean) {
        if (this.isDarkTheme == isDarkTheme) return
        this.isDarkTheme = isDarkTheme
        refreshColor()
    }

    override fun onWeatherDataChanged(data: WeatherData?) {
        if (weatherData == data) return
        weatherData = data
        val weatherIcon = WeatherUtils.getWeatherIcon(data?.iconType ?: 0)
        findViewById<ImageView>(R.id.weather_icon_view)?.setImageResource(weatherIcon)
        findViewById<TextView>(R.id.weather_placeholder_text_view)?.visibility =
            if (weatherIcon != 0) View.GONE else View.VISIBLE
        refreshInfo(calendarData, data)
    }

    override fun refreshColor() {
        val doze = isDoze || isScreenOff
        val darkTheme = isDarkTheme ?: true
        val highlightColor = ContextCompat.getColor(context, R.color.clock_highlight_color)
        val lightNeutral = ContextCompat.getColor(context, android.R.color.system_neutral1_50)
        val darkNeutral = ContextCompat.getColor(context, android.R.color.system_neutral1_900)
        val bgRes = if (doze) R.drawable.quick_look_bg_light else R.drawable.quick_look_bg

        val eventStatus = calendarData?.eventStatus
        val hasActiveEvent = eventStatus == 1 || eventStatus == 2

        val bgColor = when {
            hasActiveEvent -> highlightColor
            doze -> Color.WHITE
            darkTheme -> darkNeutral
            else -> lightNeutral
        }

        val dm = resources.displayMetrics
        val minSide = minOf(dm.widthPixels, dm.heightPixels)
        val containerW = (minSide - (getClockPaddingHorizontal() * 2.0f)).toInt()
        val containerH = (containerW * 104) / 354

        findViewById<LinearLayout>(R.id.container_layout)?.let { container ->
            val bg = ContextCompat.getDrawable(container.context, bgRes)?.apply {
                colorFilter = PorterDuffColorFilter(bgColor, PorterDuff.Mode.SRC_IN)
            }
            container.background = bg
            container.layoutParams = container.layoutParams.apply {
                width = containerW
                height = containerH
            }
        }

        val fgColor = when {
            hasActiveEvent -> if (doze) highlightColor else darkNeutral
            doze -> Color.WHITE
            darkTheme -> lightNeutral
            else -> darkNeutral
        }

        findViewById<TextView>(R.id.clock_text_view)?.setTextColor(fgColor)
        findViewById<TextView>(R.id.info_top_text_view)?.setTextColor(fgColor)
        findViewById<TextView>(R.id.info_bottom_text_view)?.setTextColor(fgColor)
        findViewById<TextView>(R.id.info_placeholder_text_view)?.setTextColor(fgColor)
        findViewById<TextView>(R.id.weather_placeholder_text_view)?.setTextColor(fgColor)
        findViewById<ImageView>(R.id.weather_icon_view)?.colorFilter =
            PorterDuffColorFilter(fgColor, PorterDuff.Mode.SRC_IN)
    }

    private fun refreshInfo(calendar: CalendarSimpleData?, weather: WeatherData?) {
        val temp = weather?.temp ?: Int.MIN_VALUE
        var bottom = weather?.phrase ?: ""
        var top = ""
        if (calendar != null && calendar.isEventVisible) {
            top = calendar.title ?: ""
            bottom = CalendarUtils.getCalendarDescription(context, calendar)
        } else if (temp != Int.MIN_VALUE) {
            top = "$temp°"
        }

        findViewById<TextView>(R.id.info_top_text_view)?.text = top
        findViewById<TextView>(R.id.info_bottom_text_view)?.text = bottom
        findViewById<TextView>(R.id.info_placeholder_text_view)?.visibility =
            if ((calendar == null || !calendar.isEventVisible) && temp == Int.MIN_VALUE) {
                View.VISIBLE
            } else {
                View.GONE
            }
        refreshColor()
    }

    override fun refreshTime() {
        super.refreshTime()
        refreshInfo(calendarData, weatherData)
    }
}
