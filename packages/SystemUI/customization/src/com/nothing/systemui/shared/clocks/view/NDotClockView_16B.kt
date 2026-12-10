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
import android.os.Trace
import android.text.TextUtils
import android.util.AttributeSet
import android.util.Log
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.android.systemui.customization.R

class NDotClockView_16B @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : NTClockView(context, attrs, defStyleAttr, defStyleRes) {

    override val clockTag: String = "NDotClockView"
    private val MINUTE_ALPHA_IN_KEYGUARD = 0.6f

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

    private fun initResource() {
        if (inited && rasterizedScale == scaleRatio) return
        inited = true
        Log.d(clockTag, "initResource")
        Trace.beginSection("$clockTag#initResource")
        reInitDrawable()
        Trace.endSection()
    }

    override fun drawClock(canvas: Canvas) {
        Trace.beginSection("$clockTag#drawClock")
        try {
            initResource()
            val time = timeStr
            if (time.isEmpty() || !TextUtils.isDigitsOnly(time)) return

            val doze = isDoze || isScreenOff
            val darkRegion = isRegionDark ?: true
            val isLightDots = when (time.length) {
                3 -> booleanArrayOf(false, true, true)
                4 -> booleanArrayOf(false, false, true, true)
                else -> return
            }

            val clockPadding = resources.getDimension(R.dimen.clock_padding) * scaleRatio
            var overlapPadding = resources.getDimension(R.dimen.overlap_padding) * scaleRatio
            val paddings = when (time.length) {
                3 -> {
                    if (time.substring(1).contains("1")) {
                        overlapPadding = clockPadding
                    }
                    floatArrayOf(clockPadding, overlapPadding)
                }
                4 -> {
                    val first = if (time.substring(0, 2).contains("1")) clockPadding else overlapPadding
                    if (time.substring(2).contains("1")) {
                        overlapPadding = clockPadding
                    }
                    floatArrayOf(first, clockPadding, overlapPadding)
                }
                else -> return
            }

            var totalWidth = 0f
            for (i in time.indices) {
                val bmp = getNumBitmap(time[i], doze, isLightDots[i]) ?: continue
                totalWidth += bmp.width
                if (i < time.length - 1) totalWidth += paddings[i]
            }
            if (totalWidth == 0f) return
            if (totalWidth > width) totalWidth = width.toFloat()

            var x = getClockPaddingHorizontal()
            if (isAlignmentCenter()) {
                x = (width - totalWidth) / 2.0f
            } else if (resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
                x = (width - x) - totalWidth
            }

            val offset = resources.getDimension(R.dimen.ndot_clock_offset) * scaleRatio
            val color = if (seedColor != null && !isSnapshotClockView) {
                if (doze && (metadataSelectedColorId == DARK_SEED_COLOR || seedColor == Color.BLACK)) {
                    Color.WHITE
                } else {
                    seedColor!!
                }
            } else if (darkRegion || doze || isScreenOff) {
                Color.WHITE
            } else {
                Color.BLACK
            }
            paint.color = color

            for (i in time.indices) {
                if (!doze) {
                    paint.alpha = if (time.length - i <= 2) {
                        (255.0f * MINUTE_ALPHA_IN_KEYGUARD).toInt()
                    } else {
                        255
                    }
                } else {
                    paint.alpha = 255
                }
                val bmp = getNumBitmap(time[i], doze, isLightDots[i]) ?: continue
                var y = (height - bmp.height) / 2.0f
                if (!isSnapshotClockView) {
                    y -= offset
                }
                canvas.drawBitmap(bmp, x, y, paint)
                x += bmp.width
                if (i < time.length - 1) x += paddings[i]
            }
        } finally {
            Trace.endSection()
        }
    }

    private fun getNumBitmap(num: Char, isDoze: Boolean, isLightDot: Boolean): Bitmap? = when (num) {
        '0' -> if (isLightDot && isDoze) num0Light else num0
        '1' -> if (isLightDot && isDoze) num1Light else num1
        '2' -> if (isLightDot && isDoze) num2Light else num2
        '3' -> if (isLightDot && isDoze) num3Light else num3
        '4' -> if (isLightDot && isDoze) num4Light else num4
        '5' -> if (isLightDot && isDoze) num5Light else num5
        '6' -> if (isLightDot && isDoze) num6Light else num6
        '7' -> if (isLightDot && isDoze) num7Light else num7
        '8' -> if (isLightDot && isDoze) num8Light else num8
        '9' -> if (isLightDot && isDoze) num9Light else num9
        else -> null
    }

    override fun reInitDrawable() {
        rasterizedScale = scaleRatio
        num0 = getDrawableBitmap(R.drawable.ndot_0)
        num0Light = getDrawableBitmap(R.drawable.ndot_0_light)
        num1 = getDrawableBitmap(R.drawable.ndot_1)
        num1Light = getDrawableBitmap(R.drawable.ndot_1_light)
        num2 = getDrawableBitmap(R.drawable.ndot_2)
        num2Light = getDrawableBitmap(R.drawable.ndot_2_light)
        num3 = getDrawableBitmap(R.drawable.ndot_3)
        num3Light = getDrawableBitmap(R.drawable.ndot_3_light)
        num4 = getDrawableBitmap(R.drawable.ndot_4)
        num4Light = getDrawableBitmap(R.drawable.ndot_4_light)
        num5 = getDrawableBitmap(R.drawable.ndot_5)
        num5Light = getDrawableBitmap(R.drawable.ndot_5_light)
        num6 = getDrawableBitmap(R.drawable.ndot_6)
        num6Light = getDrawableBitmap(R.drawable.ndot_6_light)
        num7 = getDrawableBitmap(R.drawable.ndot_7)
        num7Light = getDrawableBitmap(R.drawable.ndot_7_light)
        num8 = getDrawableBitmap(R.drawable.ndot_8)
        num8Light = getDrawableBitmap(R.drawable.ndot_8_light)
        num9 = getDrawableBitmap(R.drawable.ndot_9)
        num9Light = getDrawableBitmap(R.drawable.ndot_9_light)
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
}
