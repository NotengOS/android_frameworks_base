/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.systemui.shared.clocks.view

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Point
import android.graphics.Rect
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemProperties
import android.text.TextUtils
import android.util.AttributeSet
import android.util.DisplayMetrics
import android.view.Choreographer
import android.view.View
import android.view.WindowManager
import android.view.animation.PathInterpolator
import com.android.systemui.customization.R
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt

class SpaceAgeClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : NTClockView(context, attrs, defStyleAttr, defStyleRes) {

    override val clockTag: String = "SpaceAgeClockView"

    private val ARY_LEN = 4
    private val DELAY_CHECK_DURATION = 1200L
    private val fontAssetPath = "fonts/space_age.ttf"
    private val fontSize: Int = (SystemProperties.getInt("space_age.animator.fontsize", 194) *
        (SystemProperties.getInt("ro.sf.lcd_density", 480) / 480.0f)).toInt()
    private val lsFontWeight = 900
    private val aodFontWeight = 200
    private val snapshotFontScaleRatio: Float =
        (SystemProperties.getInt("ro.sf.lcd_density", 480) / 480.0f) * 0.417f
    private var isWakingUp: Boolean = true
    private var dozingAmountChanging: Boolean = false
    private var hasSeenWakeProgress: Boolean = false
    private var isKeyguardVisible: Boolean = false
    private var curDozeState: Boolean = false
    private var maxRadius: Int = -1
    private val location = IntArray(2)
    private val typefaceCache = LinkedHashMap<Int, Typeface>()
    private val animatorsAry = arrayOfNulls<ValueAnimator>(ARY_LEN)
    private val animatorsStartedAry = BooleanArray(ARY_LEN) { false }
    private val digitalRectAry = arrayOfNulls<Rect>(ARY_LEN)
    private val fontWeightAry = IntArray(ARY_LEN) { lsFontWeight }
    private val startWeightAry = IntArray(ARY_LEN) { lsFontWeight }
    private var tapPosition = Point(0, 0)
    private val uiHandler = Handler(Looper.getMainLooper())
    private val eachAnimatorDuration: Int = SystemProperties.getInt("animator.duration", 500)
    private val screenWidth: Int
    private val screenHeight: Int
    private var diagHeartbeatRunning: Boolean = false
    private var diagVsyncN: Int = 0

    private val paint = Paint(1).apply {
        textSize = fontSize * sizeScaleRatio
        if (isSnapshotClockView) {
            textSize *= snapshotFontScaleRatio
        }
        typeface = getTypeface(lsFontWeight)
    }

    private val forceResetRunnable = Runnable {
        if (!isWakingUp || dozingAmountChanging) return@Runnable
        var changed = false
        for (i in digitalRectAry.indices) {
            if (lsFontWeight != fontWeightAry[i]) {
                fontWeightAry[i] = lsFontWeight
                changed = true
            }
        }
        if (changed) invalidate()
    }

