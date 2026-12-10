/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.systemui.shared.clocks.view

import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.PaintFlagsDrawFilter
import android.graphics.Point
import android.icu.util.TimeZone
import android.os.Handler
import android.os.Looper
import android.os.SystemProperties
import android.os.Trace
import android.text.format.DateFormat
import android.util.AttributeSet
import android.util.Log
import android.view.ViewGroup
import com.android.systemui.customization.R
import com.android.systemui.log.LogcatOnlyMessageBuffer
import com.android.systemui.log.core.LogLevel
import com.android.systemui.log.core.Logger
import com.android.systemui.log.core.MessageBuffer
import com.android.systemui.plugins.keyguard.data.model.AlarmData
import com.android.systemui.plugins.keyguard.ui.clocks.ThemeConfig
import com.nothing.NTFeaturesSystemUIUtils
import com.nothing.quicklook.calendar.CalendarSimpleData
import com.nothing.quicklook.weather.WeatherData
import com.nothing.sdk.features.NtFeaturesUtils
import java.io.PrintWriter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

abstract class NTClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : ViewGroup(context, attrs, defStyleAttr, defStyleRes) {

    protected abstract val clockTag: String

    private val antiAliasFilter = PaintFlagsDrawFilter(0, 3)
    protected val calendar: Calendar = Calendar.getInstance()
    protected var format: String? = null
    protected var isDoze: Boolean = false
    protected var isScreenOff: Boolean = false
    protected var isRegionDark: Boolean? = null
    protected var seedColor: Int? = -1
    protected var metadataSelectedColorId: String = "DEFAULT"
    protected var logger: Logger = Logger(LogcatOnlyMessageBuffer(LogLevel.WARNING), "BaseClockView")
    private val lcdDensity: Int = SystemProperties.getInt("ro.sf.lcd_density", 420)
    protected var scaleRatio: Float =
        (lcdDensity.toFloat() / resources.displayMetrics.densityDpi.toFloat()) * FIX_SCALE_RATIO
    protected var timeStr: String = ""
    private var locale: Locale = Locale.getDefault()
    private val handler: Handler = Handler(Looper.getMainLooper())
    private var alignmentCenter: Boolean = true
    private var normalSize: Boolean = true
    protected var isSnapshotClockView: Boolean = false
    protected var isPreviewClockView: Boolean = false
    protected var sizeScaleRatio: Float = NORMAL_SIZE_SCALE_RATIO
    private var clockPaddingHorizontal: Float =
        resources.getDimension(R.dimen.clock_padding_horizontal)
    protected var snapshotRatio: Float =
        SystemProperties.getInt("customzation.snapshotRatio", 410) / 1000.0f
    protected val CLOCKFACE_TRANSITION_ENABLED: Boolean =
        NtFeaturesUtils.isSupport(NTFeaturesSystemUIUtils.NTF_DYNAMIC_CLOCKFACE_TRANSITION)
    protected var isClockFaceTransitionEnabled: Boolean = true

    var onClockHeightChangedCallback: (() -> Unit)? = null

    var messageBuffer: MessageBuffer
        get() = logger.buffer
        set(value) {
            logger = Logger(value, clockTag)
        }

    init {
        setWillNotDraw(false)
    }

    abstract fun drawClock(canvas: Canvas)

    open fun onAlarmDataChanged(data: AlarmData) {}

    open fun onCalendarDataChanged(data: CalendarSimpleData?) {}

    open fun onDateChanged() {}

    open fun onDozeAmountChanged(linear: Float, eased: Float) {}

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {}

    open fun onStartedGoingToSleep(isKeyguardVisible: Boolean) {}

    open fun onThemeChanged(isDarkTheme: Boolean) {}

    open fun onWakefulnessStateChanged(isWakingUp: Boolean, tapPosition: Point) {}

    open fun onWeatherDataChanged(data: WeatherData?) {}

    open fun reInitDrawable() {}

    open fun setWindowWidth(width: Int) {}

    open fun setCustomizeSnapshotRatio() {
        scaleRatio *= snapshotRatio
    }

