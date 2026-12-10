/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.systemui.shared.clocks.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.os.SystemProperties
import android.os.Trace
import android.text.TextUtils
import android.util.AttributeSet
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.android.systemui.customization.R
import com.nothing.quicklook.calendar.CalendarSimpleData
import com.nothing.quicklook.calendar.CalendarUtils
import com.nothing.quicklook.weather.WeatherData
import com.nothing.quicklook.weather.WeatherUtils

class GeneralClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : NTClockView(context, attrs, defStyleAttr, defStyleRes) {

    override val clockTag: String = "GeneralClockView"

    private var calendarData: CalendarSimpleData? = null
    private var customWindowWidth: Int = 0
    private var inited: Boolean = false
    private var num0: Bitmap? = null
    private var num0Light: Bitmap? = null
    private var num1: Bitmap? = null
    private var num1Light: Bitmap? = null
    private var num2: Bitmap? = null
    private var num2Light: Bitmap? = null
    private var num3: Bitmap? = null
    private var num3Light: Bitmap? = null
    private var num4: Bitmap? = null
    private var num4Light: Bitmap? = null
    private var num5: Bitmap? = null
    private var num5Light: Bitmap? = null
    private var num6: Bitmap? = null
    private var num6Light: Bitmap? = null
    private var num7: Bitmap? = null
    private var num7Light: Bitmap? = null
    private var num8: Bitmap? = null
    private var num8Light: Bitmap? = null
    private var num9: Bitmap? = null
    private var num9Light: Bitmap? = null
    private val paint = Paint()
    private var rasterizedScale: Float = 0f
    private var weatherData: WeatherData? = null

    private fun initResource() {
        if (inited && rasterizedScale == scaleRatio) return
        inited = true
        rasterizedScale = scaleRatio
        Log.d(clockTag, "initResource")
        Trace.beginSection("$clockTag#initResource")
        updateLayout()
        num0 = getDrawableBitmap(R.drawable.intervar_0)
        num0Light = getDrawableBitmap(R.drawable.intervar_0_light)
        num1 = getDrawableBitmap(R.drawable.intervar_1)
        num1Light = getDrawableBitmap(R.drawable.intervar_1_light)
        num2 = getDrawableBitmap(R.drawable.intervar_2)
        num2Light = getDrawableBitmap(R.drawable.intervar_2_light)
        num3 = getDrawableBitmap(R.drawable.intervar_3)
        num3Light = getDrawableBitmap(R.drawable.intervar_3_light)
        num4 = getDrawableBitmap(R.drawable.intervar_4)
        num4Light = getDrawableBitmap(R.drawable.intervar_4_light)
        num5 = getDrawableBitmap(R.drawable.intervar_5)
        num5Light = getDrawableBitmap(R.drawable.intervar_5_light)
        num6 = getDrawableBitmap(R.drawable.intervar_6)
        num6Light = getDrawableBitmap(R.drawable.intervar_6_light)
        num7 = getDrawableBitmap(R.drawable.intervar_7)
        num7Light = getDrawableBitmap(R.drawable.intervar_7_light)
        num8 = getDrawableBitmap(R.drawable.intervar_8)
        num8Light = getDrawableBitmap(R.drawable.intervar_8_light)
        num9 = getDrawableBitmap(R.drawable.intervar_9)
        num9Light = getDrawableBitmap(R.drawable.intervar_9_light)
        Trace.endSection()
    }

    private fun getDrawableBitmap(id: Int): Bitmap? {
        val drawable = ContextCompat.getDrawable(context, id)
        if (drawable == null || drawable.intrinsicWidth <= 0 || drawable.intrinsicHeight <= 0) {
            Log.w(clockTag, "null or invalid drawable for id=$id, width: ${drawable?.intrinsicWidth}")
            return null
        }
        return drawable.toBitmap(
            (drawable.intrinsicWidth * scaleRatio).toInt().coerceAtLeast(1),
            (drawable.intrinsicHeight * scaleRatio).toInt().coerceAtLeast(1),
            Bitmap.Config.ALPHA_8,
        )
    }

