/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.systemui.shared.clocks.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.icu.util.TimeZone
import android.text.TextPaint
import android.text.format.DateFormat
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.android.systemui.customization.R
import com.nothing.quicklook.calendar.CalendarSimpleData
import com.nothing.quicklook.weather.WeatherData
import java.text.SimpleDateFormat
import java.util.Locale

class MicrographicsClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : NTClockView(context, attrs, defStyleAttr, defStyleRes) {

    override val clockTag: String = "MicrographicsClockView"

    private enum class ClockState {
        MINIMAL,
        RICH,
    }

    private var appliedWeatherDescResId: Int? = null
    private var calendarData: CalendarSimpleData? = null
    private val countBracket = BracketDrawable()
    private var currentLocale: Locale = Locale.getDefault()
    private val datePill = KnockoutPillDrawable()
    private var meetingSplit: Int = -1
    private var reportedClockHeight: Int = -1
    private var state: ClockState = ClockState.MINIMAL
    private var use24HourFormat: Boolean = true
    private var weatherData: WeatherData? = null
    private var weatherDescResId: Int? = null

    private lateinit var root: LinearLayout
    private lateinit var simpleContainer: LinearLayout
    private lateinit var simpleWeekdayText: TextView
    private lateinit var simpleDateText: TextView
    private lateinit var simpleMonthText: TextView
    private lateinit var simpleTimeText: TextView
    private lateinit var simpleIndicator: ImageView
    private lateinit var richContainer: LinearLayout
    private lateinit var row1Weekday: TextView
    private lateinit var row1DatePill: FrameLayout
    private lateinit var row1DateText: TextView
    private lateinit var row1Month: ImageView
    private lateinit var row1Time: TextView
    private lateinit var row1Indicator: ImageView
    private lateinit var row2: LinearLayout
    private lateinit var row2Thermo: FrameLayout
    private lateinit var thermoTrack: ImageView
    private lateinit var row2Pointer: FrameLayout
    private lateinit var thermoPointer: ImageView
    private lateinit var row2Temp: TextView
    private lateinit var row2Unit: ImageView
    private lateinit var row2WeatherIcon: ImageView
    private lateinit var row2WeatherDesc: ImageView
    private lateinit var row3: LinearLayout
    private lateinit var row3Avatar: ImageView
    private lateinit var row3Title: TextView
    private lateinit var row3Arrow: ImageView
    private lateinit var row4: LinearLayout
    private lateinit var row4Label: TextView
    private lateinit var row4Hands: ImageView
    private lateinit var row4CountPill: FrameLayout
    private lateinit var row4CountFrameBox: FrameLayout
    private lateinit var row4CountFrame: ImageView
    private lateinit var row4CountLine: View
    private lateinit var row4CountText: TextView
    private lateinit var row4Ago: TextView

    override fun drawClock(canvas: Canvas) {}

    override fun onFinishInflate() {
        super.onFinishInflate()
        bindViews()
        applyTypefaces()
        datePill.cornerRadius = resources.getDimension(R.dimen.micrographics_pill_corner_radius)
        row1DatePill.background = datePill
        row1DateText.visibility = View.GONE
        refreshColor()
    }

    private fun bindViews() {
        root = findViewById(R.id.micrographics_root)
        simpleContainer = findViewById(R.id.micrographics_simple_container)
        simpleWeekdayText = findViewById(R.id.micrographics_simple_weekday)
        simpleDateText = findViewById(R.id.micrographics_simple_date)
        simpleMonthText = findViewById(R.id.micrographics_simple_month)
        simpleTimeText = findViewById(R.id.micrographics_simple_time)
        simpleIndicator = findViewById(R.id.micrographics_simple_indicator)
        richContainer = findViewById(R.id.micrographics_rich_container)
        row1Weekday = findViewById(R.id.micrographics_row1_weekday)
        row1DatePill = findViewById(R.id.micrographics_row1_date_pill)
        row1DateText = findViewById(R.id.micrographics_row1_date_text)
        row1Month = findViewById(R.id.micrographics_row1_month)
        row1Time = findViewById(R.id.micrographics_row1_time)
        row1Indicator = findViewById(R.id.micrographics_row1_indicator)
        row2 = findViewById(R.id.micrographics_row2)
        row2Thermo = findViewById(R.id.micrographics_row2_thermo)
        thermoTrack = findViewById(R.id.micrographics_thermo_track)
        row2Pointer = findViewById(R.id.micrographics_row2_pointer)
        thermoPointer = findViewById(R.id.micrographics_thermo_pointer)
        row2Temp = findViewById(R.id.micrographics_row2_temp)
        row2Unit = findViewById(R.id.micrographics_row2_unit)
        row2WeatherIcon = findViewById(R.id.micrographics_row2_weather_icon)
        row2WeatherDesc = findViewById(R.id.micrographics_row2_weather_desc)
        row3 = findViewById(R.id.micrographics_row3)
        row3Avatar = findViewById(R.id.micrographics_row3_avatar)
        row3Title = findViewById(R.id.micrographics_row3_title)
        row3Arrow = findViewById(R.id.micrographics_row3_arrow)
        row4 = findViewById(R.id.micrographics_row4)
        row4Label = findViewById(R.id.micrographics_row4_label)
        row4Hands = findViewById(R.id.micrographics_row4_hands)
        row4CountPill = findViewById(R.id.micrographics_row4_count_pill)
        row4CountFrameBox = findViewById(R.id.micrographics_row4_count_frame_box)
        row4CountFrame = findViewById(R.id.micrographics_row4_count_frame)
        row4CountLine = findViewById(R.id.micrographics_row4_count_line)
        row4CountText = findViewById(R.id.micrographics_row4_count_text)
        row4Ago = findViewById(R.id.micrographics_row4_ago)
    }

