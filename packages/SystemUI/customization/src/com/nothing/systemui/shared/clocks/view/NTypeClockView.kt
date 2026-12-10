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
import android.text.TextUtils
import android.util.AttributeSet
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.android.systemui.customization.R

class NTypeClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : NTClockView(context, attrs, defStyleAttr, defStyleRes) {

    override val clockTag: String = "NTypeClockView"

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
        if (rasterizedScale == scaleRatio) return
        reInitDrawable()
    }

    override fun reInitDrawable() {
        rasterizedScale = scaleRatio
        num0 = getDrawableBitmap(R.drawable.ntype_0)
        num1 = getDrawableBitmap(R.drawable.ntype_1)
        num2 = getDrawableBitmap(R.drawable.ntype_2)
        num3 = getDrawableBitmap(R.drawable.ntype_3)
        num4 = getDrawableBitmap(R.drawable.ntype_4)
        num5 = getDrawableBitmap(R.drawable.ntype_5)
        num6 = getDrawableBitmap(R.drawable.ntype_6)
        num7 = getDrawableBitmap(R.drawable.ntype_7)
        num8 = getDrawableBitmap(R.drawable.ntype_8)
        num9 = getDrawableBitmap(R.drawable.ntype_9)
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

        val dotSize = resources.getDimension(R.dimen.dot_size) * scaleRatio
        val dotMargin = resources.getDimension(R.dimen.dot_margin) * scaleRatio
        val dotMarginCenter = resources.getDimension(R.dimen.dot_margin_center) * scaleRatio
        val clockOffset = resources.getDimension(R.dimen.clock_offset) * scaleRatio

        var totalWidth = 0f
        for (i in time.indices) {
            val bmp = getNumBitmap(time[i]) ?: continue
            totalWidth += bmp.width + getSpecialPadding(time, i)
            if (time.length - i == 3) {
                totalWidth += 2.0f * dotMarginCenter
            }
        }
        if (totalWidth == 0f) return
        if (totalWidth > width) totalWidth = width.toFloat()

        paint.color = if (isRegionDark != false || isDoze || isScreenOff) Color.WHITE else Color.BLACK
        var x = (width - totalWidth) / 2.0f

        for (i in time.indices) {
            val bmp = getNumBitmap(time[i]) ?: continue
            val y = ((height - bmp.height) / 2.0f) - clockOffset
            canvas.drawBitmap(bmp, x, y, paint)
            x += bmp.width + getSpecialPadding(time, i)
            if (time.length - i == 3) {
                val centerX = x + dotMarginCenter
                val radius = dotSize / 2.0f
                val topDotY = y + (((bmp.height / 2.0f) + clockOffset) - (dotMargin / 2.0f)) - radius
                canvas.drawOval(centerX - radius, topDotY - radius, centerX + radius, topDotY + radius, paint)
                val bottomDotY = topDotY + dotMargin + dotSize
                canvas.drawOval(centerX - radius, bottomDotY - radius, centerX + radius, bottomDotY + radius, paint)
                x = centerX + dotMarginCenter
            }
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

    private fun getSpecialPadding(time: String, index: Int): Float {
        val pair = when {
            time.length == 3 && index == 1 -> time.substring(index)
            time.length == 4 && (index == 0 || index == 2) -> time.substring(index, index + 2)
            else -> ""
        }
        val unit = (-resources.getDimension(R.dimen.overlap_small_padding)) * scaleRatio
        return when (pair) {
            "17" -> unit
            "19" -> unit * 2.0f
            "14" -> unit * 6.0f
            else -> 0.0f
        }
    }
}
