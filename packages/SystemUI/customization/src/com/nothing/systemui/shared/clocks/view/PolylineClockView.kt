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

class PolylineClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : NTClockView(context, attrs, defStyleAttr, defStyleRes) {

    override val clockTag: String = "PolylineClockView"

    private var inited: Boolean = false
    private var num0: Bitmap? = null
    private var num1: Bitmap? = null
    private var num2: Bitmap? = null
    private var num3: Bitmap? = null
    private var num4: Bitmap? = null
    private var num5: Bitmap? = null
    private var num6: Bitmap? = null
    private var num7: Bitmap? = null
    private var num8: Bitmap? = null
    private var num9: Bitmap? = null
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
        initResource()
        val time = timeStr
        if (time.isEmpty() || !TextUtils.isDigitsOnly(time)) return

        val clockOffset = resources.getDimension(R.dimen.clock_offset) * scaleRatio
        val padding = resources.getDimension(R.dimen.polyline_clock_padding) * scaleRatio

        var totalWidth = 0f
        for (i in time.indices) {
            val bmp = getNumBitmap(time[i]) ?: continue
            totalWidth += bmp.width + padding
        }
        if (totalWidth == 0f) return
        if (totalWidth > width) totalWidth = width.toFloat()

        val color = if (seedColor != null && !isSnapshotClockView) {
            if ((isDoze || isScreenOff) &&
                (metadataSelectedColorId == DARK_SEED_COLOR || seedColor == Color.BLACK)
            ) {
                Color.WHITE
            } else {
                seedColor!!
            }
        } else if (isRegionDark != false || isDoze || isScreenOff) {
            Color.WHITE
        } else {
            Color.BLACK
        }
        paint.color = color

        var x = getClockPaddingHorizontal()
        if (isAlignmentCenter()) {
            x = (width - totalWidth) / 2.0f
        } else if (resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
            x = ((width - x) - totalWidth) - ((time.length - 1) * padding)
        }

        for (i in time.indices) {
            val bmp = getNumBitmap(time[i]) ?: continue
            var y = (height - bmp.height) / 2.0f
            if (!isSnapshotClockView) {
                y -= clockOffset
            }
            canvas.drawBitmap(bmp, x, y, paint)
            x += bmp.width + padding
        }
    }

    private fun getNumBitmap(num: Char): Bitmap? = when (num) {
        '0' -> num0
        '1' -> num1
        '2' -> num2
        '3' -> num3
        '4' -> num4
        '5' -> num5
        '6' -> num6
        '7' -> num7
        '8' -> num8
        '9' -> num9
        else -> null
    }

    override fun reInitDrawable() {
        rasterizedScale = scaleRatio
        num0 = getDrawableBitmap(R.drawable.polyline_0)
        num1 = getDrawableBitmap(R.drawable.polyline_1)
        num2 = getDrawableBitmap(R.drawable.polyline_2)
        num3 = getDrawableBitmap(R.drawable.polyline_3)
        num4 = getDrawableBitmap(R.drawable.polyline_4)
        num5 = getDrawableBitmap(R.drawable.polyline_5)
        num6 = getDrawableBitmap(R.drawable.polyline_6)
        num7 = getDrawableBitmap(R.drawable.polyline_7)
        num8 = getDrawableBitmap(R.drawable.polyline_8)
        num9 = getDrawableBitmap(R.drawable.polyline_9)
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