    private fun applyTypefaces() {
        listOf(
            simpleWeekdayText,
            simpleDateText,
            simpleMonthText,
            simpleTimeText,
            row1Weekday,
            row1Time,
            row2Temp,
            row3Title,
            row4Label,
            row4Ago,
            row4CountText,
        ).forEach { it.typeface = GEIST_MONO_300 }
        datePill.setTypeface(GEIST_MONO_500)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val child = getChildAt(0) ?: return
        child.layout(0, 0, child.measuredWidth, child.measuredHeight)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        applyScaledSizes()
        measureChildren(widthMeasureSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
        val h = getClockHeight()
        setMeasuredDimension(getDefaultSize(suggestedMinimumWidth, widthMeasureSpec), h)
        if (h != reportedClockHeight) {
            reportedClockHeight = h
            post { onClockHeightChangedCallback?.invoke() }
        }
    }

    override fun getClockHeight(): Int {
        val child = getChildAt(0) ?: return super.getClockHeight()
        if (child.measuredHeight <= 0) {
            applyScaledSizes()
            val unspec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
            child.measure(unspec, unspec)
        }
        return if (child.measuredHeight > 0) child.measuredHeight else super.getClockHeight()
    }

    private fun px(dimenId: Int): Float = resources.getDimension(dimenId) * scaleRatio

    private fun applyScaledSizes() {
        simpleWeekdayText.setTextSize(0, px(R.dimen.micrographics_simple_date_text_size))
        simpleDateText.setTextSize(0, px(R.dimen.micrographics_simple_date_text_size))
        simpleMonthText.setTextSize(0, px(R.dimen.micrographics_simple_date_text_size))
        simpleTimeText.setTextSize(0, px(R.dimen.micrographics_simple_time_text_size))
        row1Weekday.setTextSize(0, px(R.dimen.micrographics_row1_weekday_text_size))
        datePill.setTextSize(px(R.dimen.micrographics_row1_date_text_size))
        row1Time.setTextSize(0, px(R.dimen.micrographics_row1_time_text_size))
        row2Temp.setTextSize(0, px(R.dimen.micrographics_row2_temp_text_size))
        row3Title.setTextSize(0, px(R.dimen.micrographics_info_row_text_size))
        row4Label.setTextSize(0, px(R.dimen.micrographics_info_row_text_size))
        row4Ago.setTextSize(0, px(R.dimen.micrographics_info_row_text_size))
        row4CountText.setTextSize(0, px(R.dimen.micrographics_count_pill_text_size))

        applyRow1MonthSize()
        applyRow1IndicatorSize()

        setViewHeight(row2Thermo, px(R.dimen.micrographics_thermo_height))
        setViewHeight(row2Pointer, px(R.dimen.micrographics_thermo_height))
        setViewHeight(thermoPointer, px(R.dimen.micrographics_thermo_pointer_height))
        setViewHeight(row2Unit, px(R.dimen.micrographics_row2_unit_height))
        setViewHeight(row2WeatherIcon, px(R.dimen.micrographics_row2_weather_icon_height))
        applyWeatherDescSize()
        setViewHeight(row3Avatar, px(R.dimen.micrographics_row3_avatar_height))
        setViewHeight(row3Arrow, px(R.dimen.micrographics_row3_arrow_height))
        setViewHeight(row4Hands, px(R.dimen.micrographics_icon_height))

        val pillScaledText = px(R.dimen.micrographics_count_pill_text_size) *
            resources.getFloat(R.dimen.micrographics_count_pill_scale)
        val frameW = countFrameWidth(::px)
        val frameH = px(R.dimen.micrographics_count_frame_height)
        setViewSize(row4CountPill, frameW, maxOf(frameH, pillScaledText))
        applyCountFrameSize(frameW, frameH)

        val paint: TextPaint = row4CountText.paint
        val countText = row4CountText.text?.toString() ?: ""
        val textW = paint.measureText(countText)
        val offset = (px(R.dimen.micrographics_count_text_offset_x) * 2.0f) +
            px(R.dimen.micrographics_count_frame_text_padding)
        row4CountText.translationX = offset - ((frameW - textW) / 2.0f)
        row4CountText.translationY = px(R.dimen.micrographics_count_text_offset_y)
        datePill.offsetY = px(R.dimen.micrographics_date_text_offset_y)
        thermoPointer.translationX = px(R.dimen.micrographics_thermo_pointer_offset_x)

        applyScaledSpacing(::px)
        clearLeadingMargin(row3)
        clearLeadingMargin(row4)
    }

    private fun horizontalPaddingDimen(): Int {
        if (isSnapshotClockView) return R.dimen.micrographics_clock_padding_horizontal_snapshot
        return if (isPreviewClockView) {
            R.dimen.micrographics_clock_padding_horizontal_preview
        } else {
            R.dimen.micrographics_clock_padding_horizontal
        }
    }

    private fun applyScaledSpacing(px: (Int) -> Float) {
        val rowGap = px(R.dimen.micrographics_row_gap).toInt()
        val tokenGap = px(R.dimen.micrographics_token_gap).toInt()
        setContentPadding(
            root,
            px(horizontalPaddingDimen()).toInt(),
            resources.getDimensionPixelSize(R.dimen.micrographics_bottom_gap),
        )
        setMarginStart(simpleDateText, px(R.dimen.micrographics_simple_weekday_gap).toInt())
        setMarginStart(simpleMonthText, px(R.dimen.micrographics_simple_day_month_gap).toInt())
        setMarginTop(simpleTimeText, px(R.dimen.micrographics_simple_row_gap).toInt())
        setMarginStart(row1DatePill, px(R.dimen.micrographics_row1_pill_gap).toInt())
        setMarginStart(row1Month, px(R.dimen.micrographics_row1_date_month_gap).toInt())
        setMarginStart(row1Time, px(R.dimen.micrographics_row1_month_time_gap).toInt())
        val indicatorGap = px(R.dimen.micrographics_row1_time_indicator_gap).toInt()
        setMarginStart(row1Indicator, indicatorGap)
        setMarginStart(simpleIndicator, indicatorGap)
        setViewSize(
            row1DatePill,
            px(R.dimen.micrographics_date_pill_width),
            px(R.dimen.micrographics_date_pill_height),
        )
        val pillHPad = px(R.dimen.micrographics_pill_padding_horizontal).toInt()
        row1DatePill.setPaddingRelative(pillHPad, 0, pillHPad, 0)
        setMarginTop(row2, rowGap)
        setMarginStart(row2, px(R.dimen.micrographics_row2_offset_x).toInt())
        setMarginStart(row2Pointer, px(R.dimen.micrographics_thermo_pointer_gap).toInt())
        setMarginStart(row2Temp, tokenGap)
        setMarginStart(row2Unit, px(R.dimen.micrographics_row2_temp_unit_gap).toInt())
        setMarginStart(row2WeatherIcon, px(R.dimen.micrographics_row2_unit_icon_gap).toInt())
        setMarginStart(row2WeatherDesc, tokenGap)
        setMarginTop(row3, rowGap)
        setMarginStart(row3Title, px(R.dimen.micrographics_row3_avatar_title_gap).toInt())
        setMarginStart(row3Arrow, px(R.dimen.micrographics_row3_title_arrow_gap).toInt())
        setMarginTop(row4, rowGap)
        setMarginStart(row4Label, tokenGap)
        setMarginStart(row4Hands, tokenGap)
        setMarginStart(row4CountPill, tokenGap)
        setMarginStart(row4Ago, tokenGap)
    }

    private fun setContentPadding(view: View, horizontal: Int, bottom: Int) {
        if (view.paddingStart == horizontal && view.paddingEnd == horizontal && view.paddingBottom == bottom) {
            return
        }
        view.setPaddingRelative(horizontal, 0, horizontal, bottom)
    }

    private fun setMarginStart(view: View, start: Int) {
        val lp = view.layoutParams as? ViewGroup.MarginLayoutParams ?: return
        if (lp.marginStart == start) return
        lp.marginStart = start
        view.layoutParams = lp
    }

    private fun setMarginTop(view: View, top: Int) {
        val lp = view.layoutParams as? ViewGroup.MarginLayoutParams ?: return
        if (lp.topMargin == top) return
        lp.topMargin = top
        view.layoutParams = lp
    }

    private fun applyRow1MonthSize() {
        val h = resources.getDimension(R.dimen.micrographics_row1_month_height) * scaleRatio
        val d = row1Month.drawable
        val w = if (d != null && d.intrinsicWidth > 0 && d.intrinsicHeight > 0) {
            (d.intrinsicWidth * h) / d.intrinsicHeight
        } else {
            scaleRatio * resources.getDimension(R.dimen.micrographics_row1_month_width)
        }
        setViewSize(row1Month, w, h)
    }

    private fun applyRow1IndicatorSize() {
        val w = resources.getDimension(R.dimen.micrographics_row1_indicator_width) * scaleRatio
        val h = resources.getDimension(R.dimen.micrographics_row1_indicator_height) * scaleRatio
        setViewSize(row1Indicator, w, h)
        setViewSize(simpleIndicator, w, h)
    }

    private fun applyWeatherDescSize() {
        val d = row2WeatherDesc.drawable ?: return
        if (d.intrinsicWidth <= 0 || d.intrinsicHeight <= 0) return
        val h = resources.getDimension(R.dimen.micrographics_row2_desc_height) * scaleRatio
        val extraW = resources.getDimension(R.dimen.micrographics_row2_desc_extra_width) * scaleRatio
        setViewSize(row2WeatherDesc, ((d.intrinsicWidth * h) / d.intrinsicHeight) + extraW, h)
    }

    private fun countFrameWidth(px: (Int) -> Float): Float {
        val text = row4CountText.text?.toString() ?: ""
        if (text.isEmpty()) return 0.0f
        val offset = kotlin.math.abs(px(R.dimen.micrographics_count_text_offset_x)) * 2.0f
        return offset + row4CountText.paint.measureText(text) +
            (px(R.dimen.micrographics_count_frame_text_padding) * 2.0f)
    }

    private fun applyCountFrameSize(widthPx: Float, heightPx: Float) {
        setViewSize(row4CountFrameBox, widthPx, heightPx)
        row4CountFrame.visibility = View.GONE
        row4CountLine.visibility = View.GONE
        countBracket.configure(
            resources.getDimension(R.dimen.micrographics_count_frame_stroke_vertical) * scaleRatio,
            resources.getDimension(R.dimen.micrographics_count_frame_stroke) * scaleRatio,
            resources.getDimension(R.dimen.micrographics_count_frame_radius) * scaleRatio,
        )
        row4CountFrameBox.background = countBracket
    }

    private class KnockoutPillDrawable : Drawable() {
        private val paint = Paint(1).apply { style = Paint.Style.FILL }
        private val textPaint = Paint(1).apply {
            style = Paint.Style.FILL
            textAlign = Paint.Align.CENTER
        }
        private val path = Path()
        private val glyphs = Path()
        private val rect = RectF()
        private val ink = Rect()
        private var text: String = ""

        var cornerRadius: Float = 0f
            set(value) {
                if (field == value) return
                field = value
                invalidateSelf()
            }

        var offsetY: Float = 0f
            set(value) {
                if (field == value) return
                field = value
                invalidateSelf()
            }

        fun setText(value: String) {
            if (text == value) return
            text = value
            invalidateSelf()
        }

        fun setTypeface(typeface: Typeface?) {
            if (textPaint.typeface !== typeface) {
                textPaint.typeface = typeface
                invalidateSelf()
            }
        }

        fun setTextSize(sizePx: Float) {
            if (textPaint.textSize == sizePx) return
            textPaint.textSize = sizePx
            invalidateSelf()
        }

        fun setColor(color: Int) {
            if (paint.color != color) {
                paint.color = color
                invalidateSelf()
            }
        }

        override fun draw(canvas: Canvas) {
            val bounds = bounds
            if (bounds.isEmpty) return
            rect.set(bounds)
            path.reset()
            path.addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW)
            if (text.isNotEmpty() && textPaint.textSize > 0.0f) {
                textPaint.getTextBounds(text, 0, text.length, ink)
                val y = (bounds.exactCenterY() - ((ink.top + ink.bottom) / 2.0f)) + offsetY
                glyphs.reset()
                textPaint.getTextPath(text, 0, text.length, bounds.exactCenterX(), y, glyphs)
                path.op(glyphs, Path.Op.DIFFERENCE)
            }
            canvas.drawPath(path, paint)
        }

        override fun setAlpha(alpha: Int) {
            paint.alpha = alpha
        }

        override fun setColorFilter(colorFilter: ColorFilter?) {
            paint.colorFilter = colorFilter
        }

        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }

