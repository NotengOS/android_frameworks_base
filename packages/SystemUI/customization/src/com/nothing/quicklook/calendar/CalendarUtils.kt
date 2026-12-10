/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.quicklook.calendar

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.icu.text.SimpleDateFormat
import android.provider.CalendarContract
import android.text.format.DateFormat
import android.widget.RemoteViews
import com.android.systemui.customization.R
import java.util.Calendar
import java.util.Locale

object CalendarUtils {
    private const val DIFF_YEAR_SKELETON = "d/MMM/yyyy "
    private const val ONE_DAY_TIME_IN_MILLIS = 86400000L
    private const val OPEN_CALENDAR_EVENT_REQUEST_CODE = 101
    private const val SAME_DAY_SKELETON_12 = "hh:mm"
    private const val SAME_DAY_SKELETON_24 = "HH:mm"
    private const val SAME_YEAR_SKELETON = "d/MMM "

    @JvmStatic
    fun enterCalendarEventInterface(
        context: Context,
        remoteViews: RemoteViews,
        viewId: Int,
        data: CalendarSimpleData,
    ) {
        val intent = Intent("android.intent.action.VIEW").apply {
            setData(CalendarContract.Events.CONTENT_URI.buildUpon().appendPath("${data.id}").build())
            putExtra("beginTime", data.startTime)
            putExtra("endTime", data.endTime)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        remoteViews.setOnClickPendingIntent(
            viewId,
            PendingIntent.getActivity(
                context,
                OPEN_CALENDAR_EVENT_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ),
        )
    }

    @JvmStatic
    fun formatTime(timeMillis: Long, skeleton: String): String {
        return SimpleDateFormat(
            DateFormat.getBestDateTimePattern(Locale.getDefault(), skeleton),
            Locale.getDefault(),
        ).format(timeMillis)
    }

    @JvmStatic
    fun isSameYear(t1: Long, t2: Long): Boolean {
        val cal = Calendar.getInstance()
        cal.timeInMillis = t1
        val y1 = cal.get(Calendar.YEAR)
        cal.timeInMillis = t2
        return y1 == cal.get(Calendar.YEAR)
    }

    @JvmStatic
    fun isSameDay(t1: Long, t2: Long): Boolean {
        if (!isSameYear(t1, t2)) return false
        val cal = Calendar.getInstance()
        cal.timeInMillis = t1
        val d1 = cal.get(Calendar.DAY_OF_YEAR)
        cal.timeInMillis = t2
        return d1 == cal.get(Calendar.DAY_OF_YEAR)
    }

    @JvmStatic
    fun isNextDay(t1: Long, t2: Long): Boolean = isSameDay(t1 + ONE_DAY_TIME_IN_MILLIS, t2)

    @JvmStatic
    fun isPreDay(t1: Long, t2: Long): Boolean = isSameDay(t2 + ONE_DAY_TIME_IN_MILLIS, t1)

    private fun formatTime(context: Context, targetMillis: Long, nowMillis: Long): String {
        val skeleton =
            if (DateFormat.is24HourFormat(context)) SAME_DAY_SKELETON_24 else SAME_DAY_SKELETON_12
        return when {
            isSameDay(nowMillis, targetMillis) -> formatTime(targetMillis, skeleton)
            isNextDay(nowMillis, targetMillis) -> String.format(
                "%s %s",
                context.getString(R.string.quick_look_widget_calendar_tomorrow),
                formatTime(targetMillis, skeleton),
            )
            isPreDay(nowMillis, targetMillis) -> String.format(
                "%s %s",
                context.getString(R.string.quick_look_widget_calendar_yesterday),
                formatTime(targetMillis, skeleton),
            )
            isSameYear(targetMillis, nowMillis) -> formatTime(targetMillis, SAME_YEAR_SKELETON + skeleton)
            else -> formatTime(targetMillis, DIFF_YEAR_SKELETON + skeleton)
        }
    }

    @JvmStatic
    fun getCalenderWidgetTime(context: Context, data: CalendarSimpleData): String {
        val now = System.currentTimeMillis()
        val start = formatTime(context, data.startTime, now)
        var end = formatTime(context, data.endTime, now)
        if (isNextDay(now, data.startTime) && isNextDay(now, data.endTime)) {
            val tomorrowPrefix = String.format(
                "%s ",
                context.getString(R.string.quick_look_widget_calendar_tomorrow),
            )
            if (end.startsWith(tomorrowPrefix)) {
                end = end.replaceFirst(tomorrowPrefix, "")
            }
        }
        return "$start - $end"
    }

    @JvmStatic
    fun getCalendarDescription(context: Context, data: CalendarSimpleData): String {
        return when (data.eventStatus) {
            CalendarSimpleData.EVENT_STATUS_TO_BEGIN ->
                context.resources.getString(R.string.quick_look_widget_calendar_in_time, data.toBeginTime)
            CalendarSimpleData.EVENT_STATUS_NOW ->
                context.resources.getString(R.string.quick_look_widget_calendar_now)
            else -> ""
        }
    }
}