    private val diagHeartbeat = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            diagVsyncN++
            if (diagVsyncN >= 360) {
                diagHeartbeatRunning = false
            } else {
                Choreographer.getInstance().postFrameCallback(this)
            }
        }
    }

    init {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val dm = DisplayMetrics()
        wm.defaultDisplay.getMetrics(dm)
        screenWidth = dm.widthPixels
        screenHeight = dm.heightPixels
        for (i in 0 until ARY_LEN) {
            animatorsAry[i] = createAnimator(i)
        }
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val interactive = powerManager.isInteractive
        for (i in 0 until ARY_LEN) {
            fontWeightAry[i] = resolveStaticFontWeight(interactive)
        }
    }

    private fun getTypeface(weight: Int): Typeface {
        return typefaceCache.getOrPut(weight) {
            Typeface.Builder(context.assets, fontAssetPath)
                .setFontVariationSettings("'wght' $weight")
                .build()
        }
    }

    private fun resolveStaticFontWeight(interactive: Boolean): Int {
        return if (interactive || (CLOCKFACE_TRANSITION_ENABLED && !isClockFaceTransitionEnabled)) {
            lsFontWeight
        } else {
            aodFontWeight
        }
    }

    override fun drawClock(canvas: Canvas) {
        val time = timeStr
        if (time.isEmpty() || !TextUtils.isDigitsOnly(time)) return

        val doze = isDoze || isScreenOff
        if (curDozeState != doze) curDozeState = doze

        var clockOffset = resources.getDimension(R.dimen.clock_offset) * scaleRatio
        paint.textSize = fontSize * sizeScaleRatio
        if (isSnapshotClockView) {
            paint.textSize *= snapshotFontScaleRatio
        }

        val color = if (seedColor != null && !isSnapshotClockView) {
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
        paint.color = color

        val charWidths = FloatArray(time.length)
        var totalWidth = 0f
        for (i in time.indices) {
            paint.typeface = getTypeface(fontWeightAry[i])
            val w = paint.measureText(time[i].toString())
            charWidths[i] = w
            totalWidth += w
        }

        val fm = paint.fontMetrics
        val baseline = (height / 2.0f) - ((fm.top + fm.bottom) / 2.0f)
        if (isSnapshotClockView) {
            clockOffset = 0.0f
        }
        val drawY = baseline - clockOffset

        val indices = if (isWakingUp) time.indices.reversed() else time.indices
        var xPadding = getClockPaddingHorizontal()
        val rtl = resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL
        val centered = isAlignmentCenter()

        val firstIdx = if (isWakingUp) indices.last else indices.first
        val firstBounds = Rect()
        paint.typeface = getTypeface(fontWeightAry[firstIdx])
        paint.getTextBounds(time[firstIdx].toString(), 0, 1, firstBounds)
        val firstLeftOffset = firstBounds.left.toFloat()

        var cursorX = when {
            isSnapshotClockView || centered -> {
                val baseX = if (isWakingUp) (width / 2.0f) + (totalWidth / 2.0f) else (width - totalWidth) / 2.0f
                baseX - firstLeftOffset
            }
            rtl -> if (isWakingUp) width - xPadding else (width - xPadding) - totalWidth
            else -> {
                if (isWakingUp) xPadding += totalWidth
                xPadding - firstLeftOffset
            }
        }

        for (i in indices) {
            if (isWakingUp) {
                cursorX -= (charWidths[i] - 1.0f)
            }
            paint.typeface = getTypeface(fontWeightAry[i])
            val ch = time[i].toString()
            canvas.drawText(ch, cursorX, drawY, paint)
            setupRect(i, cursorX.toInt(), drawY.toInt(), ch)
            if (!isWakingUp) {
                cursorX += (charWidths[i] - 1.0f)
            }
        }
    }

    override fun onDozeAmountChanged(linear: Float, eased: Float) {
        if (!CLOCKFACE_TRANSITION_ENABLED || !isClockFaceTransitionEnabled) return
        if (isWakingUp && linear == 0.0f && !hasSeenWakeProgress) return

        dozingAmountChanging = true
        if (uiHandler.hasCallbacks(forceResetRunnable)) {
            uiHandler.removeCallbacks(forceResetRunnable)
        }
        if (isWakingUp && linear > 0.0f) {
            hasSeenWakeProgress = true
        }
        if (isWakingUp && linear == 0.0f && hasSeenWakeProgress) {
            for (i in digitalRectAry.indices) fontWeightAry[i] = lsFontWeight
            invalidate()
            return
        }
        if (!isWakingUp && linear > 0.99f) {
            for (i in digitalRectAry.indices) fontWeightAry[i] = aodFontWeight
            invalidate()
            return
        }

        val currentRadius = maxRadius * (1.0f - linear)
        for (i in digitalRectAry.indices) {
            val rect = digitalRectAry[i]
            val shouldStart = if (rect == null) {
                true
            } else if (isWakingUp) {
                circleIntersectsRect(tapPosition.x.toFloat(), tapPosition.y.toFloat(), currentRadius, rect)
            } else {
                circleNotFullyContainRect(tapPosition.x.toFloat(), tapPosition.y.toFloat(), currentRadius, rect)
            }
            if (shouldStart) {
                val anim = animatorsAry[i]
                if (anim != null && !anim.isRunning && !animatorsStartedAry[i]) {
                    startWeightAry[i] = fontWeightAry[i]
                    anim.start()
                    animatorsStartedAry[i] = true
                }
            }
        }
    }

    override fun onStartedWakingUp() {
        isWakingUp = true
        dozingAmountChanging = false
        uiHandler.postDelayed(forceResetRunnable, DELAY_CHECK_DURATION)
        hasSeenWakeProgress = false
    }

    private fun diagStartHeartbeat() {
        if (diagHeartbeatRunning) return
        diagHeartbeatRunning = true
        diagVsyncN = 0
        Choreographer.getInstance().postFrameCallback(diagHeartbeat)
    }

    override fun onStartedGoingToSleep(isKeyguardVisible: Boolean) {
        isWakingUp = false
        dozingAmountChanging = false
        diagStartHeartbeat()
        this.isKeyguardVisible = isKeyguardVisible
        if (!CLOCKFACE_TRANSITION_ENABLED || !isClockFaceTransitionEnabled || isKeyguardVisible) {
            return
        }
        for (i in 0 until ARY_LEN) {
            fontWeightAry[i] = aodFontWeight
        }
        invalidate()
    }

    override fun onWakefulnessStateChanged(isWakingUp: Boolean, tapPosition: Point) {
        this.isWakingUp = isWakingUp
        handleStateChange(isWakingUp, tapPosition, isKeyguardVisible)
    }

    private fun handleStateChange(wakingUp: Boolean, tapPos: Point, keyguardVisible: Boolean) {
        isWakingUp = wakingUp
        if (wakingUp) {
            hasSeenWakeProgress = false
        } else {
            diagStartHeartbeat()
        }
        animatorsStartedAry.fill(false)
        for (anim in animatorsAry) {
            if (anim?.isRunning == true) anim.cancel()
        }
        maxRadius = getMaxDistanceToCorners(
            tapPos.x.toFloat(),
            tapPos.y.toFloat(),
            screenWidth.toFloat(),
            screenHeight.toFloat(),
        ).toInt()
        tapPosition = tapPos
        isKeyguardVisible = keyguardVisible
    }

    fun getMaxDistanceToCorners(cx: Float, cy: Float, sw: Float, sh: Float): Float {
        val d1 = cx.toDouble().pow(2.0).toFloat() + cy.toDouble().pow(2.0).toFloat()
        val dx2 = (sw - cx).toDouble()
        val d2 = dx2.pow(2.0).toFloat() + cy.toDouble().pow(2.0).toFloat()
        val dy2 = (sh - cy).toDouble()
        val d3 = cx.toDouble().pow(2.0).toFloat() + dy2.pow(2.0).toFloat()
        val d4 = dx2.pow(2.0).toFloat() + dy2.pow(2.0).toFloat()
        return sqrt(max(max(d1, d2), max(d3, d4)))
    }

    private fun createAnimator(index: Int): ValueAnimator {
        return ValueAnimator.ofFloat(0.0f, 1.0f).apply {
            duration = eachAnimatorDuration.toLong()
            interpolator = PathInterpolator(0.6f, 0.0f, 0.2f, 1.0f)
            addUpdateListener { animator ->
                val f = animator.animatedValue as Float
                val startW = startWeightAry[index]
                val targetW = if (isWakingUp) lsFontWeight else aodFontWeight
                fontWeightAry[index] = (startW + ((targetW - startW) * f)).toInt()
                invalidate()
            }
        }
    }

    private fun setupRect(index: Int, x: Int, y: Int, digital: String) {
        if (index !in digitalRectAry.indices) return
        val rect = Rect()
        paint.getTextBounds(digital, 0, 1, rect)
        rect.offset(x, y)
        getLocationOnScreen(location)
        rect.offset(location[0], location[1])
        digitalRectAry[index] = rect
    }

    private fun checkRectWithCircle(
        cx: Float,
        cy: Float,
        radius: Float,
        rect: Rect,
        condition: (intersects: Boolean, fullyContained: Boolean) -> Boolean,
    ): Boolean {
        val dx = cx - cx.coerceIn(rect.left.toFloat(), rect.right.toFloat())
        val dy = cy - cy.coerceIn(rect.top.toFloat(), rect.bottom.toFloat())
        val intersects = sqrt((dx * dx) + (dy * dy)) <= radius
        val rSq = radius * radius
        val corners = listOf(
            rect.left.toFloat() to rect.top.toFloat(),
            rect.right.toFloat() to rect.top.toFloat(),
            rect.left.toFloat() to rect.bottom.toFloat(),
            rect.right.toFloat() to rect.bottom.toFloat(),
        )
        val fullyContained = corners.all { (x, y) ->
            val cdx = x - cx
            val cdy = y - cy
            (cdx * cdx) + (cdy * cdy) <= rSq
        }
        return condition(intersects, fullyContained)
    }

    fun circleIntersectsRect(cx: Float, cy: Float, radius: Float, rect: Rect): Boolean =
        checkRectWithCircle(cx, cy, radius, rect) { intersects, _ -> intersects }

    fun circleNotFullyContainRect(cx: Float, cy: Float, radius: Float, rect: Rect): Boolean =
        checkRectWithCircle(cx, cy, radius, rect) { _, fullyContained -> !fullyContained }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val interactive = powerManager.isInteractive
        for (i in animatorsAry.indices) {
            animatorsAry[i]?.cancel()
            animatorsAry[i] = createAnimator(i)
        }
        animatorsStartedAry.fill(false)
        for (i in 0 until ARY_LEN) {
            fontWeightAry[i] = resolveStaticFontWeight(interactive)
        }
    }

    override fun onClockFaceChanged(
        isCentered: Boolean,
        isNormalSize: Boolean,
        isClockFaceTransitionEnabled: Boolean,
    ) {
        super.onClockFaceChanged(isCentered, isNormalSize, isClockFaceTransitionEnabled)
        if (!CLOCKFACE_TRANSITION_ENABLED || isClockFaceTransitionEnabled) return
        var changed = false
        for (i in fontWeightAry.indices) {
            if (fontWeightAry[i] != lsFontWeight) {
                fontWeightAry[i] = lsFontWeight
                changed = true
            }
        }
        if (changed) invalidate()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        typefaceCache.clear()
        for (anim in animatorsAry) {
            anim?.cancel()
            anim?.removeAllListeners()
            anim?.removeAllUpdateListeners()
        }
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        if (!isSnapshotClockView &&
            visibility == View.INVISIBLE &&
            CLOCKFACE_TRANSITION_ENABLED &&
            isClockFaceTransitionEnabled &&
            !isKeyguardVisible &&
            !isWakingUp
        ) {
            for (i in 0 until ARY_LEN) {
                fontWeightAry[i] = aodFontWeight
            }
            invalidate()
        }
    }
}