    private class BracketDrawable : Drawable() {
        private val paint = Paint(1).apply { style = Paint.Style.FILL }
        private val path = Path()
        private val oval = RectF()
        private var verticalWidth: Float = 0f
        private var horizontalWidth: Float = 0f
        private var radius: Float = 0f

        fun configure(verticalPx: Float, horizontalPx: Float, radiusPx: Float) {
            verticalWidth = verticalPx
            horizontalWidth = horizontalPx
            radius = radiusPx
            rebuild(bounds)
            invalidateSelf()
        }

        fun setColor(color: Int) {
            paint.color = color
            invalidateSelf()
        }

        override fun onBoundsChange(bounds: Rect) {
            rebuild(bounds)
        }

        private fun rebuild(b: Rect) {
            if (b.isEmpty) return
            val left = b.left.toFloat()
            val top = b.top.toFloat()
            val right = b.right.toFloat()
            val bottom = b.bottom.toFloat()
            val r = radius.coerceAtLeast(maxOf(verticalWidth, horizontalWidth))
                .coerceAtMost(minOf(b.width(), b.height()).toFloat())
            val cx = left + r
            val cy = bottom - r
            path.reset()
            path.moveTo(left, top)
            path.lineTo(left, cy)
            oval.set(cx - r, cy - r, cx + r, cy + r)
            path.arcTo(oval, 180.0f, -90.0f, false)
            path.lineTo(right, bottom)
            path.lineTo(right, bottom - horizontalWidth)
            path.lineTo(cx, bottom - horizontalWidth)
            oval.set(
                cx - (r - verticalWidth),
                cy - (r - horizontalWidth),
                cx + (r - verticalWidth),
                cy + (r - horizontalWidth),
            )
            path.arcTo(oval, 90.0f, 90.0f, false)
            path.lineTo(left + verticalWidth, top)
            path.close()
        }