    fun dump(pw: PrintWriter) {
        pw.println("view=$clockTag")
        pw.println("    measuredWidth=$measuredWidth")
        pw.println("    measuredHeight=$measuredHeight")
        pw.println("    time=${calendar.timeInMillis}")
        pw.println("    formattedTime=$timeStr")
        pw.println("    locale=$locale")
    }

    override fun invalidate() {
        logger.d("invalidate")
        super.invalidate()
    }

    override fun onAttachedToWindow() {
        logger.d("onAttachedToWindow")
        super.onAttachedToWindow()
        Log.d(clockTag, " onAttachedToWindow:")
        Trace.beginSection("$clockTag#onAttachedToWindow")
        refreshTime()
        refreshColor()
        Trace.endSection()
    }

    override fun onDetachedFromWindow() {
        logger.d("onDetachedFromWindow")
        super.onDetachedFromWindow()
        Log.d(clockTag, " onDetachedFromWindow")
    }

    fun onDozeChanged(isDoze: Boolean) {
        if (this.isDoze != isDoze) {
            this.isDoze = isDoze
            refreshColor()
        }
    }

    open fun onStartedWakingUp() {
        Trace.beginSection("$clockTag#onStartedWakingUp")
        if (isDoze) {
            isDoze = false
            isScreenOff = false
            refreshColor()
        }
        Trace.endSection()
    }

    fun onScreenOff(screenOff: Boolean) {
        if (isScreenOff != screenOff) {
            isScreenOff = screenOff
            refreshColor()
        }
    }

    override fun onDraw(canvas: Canvas) {
        Trace.beginSection("$clockTag#onDraw")
        logger.d({ "onDraw($str1)" }) { str1 = timeStr }
        super.onDraw(canvas)
        canvas.drawFilter = antiAliasFilter
        Log.d(clockTag, " onDraw:$isRegionDark")
        drawClock(canvas)
        Trace.endSection()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(
            getDefaultSize(suggestedMinimumWidth, widthMeasureSpec),
            getClockHeight(),
        )
    }

    open fun onThemeChanged(theme: ThemeConfig) {
        val isDarkTheme = theme.isDarkTheme
        if (isRegionDark == isDarkTheme &&
            seedColor == theme.seedColor &&
            metadataSelectedColorId == theme.metadataSelectedColorId
        ) {
            return
        }
        isRegionDark = isDarkTheme
        seedColor = theme.seedColor
        metadataSelectedColorId = theme.metadataSelectedColorId
        val hex = seedColor?.let { Integer.toHexString(it) } ?: "00"
        Log.d(clockTag, "seedColor=$hex, metadataSelectedColorId=$metadataSelectedColorId")
        refreshColor()
    }

    open fun onTimeZoneChanged(timeZone: TimeZone) {
        logger.d({ "onTimeZoneChanged($str1)" }) { str1 = timeZone.toString() }
    }

    protected open fun refreshColor() {
        invalidate()
    }

    open fun refreshFormat(use24HourFormat: Boolean, newLocale: Locale = locale) {
        Trace.beginSection("$clockTag#refreshFormat")
        val nextFormat = when {
            this is QuickLookClockView ->
                if (use24HourFormat) CLOCK_PATTERN_24_STANDARD else CLOCK_PATTERN_12_STANDARD
            this is OldQuickLookClockView ->
                if (use24HourFormat) CLOCK_PATTERN_24_STANDARD else CLOCK_PATTERN_12_STANDARD
            this is GraphicClockView -> CLOCK_PATTERN_ALL
            else -> if (use24HourFormat) CLOCK_PATTERN_24 else CLOCK_PATTERN_12
        }
        logger.d({ "refreshFormat($str1) ($str2)" }) {
            str1 = use24HourFormat.toString()
            str2 = newLocale.toString()
        }
        if (format != nextFormat || locale != newLocale) {
            logger.d({ "refreshFormat($str1)" }) { str1 = nextFormat }
            format = nextFormat
            locale = newLocale
            refreshTime()
        }
        Trace.endSection()
    }