    override fun drawClock(canvas: Canvas) {
        initResource()
        val time = timeStr
        if (time.isEmpty() || !TextUtils.isDigitsOnly(time)) return

        val hasEventTitle = calendarData?.let { it.isEventVisible && !it.title.isNullOrEmpty() } == true
        val topPadding = resources.getDimension(R.dimen.clock_padding_top) * scaleRatio
        var startX = getClockPaddingHorizontal()
        val clockPadding = scaleRatio * resources.getDimension(R.dimen.clock_padding)
        val dotSize = scaleRatio * resources.getDimension(R.dimen.dot_small_size)
        val dotMargin = scaleRatio * resources.getDimension(R.dimen.dot_margin)

        paint.color = resolveForegroundColor()

        var totalWidth = 0f
        for (i in time.indices) {
            val bmp = getNumBitmap(time[i], hasEventTitle) ?: continue
            totalWidth += bmp.width
            if (time.length - i == 3) totalWidth += 2.0f * clockPadding
        }
        if (totalWidth == 0f) return
        if (totalWidth > width) totalWidth = width.toFloat()

        if (resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
            startX = (width - startX) - totalWidth
        }

        for (i in time.indices) {
            val bmp = getNumBitmap(time[i], hasEventTitle) ?: continue
            canvas.drawBitmap(bmp, startX, topPadding, paint)
            startX += bmp.width
            if (time.length - i == 3) {
                val centerX = startX + clockPadding
                val radius = dotSize / 2.0f
                val topDotY = topPadding + (((bmp.height / 2.0f) - (dotMargin / 2.0f)) - radius)
                canvas.drawOval(centerX - radius, topDotY - radius, centerX + radius, topDotY + radius, paint)
                val bottomDotY = topDotY + dotMargin + dotSize
                canvas.drawOval(centerX - radius, bottomDotY - radius, centerX + radius, bottomDotY + radius, paint)
                startX = centerX + clockPadding
            }
        }
    }

    private fun resolveForegroundColor(): Int {
        val sc = seedColor
        if (sc != null && !isSnapshotClockView) {
            return if ((isDoze || isScreenOff) &&
                (metadataSelectedColorId == DARK_SEED_COLOR || sc == Color.BLACK)
            ) {
                Color.WHITE
            } else {
                sc
            }
        }
        return if (isRegionDark != false || isDoze || isScreenOff) Color.WHITE else Color.BLACK
    }

    private fun getNumBitmap(num: Char, isLight: Boolean): Bitmap? = when (num) {
        '0' -> if (isLight) num0Light else num0
        '1' -> if (isLight) num1Light else num1
        '2' -> if (isLight) num2Light else num2
        '3' -> if (isLight) num3Light else num3
        '4' -> if (isLight) num4Light else num4
        '5' -> if (isLight) num5Light else num5
        '6' -> if (isLight) num6Light else num6
        '7' -> if (isLight) num7Light else num7
        '8' -> if (isLight) num8Light else num8
        '9' -> if (isLight) num9Light else num9
        else -> null
    }

    override fun onCalendarDataChanged(data: CalendarSimpleData?) {
        if (calendarData == data) return
        calendarData = data
        refreshInfo(data, weatherData)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val child = getChildAt(0) ?: return
        var left = getClockPaddingHorizontal().toInt()
        if (child.resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
            left = (width - left) - child.measuredWidth
        }
        val top = (height - child.measuredHeight) / 2
        child.layout(left, top, left + child.measuredWidth, top + child.measuredHeight)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (isSnapshotClockView) {
            val w = MeasureSpec.getSize(widthMeasureSpec)
            val h = MeasureSpec.getSize(heightMeasureSpec)
            setWindowWidth(w)
            setMeasuredDimension(w, h)
            updateLayout()
        }
        measureChildren(widthMeasureSpec, heightMeasureSpec)
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        findViewById<RelativeLayout>(R.id.container_layout)?.let {
            it.layoutDirection =
                if (resources.configuration.layoutDirection != View.LAYOUT_DIRECTION_RTL) {
                    View.LAYOUT_DIRECTION_LTR
                } else {
                    View.LAYOUT_DIRECTION_RTL
                }
        }
    }

    private fun updateLayout() {
        val secondaryPadding = (resources.getDimension(R.dimen.clock_content_secondary_padding) * scaleRatio).toInt()
        val iconSize = (resources.getDimension(R.dimen.clock_icon_secondary_size) * scaleRatio).toInt()
        val primaryTextSize = resources.getDimension(R.dimen.clock_text_primary_size) * scaleRatio
        val secondaryTextSize = resources.getDimension(R.dimen.clock_text_secondary_size) * scaleRatio
        val containerHeight = (resources.getDimension(R.dimen.clock_height) * scaleRatio).toInt()

        findViewById<RelativeLayout>(R.id.container_layout)?.let { container ->
            container.setPadding(
                0,
                (container.resources.getDimension(R.dimen.clock_padding_top) * scaleRatio).toInt(),
                0,
                (container.resources.getDimension(R.dimen.clock_padding_bottom) * scaleRatio).toInt(),
            )
            container.layoutParams = container.layoutParams.apply { height = containerHeight }
        }

        findViewById<ImageView>(R.id.weather_icon_view)?.let { icon ->
            val lp = icon.layoutParams as LinearLayout.LayoutParams
            lp.width = iconSize
            lp.height = iconSize
            lp.marginStart = secondaryPadding
            lp.marginEnd = secondaryPadding
            icon.layoutParams = lp
        }

        findViewById<TextView>(R.id.info_top_text_view)?.let { topText ->
            topText.setTextSize(0, secondaryTextSize)
            val contentMargin = (topText.resources.getDimension(R.dimen.clock_content_margin) * scaleRatio).toInt()
            val lp = topText.layoutParams as RelativeLayout.LayoutParams
            lp.setMargins(0, 0, 0, contentMargin)
            topText.layoutParams = lp
        }

        findViewById<TextView>(R.id.info_placeholder_text_view)?.setTextSize(0, primaryTextSize)
    }