        override fun draw(canvas: Canvas) {
            canvas.drawPath(path, paint)
        }

        override fun setAlpha(alpha: Int) {
            paint.alpha = alpha
        }

        override fun setColorFilter(colorFilter: ColorFilter?) {
            paint.colorFilter = colorFilter
        }

        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }

    private fun setViewSize(view: View, widthPx: Float, heightPx: Float) {
        val w = widthPx.toInt().coerceAtLeast(1)
        val h = heightPx.toInt().coerceAtLeast(1)
        val lp = view.layoutParams ?: return
        if (lp.width == w && lp.height == h) return
        lp.width = w
        lp.height = h
        view.layoutParams = lp
    }

    private fun setViewHeight(view: View, heightPx: Float) {
        val h = heightPx.toInt().coerceAtLeast(1)
        val lp = view.layoutParams ?: return
        if (lp.height == h) return
        lp.height = h
        view.layoutParams = lp
    }

    override fun onWeatherDataChanged(data: WeatherData?) {
        if (weatherData == data) return
        weatherData = data
        refreshTime()
    }

    override fun onCalendarDataChanged(data: CalendarSimpleData?) {
        if (calendarData == data) return
        calendarData = data
        refreshTime()
    }

    override fun onDateChanged() {
        refreshTime()
    }

