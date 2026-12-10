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
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Xfermode
import android.os.Trace
import android.text.TextUtils
import android.util.AttributeSet
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.android.systemui.customization.R
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

class GraphicClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : NTClockView(context, attrs, defStyleAttr, defStyleRes) {

    override val clockTag: String = "GraphicClockView"

    private val dotPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val faceInnerPaint = Paint().apply {
        color = Color.TRANSPARENT
        style = Paint.Style.FILL
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        isAntiAlias = true
    }
    private val handPaint = Paint().apply {
        style = Paint.Style.FILL
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val tickPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private var firstDraw: Boolean = true
    private var inited: Boolean = false
    private var rasterizedScale: Float = 0f
    private var tick: Bitmap? = null
    private var tickLight: Bitmap? = null

    private fun initResource() {
        if (inited && rasterizedScale == scaleRatio) return
        inited = true
        Log.d(clockTag, "initResource")
        Trace.beginSection("$clockTag#initResource")
        reInitDrawable()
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

        val dotSize = resources.getDimension(R.dimen.dot_size) * scaleRatio
        val baseColor = if (seedColor != null && !isSnapshotClockView) {
            if ((!isDoze && !isScreenOff) ||
                (metadataSelectedColorId != DARK_SEED_COLOR && seedColor != Color.BLACK)
            ) {
                seedColor!!
            } else {
                Color.WHITE
            }
        } else if (isRegionDark == false && !isDoze && !isScreenOff) {
            Color.BLACK
        } else {
            Color.WHITE
        }

        drawClockTicks(canvas)
        drawClockDot(canvas, (3.0f * dotSize) / 2.0f, baseColor, null)
        drawClockHands(canvas, time)
        if (!isDoze && !isScreenOff) {
            drawClockDot(canvas, dotSize, ContextCompat.getColor(context, R.color.clock_dot_color), null)
        } else {
            drawClockDot(canvas, dotSize, Color.TRANSPARENT, PorterDuffXfermode(PorterDuff.Mode.CLEAR))
        }
        firstDraw = false
    }

    private fun drawClockDot(canvas: Canvas, dotSize: Float, dotColor: Int, mode: Xfermode?) {
        dotPaint.color = dotColor
        dotPaint.xfermode = mode
        val cx = width / 2.0f
        val cy = height / 2.0f
        val r = dotSize / 2.0f
        canvas.drawOval(RectF(cx - r, cy - r, cx + r, cy + r), dotPaint)
    }

    private fun drawClockHands(canvas: Canvas, time: String) {
        val len = time.length
        if (len < 5) return
        val minStart = len - 4
        val secStart = len - 2
        val seconds = time.substring(secStart, len).toInt()
        val minutes = time.substring(minStart, secStart).toInt()
        val hours = time.substring(0, minStart).toInt()

        val handSize = resources.getDimension(R.dimen.clock_hand_size) * scaleRatio
        val secondColor = ContextCompat.getColor(context, R.color.clock_dot_color)
        val mainColor = if (seedColor != null && !isSnapshotClockView) {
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

        val minF = minutes.toFloat()
        drawClockHand(canvas, (hours + (minF / 60.0f)) * 5.0f, handSize * 2.0f, 0.21686748f to 0.42168674f, mainColor)
        val secF = seconds.toFloat()
        drawClockHand(canvas, minF + (secF / 60.0f), handSize, 0.21686748f to 0.8072289f, mainColor)
        if (!isDoze) {
            drawClockHand(canvas, secF, handSize / 2.0f, 0.19277108f to 0.8072289f, secondColor)
        }
    }

    private fun drawClockHand(
        canvas: Canvas,
        location: Float,
        handSize: Float,
        lengthMultipliers: Pair<Float, Float>,
        colorId: Int,
    ) {
        val cx = width / 2.0f
        val cy = height / 2.0f
        handPaint.strokeWidth = handSize
        handPaint.color = colorId
        val angle = ((location * Math.PI) / 30.0) - (Math.PI / 2.0)
        canvas.drawLine(
            (cx - ((cos(angle) * cy) * lengthMultipliers.first)).toFloat(),
            (cy - ((sin(angle) * cy) * lengthMultipliers.first)).toFloat(),
            (cx + (cos(angle) * cy * lengthMultipliers.second)).toFloat(),
            (cy + (sin(angle) * cy * lengthMultipliers.second)).toFloat(),
            handPaint,
        )
    }

    private fun drawClockTicks(canvas: Canvas) {
        val mainTick = tick ?: return
        val lightTick = tickLight ?: return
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
        tickPaint.color = color
        val left = (width - mainTick.width) / 2.0f
        val top = (height - mainTick.height) / 2.0f
        if (!isDoze && !isScreenOff) {
            canvas.drawBitmap(lightTick, left, top, tickPaint)
        }
        canvas.drawBitmap(mainTick, left, top, tickPaint)
    }

    override fun refreshTime() {
        val fmt = format ?: return
        if (!firstDraw) {
            val delta = System.currentTimeMillis() - calendar.timeInMillis
            if (delta in 0..900) {
                Log.d(clockTag, "intercept refreshTime interval 0-900ms")
                return
            }
        }
        calendar.timeInMillis = System.currentTimeMillis()
        val formatted = SimpleDateFormat(fmt, Locale.ENGLISH).format(calendar.time)
        if (timeStr == formatted) return
        if (formatted.isNotEmpty()) {
            logger.d({ "refreshTime() - before invalidate new time: $str1" }) { str1 = formatted }
            timeStr = formatted
            contentDescription = getTalkBackContent()
            invalidate()
            logger.d("refreshTime() - after invalidate")
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        firstDraw = true
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        firstDraw = false
    }

    override fun reInitDrawable() {
        rasterizedScale = scaleRatio
        tick = getDrawableBitmap(R.drawable.graphic_tick)
        tickLight = getDrawableBitmap(R.drawable.graphic_tick_light)
    }
}