    open fun refreshTime() {
        val currentFormat = format ?: return
        calendar.timeInMillis = System.currentTimeMillis()
        val formatted = SimpleDateFormat(currentFormat, Locale.ENGLISH).format(calendar.time)
        if (timeStr == formatted) {
            return
        }
        if (formatted.isNotEmpty()) {
            logger.d({ "refreshTime() - before invalidate new time: $str1" }) { str1 = formatted }
            timeStr = formatted
            contentDescription = getTalkBackContent()
            invalidate()
            logger.d("refreshTime() - after invalidate")
        }
    }

    open fun getClockHeight(): Int {
        return (resources.getDimension(R.dimen.clock_height) * scaleRatio).toInt()
    }

    open fun onTimeFormatChanged(use24HourFormat: Boolean) {
        refreshFormat(use24HourFormat, locale)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        logger.d({ "onConfigurationChanged($str1) ($str2)" }) {
            str1 = newConfig.locale?.toString()
            str2 = locale.toString()
        }
        val newLocale = newConfig.locale
        if (newLocale != null && newLocale != locale) {
            locale = newLocale
            handler.post {
                refreshFormat(DateFormat.is24HourFormat(context))
            }
        }
        invalidate()
    }

    fun getTalkBackContent(): String {
        val pattern =
            if (DateFormat.is24HourFormat(context)) CLOCK_PATTERN_24_STANDARD else "hh:mm"
        return SimpleDateFormat(pattern, Locale.ENGLISH).format(calendar.time)
    }

    open fun onFontSettingChanged() {
        updateRatio()
        reInitDrawable()
        invalidate()
    }

    open fun onClockFaceChanged(
        isCentered: Boolean,
        isNormalSize: Boolean,
        isClockFaceTransitionEnabled: Boolean,
    ) {
        alignmentCenter = isCentered
        normalSize = isNormalSize
        this.isClockFaceTransitionEnabled = isClockFaceTransitionEnabled
        updateRatio()
        requestLayout()
    }

    protected fun isAlignmentCenter(): Boolean = alignmentCenter

    protected fun getClockPaddingHorizontal(): Float {
        return if (isSnapshotClockView) {
            clockPaddingHorizontal * snapshotRatio
        } else {
            clockPaddingHorizontal
        }
    }

    open fun setIsSnapshotClockView(isSnapshotClockView: Boolean) {
        this.isSnapshotClockView = isSnapshotClockView
        updateRatio()
        requestLayout()
    }

    open fun setIsPreviewClockView(isPreviewClockView: Boolean) {
        if (this.isPreviewClockView == isPreviewClockView) {
            return
        }
        this.isPreviewClockView = isPreviewClockView
        requestLayout()
    }

    private fun updateRatio() {
        sizeScaleRatio = if (normalSize) NORMAL_SIZE_SCALE_RATIO else SMALL_SIZE_SCALE_RATIO
        val baseScale =
            (lcdDensity.toFloat() / resources.displayMetrics.densityDpi.toFloat()) * FIX_SCALE_RATIO
        clockPaddingHorizontal = resources.getDimension(R.dimen.clock_padding_horizontal) * baseScale
        scaleRatio = baseScale * sizeScaleRatio
        if (isSnapshotClockView) {
            setCustomizeSnapshotRatio()
        }
    }

    companion object {
        private const val CLOCK_PATTERN_12 = "hmm"
        private const val CLOCK_PATTERN_12_STANDARD = "h:mm"
        private const val CLOCK_PATTERN_24 = "HHmm"
        private const val CLOCK_PATTERN_24_STANDARD = "HH:mm"
        private const val CLOCK_PATTERN_ALL = "hmmss"
        const val DARK_SEED_COLOR = "SN1900"
        protected const val FIX_SCALE_RATIO = 0.875f
        private const val NORMAL_SIZE_SCALE_RATIO = 1.0f
        private const val SMALL_SIZE_SCALE_RATIO = 0.7f
    }
}