    override fun onTimeZoneChanged(timeZone: TimeZone) {
        super.onTimeZoneChanged(timeZone)
        refreshTime()
    }

    override fun refreshFormat(use24HourFormat: Boolean, newLocale: Locale) {
        this.use24HourFormat = use24HourFormat
        currentLocale = newLocale
        refreshTime()
    }

    override fun refreshTime() {
        calendar.timeInMillis = System.currentTimeMillis()
        applyState()
    }

    private fun applyState() {
        val weather = weatherData
        val hasWeather = weather != null && weather.temp != Int.MIN_VALUE
        val calendar = calendarData
        val hasEvent = calendar != null && calendar.isEventVisible
        val nextState = if (hasWeather || hasEvent) ClockState.RICH else ClockState.MINIMAL
        val showRow2 = nextState == ClockState.RICH && hasWeather
        val showEventRows = nextState == ClockState.RICH && hasEvent

        val layoutChanged = nextState != state ||
            showRow2 != (row2.visibility == View.VISIBLE) ||
            showEventRows != (row3.visibility == View.VISIBLE)

        state = nextState
        simpleContainer.visibility = if (state == ClockState.MINIMAL) View.VISIBLE else View.GONE
        richContainer.visibility = if (state == ClockState.RICH) View.VISIBLE else View.GONE
        row2.visibility = if (showRow2) View.VISIBLE else View.GONE
        row3.visibility = if (showEventRows) View.VISIBLE else View.GONE
        row4.visibility = if (showEventRows) View.VISIBLE else View.GONE

        updateDateDisplay()
        updateTimeDisplay()
        if (showRow2 && weather != null) {
            applyWeather(weather)
        }
        if (showEventRows && calendar != null) {
            applyMeeting(calendar)
        }
        contentDescription = getTalkBackContent()
        refreshColor()
        if (layoutChanged) {
            requestLayout()
        }
    }

    override fun refreshColor() {
        val fg = resolveForegroundColor()
        simpleWeekdayText.setTextColor(fg)
        simpleDateText.setTextColor(fg)
        simpleMonthText.setTextColor(fg)
        simpleTimeText.setTextColor(fg)
        row1Weekday.setTextColor(fg)
        row1Time.setTextColor(fg)
        datePill.setColor(fg)
        tintSingle(row1Month, fg)
        tintSingle(row1Indicator, fg)
        tintSingle(simpleIndicator, fg)
        tintSingle(thermoTrack, fg)
        tintSingle(thermoPointer, fg)
        row2Temp.setTextColor(fg)
        tintSingle(row2Unit, fg)
        tintSingle(row2WeatherIcon, fg)

        weatherDescResId?.let { resId ->
            if (appliedWeatherDescResId != resId) {
                row2WeatherDesc.setImageResource(resId)
                appliedWeatherDescResId = resId
                applyWeatherDescSize()
            }
        }
        tintSingle(row2WeatherDesc, fg)
        tintSingle(row3Avatar, fg)
        row3Title.setTextColor(fg)
        tintSingle(row3Arrow, fg)
        row4Label.setTextColor(fg)
        tintSingle(row4Hands, fg)
        countBracket.setColor(fg)
        row4CountText.setTextColor(fg)
        row4Ago.setTextColor(fg)
        updateTimeDisplay()
        invalidate()
    }