    override fun onWeatherDataChanged(data: WeatherData?) {
        if (weatherData == data) return
        weatherData = data
        refreshInfo(calendarData, data)
    }

    override fun refreshColor() {
        super.refreshColor()
        val color = resolveForegroundColor()
        findViewById<TextView>(R.id.info_front_text_view)?.setTextColor(color)
        findViewById<TextView>(R.id.info_rear_text_view)?.setTextColor(color)
        findViewById<TextView>(R.id.info_top_text_view)?.setTextColor(color)
        findViewById<TextView>(R.id.info_placeholder_text_view)?.setTextColor(color)
        findViewById<ImageView>(R.id.weather_icon_view)?.colorFilter =
            PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN)
    }

    private fun refreshInfo(calendar: CalendarSimpleData?, weather: WeatherData?) {
        val temp = weather?.temp ?: Int.MIN_VALUE
        var rearText = weather?.phrase ?: ""
        val hasEvent = calendar != null && calendar.isEventVisible
        val frontText = when {
            hasEvent -> CalendarUtils.getCalendarDescription(context, calendar!!)
            temp == Int.MIN_VALUE -> ""
            else -> "$temp°"
        }
        if (hasEvent) {
            rearText = calendar?.location ?: ""
        }
        val title = if (hasEvent) calendar?.title ?: "" else ""
        val isEmpty = frontText.isEmpty() && rearText.isEmpty() && title.isEmpty()

        val majorSize = resources.getDimension(R.dimen.clock_text_major_size) * scaleRatio
        val secondarySize = resources.getDimension(R.dimen.clock_text_secondary_size) * scaleRatio

        findViewById<ViewGroup>(R.id.info_bottom_container_layout)?.visibility =
            if (isEmpty) View.GONE else View.VISIBLE
        findViewById<TextView>(R.id.info_placeholder_text_view)?.visibility =
            if (isEmpty) View.VISIBLE else View.GONE

        findViewById<ImageView>(R.id.weather_icon_view)?.let { icon ->
            icon.visibility = if (!hasEvent && !isEmpty) View.VISIBLE else View.GONE
            icon.setImageResource(WeatherUtils.getWeatherIcon(weather?.iconType ?: 0))
        }

        findViewById<TextView>(R.id.info_front_text_view)?.let { frontView ->
            frontView.text = frontText
            frontView.setTextSize(0, if (title.isEmpty()) majorSize else secondarySize)
        }

        findViewById<TextView>(R.id.info_rear_text_view)?.let { rearView ->
            rearView.fontFeatureSettings = "'ss03' on, 'ss05' on"
            rearView.text = rearText
            rearView.setTextSize(0, if (title.isEmpty()) majorSize else secondarySize)
            val primaryPadding =
                (rearView.resources.getDimension(R.dimen.clock_content_primary_padding) * scaleRatio).toInt()
            val lp = rearView.layoutParams as LinearLayout.LayoutParams
            lp.marginStart = if (hasEvent) primaryPadding else 0
            rearView.layoutParams = lp
        }

        findViewById<TextView>(R.id.info_top_text_view)?.text = title
        refreshColor()
    }

    override fun refreshTime() {
        super.refreshTime()
        refreshInfo(calendarData, weatherData)
    }

    override fun setWindowWidth(width: Int) {
        customWindowWidth = width
        refreshInfo(calendarData, weatherData)
    }

    override fun reInitDrawable() {
        inited = false
        initResource()
    }

    override fun setCustomizeSnapshotRatio() {
        snapshotRatio = SystemProperties.getInt("customization.general_clock", 480) / 1000.0f
        scaleRatio *= snapshotRatio
        updateLayout()
    }
}