    private fun resolveForegroundColor(): Int {
        val sc = seedColor
        if (sc == null || isSnapshotClockView) {
            return if (isRegionDark != false || isDoze || isScreenOff) Color.WHITE else Color.BLACK
        }
        if ((isDoze || isScreenOff) &&
            (metadataSelectedColorId == DARK_SEED_COLOR || sc == Color.BLACK)
        ) {
            return Color.WHITE
        }
        return sc
    }

    private fun tintSingle(view: ImageView, color: Int) {
        view.colorFilter = PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN)
    }

    private fun updateDateDisplay() {
        val weekday = SimpleDateFormat(
            DateFormat.getBestDateTimePattern(Locale.ENGLISH, "EEE"),
            Locale.ENGLISH,
        ).format(calendar.time).uppercase(Locale.ENGLISH)
        val month = SimpleDateFormat(
            DateFormat.getBestDateTimePattern(Locale.ENGLISH, "MMM"),
            Locale.ENGLISH,
        ).format(calendar.time).uppercase(Locale.ENGLISH)
        val day = calendar.get(java.util.Calendar.DAY_OF_MONTH)

        simpleWeekdayText.text = weekday
        simpleDateText.text = "$day,"
        simpleMonthText.text = month
        row1Weekday.text = weekday
        datePill.setText(day.toString())
        row1Month.setImageResource(monthDrawableRes(calendar.get(java.util.Calendar.MONTH)))
        applyRow1MonthSize()
    }

    private fun updateTimeDisplay() {
        val formatted = SimpleDateFormat(
            if (use24HourFormat) "HH:mm" else "h:mm",
            Locale.ENGLISH,
        ).format(calendar.time)
        simpleTimeText.text = formatted
        row1Time.text = formatted
    }

    private fun monthDrawableRes(monthIndex: Int): Int {
        return if (monthIndex in MONTH_DRAWABLES.indices) {
            MONTH_DRAWABLES[monthIndex]
        } else {
            MONTH_DRAWABLES[0]
        }
    }

    private fun applyWeather(data: WeatherData) {
        row2Temp.text = "${data.temp}°"
        val unitRes = when (data.useCelsius) {
            true -> R.drawable.micrographics_celcius
            false -> R.drawable.micrographics_farenheight
            null -> null
        }
        if (unitRes == null) {
            row2Unit.setImageDrawable(null)
            row2Unit.visibility = View.GONE
        } else {
            row2Unit.setImageResource(unitRes)
            row2Unit.visibility = View.VISIBLE
        }

        val group = weatherGroup(data.iconType)
        row2WeatherIcon.setImageResource(weatherIconRes(group))
        weatherDescResId = weatherDescRes(group)

        val showThermo = !(data.highTemp == 0 && data.lowTemp == 0)
        val thermoVis = if (showThermo) View.VISIBLE else View.GONE
        row2Thermo.visibility = thermoVis
        row2Pointer.visibility = thermoVis
        if (showThermo) {
            val ratio = if (data.highTemp == data.lowTemp) {
                0.5f
            } else {
                ((data.temp - data.lowTemp).toFloat() / (data.highTemp - data.lowTemp).toFloat())
                    .coerceIn(0.0f, 1.0f)
            }
            applyPointerRatio(ratio)
        }
    }

    private fun applyPointerRatio(ratio: Float) {
        val travel = ((resources.getDimension(R.dimen.micrographics_thermo_height) * scaleRatio) -
            (resources.getDimension(R.dimen.micrographics_thermo_pointer_height) * scaleRatio))
            .coerceAtLeast(0.0f)
        thermoPointer.translationY = (1.0f - ratio) * travel
    }

    private fun applyMeetingLayout() {
        val lineW = meetingLineWidth()
        if (lineW <= 0) return

        val avatarW = naturalWidth(row3Avatar)
        val lp = row3Title.layoutParams as? ViewGroup.MarginLayoutParams
        val titleMargin = lp?.marginStart ?: 0
        val maxTitleW = ((lineW - avatarW) - titleMargin).coerceAtLeast(1)
        if (row3Title.maxWidth != maxTitleW) {
            row3Title.maxWidth = maxTitleW
        }

        var usedW = avatarW + titleMargin + naturalWidth(row3Title)
        var keep = 0
        for (id in MEETING_OVERFLOW_IDS) {
            val v = findViewById<View>(id)
            if (v != null && v.visibility != View.GONE) {
                usedW += meetingGap(id) + contentWidth(v)
                if (usedW > lineW) break
            }
            keep++
        }
        setMeetingSplit(keep)
        row4.visibility = if (meetingSplit >= MEETING_OVERFLOW_IDS.size) View.GONE else View.VISIBLE
    }

    private fun meetingGap(id: Int): Int {
        return if (id == R.id.micrographics_row3_arrow) {
            scaled(R.dimen.micrographics_row3_title_arrow_gap)
        } else {
            scaled(R.dimen.micrographics_token_gap)
        }
    }

    private fun meetingLineWidth(): Int {
        val w = if (measuredWidth > 0) measuredWidth else resources.displayMetrics.widthPixels
        return (w - root.paddingStart) - root.paddingEnd
    }

    private fun setMeetingSplit(keep: Int) {
        if (meetingSplit == keep) return
        meetingSplit = keep
        MEETING_OVERFLOW_IDS.forEachIndexed { index, id ->
            val v = findViewById<View>(id) ?: return@forEachIndexed
            (v.parent as? ViewGroup)?.removeView(v)
            val targetRow = if (index < keep) row3 else row4
            targetRow.addView(v)
        }
        row4.visibility = if (keep >= MEETING_OVERFLOW_IDS.size) View.GONE else View.VISIBLE
    }

    private fun scaled(dimenId: Int): Int = (resources.getDimension(dimenId) * scaleRatio).toInt()

    private fun contentWidth(view: View?): Int {
        if (view == null || view.visibility == View.GONE) return 0
        val lp = view.layoutParams
        if (lp != null && lp.width > 0) return lp.width
        val unspec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        val hSpec = if (lp == null || lp.height <= 0) {
            unspec
        } else {
            MeasureSpec.makeMeasureSpec(lp.height, MeasureSpec.EXACTLY)
        }
        view.measure(unspec, hSpec)
        return view.measuredWidth
    }

    private fun naturalWidth(view: View?): Int {
        if (view == null || view.visibility == View.GONE) return 0
        val lp = view.layoutParams
        val mlp = lp as? ViewGroup.MarginLayoutParams
        val margins = if (mlp != null) mlp.marginStart + mlp.marginEnd else 0
        val w = if (lp == null || lp.width <= 0) {
            val unspec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
            val hSpec = if (lp == null || lp.height <= 0) {
                unspec
            } else {
                MeasureSpec.makeMeasureSpec(lp.height, MeasureSpec.EXACTLY)
            }
            view.measure(unspec, hSpec)
            view.measuredWidth
        } else {
            lp.width
        }
        return w + margins
    }

    private fun clearLeadingMargin(row: LinearLayout) {
        var firstVisible = true
        for (i in 0 until row.childCount) {
            val child = row.getChildAt(i)
            if (child.visibility == View.GONE) continue
            val lp = child.layoutParams as? ViewGroup.MarginLayoutParams ?: continue
            val desired = if (firstVisible) 0 else lp.marginStart
            if (firstVisible && lp.marginStart != desired) {
                lp.marginStart = desired
                child.layoutParams = lp
            }
            firstVisible = false
        }
    }

    private fun applyMeeting(data: CalendarSimpleData) {
        row3Title.text = displayTitle(data.title)
        val toBegin = data.toBeginTime
        when {
            toBegin > 0 -> {
                row4Label.text = resources.getString(R.string.micrographics_meeting_starting_in)
                setHands(toBegin)
                showCountPill(minutesLabel(toBegin))
                row4Ago.visibility = View.GONE
            }
            toBegin == 0L -> {
                row4Label.text = resources.getString(R.string.micrographics_meeting_starting)
                row4Hands.visibility = View.GONE
                showCountPill(resources.getString(R.string.micrographics_meeting_cnt_now))
                row4Ago.visibility = View.GONE
            }
            else -> {
                val minsAgo = -toBegin
                row4Label.text = resources.getString(R.string.micrographics_meeting_started)
                setHands(minsAgo)
                showCountPill(minutesLabel(minsAgo))
                row4Ago.visibility = View.VISIBLE
                row4Ago.text = resources.getString(R.string.micrographics_meeting_ago)
            }
        }
        applyMeetingLayout()
    }

    private fun displayTitle(title: String?): String = (title ?: "").uppercase(Locale.ENGLISH)

    private fun setHands(minutes: Long) {
        val resId = handsRes(minutes)
        if (resId == null) {
            row4Hands.visibility = View.GONE
        } else {
            row4Hands.setImageResource(resId)
            row4Hands.visibility = View.VISIBLE
        }
    }

    private fun minutesLabel(minutes: Long): String =
        "$minutes${resources.getString(R.string.micrographics_meeting_min_suffix)}"

    private fun showCountPill(text: String) {
        row4CountText.text = text
        row4CountPill.visibility = View.VISIBLE
    }

    private fun handsRes(minutes: Long): Int? {
        if (minutes !in 1..10) return null
        return HANDS_DRAWABLES[minutes.toInt() - 1]
    }

    private fun weatherGroup(iconType: Int): String = when (iconType) {
        1, 2 -> "sunny"
        3, 4, 6 -> "partly_sunny"
        5 -> "sunny_haze"
        7 -> "cloudy"
        8 -> "overcast"
        11 -> "foggy"
        12, 13, 14, 18, 39, 40 -> "rainy"
        15, 16, 17, 41, 42 -> "thunder"
        19, 20, 21, 22, 23, 24, 26, 29, 43, 44 -> "snowy"
        25 -> "sleet"
        32 -> "windy"
        33, 34 -> "clear_night"
        35, 36, 38 -> "cloudy_night"
        37 -> "hazy_night"
        else -> "unavailable"
    }

    private fun weatherIconRes(group: String): Int = when (group) {
        "hazy_night" -> R.drawable.micrographics_weather_icon_hazy_night
        "cloudy" -> R.drawable.micrographics_weather_icon_cloudy
        "thunder" -> R.drawable.micrographics_weather_icon_thunder
        "sunny_haze" -> R.drawable.micrographics_weather_icon_sunny_haze
        "clear_night" -> R.drawable.micrographics_weather_icon_clear_night
        "cloudy_night" -> R.drawable.micrographics_weather_icon_cloudy_night
        "foggy" -> R.drawable.micrographics_weather_icon_foggy
        "rainy" -> R.drawable.micrographics_weather_icon_rainy
        "sleet" -> R.drawable.micrographics_weather_icon_sleet
        "snowy" -> R.drawable.micrographics_weather_icon_snowy
        "sunny" -> R.drawable.micrographics_weather_icon_sunny
        "windy" -> R.drawable.micrographics_weather_icon_windy
        "overcast" -> R.drawable.micrographics_weather_icon_overcast
        "partly_sunny" -> R.drawable.micrographics_weather_icon_partly_sunny
        else -> R.drawable.micrographics_weather_icon_unavailable
    }

    private fun weatherDescRes(group: String): Int = when (group) {
        "hazy_night" -> R.drawable.micrographics_weather_desc_hazy_night
        "cloudy" -> R.drawable.micrographics_weather_desc_cloudy
        "thunder" -> R.drawable.micrographics_weather_desc_thunder
        "sunny_haze" -> R.drawable.micrographics_weather_desc_sunny_haze
        "clear_night" -> R.drawable.micrographics_weather_desc_clear_night
        "cloudy_night" -> R.drawable.micrographics_weather_desc_cloudy_night
        "foggy" -> R.drawable.micrographics_weather_desc_foggy
        "rainy" -> R.drawable.micrographics_weather_desc_rainy
        "sleet" -> R.drawable.micrographics_weather_desc_sleet
        "snowy" -> R.drawable.micrographics_weather_desc_snowy
        "sunny" -> R.drawable.micrographics_weather_desc_sunny
        "windy" -> R.drawable.micrographics_weather_desc_windy
        "overcast" -> R.drawable.micrographics_weather_desc_overcast
        "partly_sunny" -> R.drawable.micrographics_weather_desc_partly_sunny
        else -> R.drawable.micrographics_weather_desc_unavailable
    }

    override fun setIsSnapshotClockView(isSnapshotClockView: Boolean) {
        super.setIsSnapshotClockView(isSnapshotClockView)
        if (isSnapshotClockView) {
            weatherData = WeatherData(
                lastUpdateTime = 0L,
                phrase = "Sunny",
                iconType = 1,
                lowTemp = 18,
                highTemp = 26,
                temp = 23,
                locationKey = null,
                locationType = 0,
                useCelsius = true,
            )
            val now = System.currentTimeMillis()
            calendarData = CalendarSimpleData(0L, "Weekly Design Sync", now + 180000, now + 1980000, null)
            refreshTime()
        }
    }

    companion object {
        private const val CNT_FRAME_LINE_RATIO = 0.07745223f
        private val GEIST_MONO_300: Typeface =
            Typeface.create(Typeface.create("geist-mono", Typeface.BOLD), 300, false)
        private val GEIST_MONO_500: Typeface =
            Typeface.create(Typeface.create("geist-mono", Typeface.BOLD), 500, false)
        private val MEETING_OVERFLOW_IDS = intArrayOf(
            R.id.micrographics_row3_arrow,
            R.id.micrographics_row4_label,
            R.id.micrographics_row4_hands,
            R.id.micrographics_row4_count_pill,
            R.id.micrographics_row4_ago,
        )
        private val HANDS_DRAWABLES = intArrayOf(
            R.drawable.micrographics_hands_1,
            R.drawable.micrographics_hands_2,
            R.drawable.micrographics_hands_3,
            R.drawable.micrographics_hands_4,
            R.drawable.micrographics_hands_5,
            R.drawable.micrographics_hands_6,
            R.drawable.micrographics_hands_7,
            R.drawable.micrographics_hands_8,
            R.drawable.micrographics_hands_9,
            R.drawable.micrographics_hands_10,
        )
        private val MONTH_DRAWABLES = intArrayOf(
            R.drawable.micrographics_month_jan,
            R.drawable.micrographics_month_feb,
            R.drawable.micrographics_month_mar,
            R.drawable.micrographics_month_apr,
            R.drawable.micrographics_month_may,
            R.drawable.micrographics_month_jun,
            R.drawable.micrographics_month_jul,
            R.drawable.micrographics_month_aug,
            R.drawable.micrographics_month_sep,
            R.drawable.micrographics_month_oct,
            R.drawable.micrographics_month_nov,
            R.drawable.micrographics_month_dec,
        )
    }
}
