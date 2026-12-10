/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.quicklook.calendar

import android.database.Cursor
import android.text.TextUtils
import android.util.Log
import java.util.Objects

class CalendarSimpleData(
    val id: Long = 0L,
    val title: String? = null,
    val startTime: Long = 0L,
    val endTime: Long = 0L,
    val location: String? = null,
) {
    constructor() : this(0L, null, 0L, 0L, null)

    val toBeginTime: Long
        get() = (startTime / 60000) - (System.currentTimeMillis() / 60000)

    val eventStatus: Int
        get() {
            val begin = toBeginTime
            if (begin > 20) return EVENT_STATUS_TO_SCHEDULE
            if (begin > 0) return EVENT_STATUS_TO_BEGIN
            return if (begin > -10) EVENT_STATUS_NOW else EVENT_STATUS_END
        }

    val isEventVisible: Boolean
        get() {
            val status = eventStatus
            return status == EVENT_STATUS_TO_BEGIN || status == EVENT_STATUS_NOW
        }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        other as CalendarSimpleData
        return id == other.id &&
            TextUtils.equals(title, other.title) &&
            startTime == other.startTime &&
            endTime == other.endTime &&
            TextUtils.equals(location, other.location)
    }

    override fun hashCode(): Int {
        return Objects.hash(id, title, startTime, endTime, location)
    }

    companion object {
        private const val TAG = "CalendarSimpleData"
        const val EVENT_STATUS_TO_SCHEDULE = 0
        const val EVENT_STATUS_TO_BEGIN = 1
        const val EVENT_STATUS_NOW = 2
        const val EVENT_STATUS_END = 3

        @JvmStatic
        fun buildDataFromCursor(cursor: Cursor?): CalendarSimpleData? {
            Log.d(TAG, "cursor $cursor")
            if (cursor == null || cursor.count <= 0) {
                return null
            }
            Log.d(TAG, "getCount ${cursor.count}")
            val id = cursor.getLong(cursor.getColumnIndex("event_id"))
            val title = cursor.getString(cursor.getColumnIndex("title"))
            val location = cursor.getString(cursor.getColumnIndex("eventLocation"))
            val begin = cursor.getLong(cursor.getColumnIndex("begin"))
            val end = cursor.getLong(cursor.getColumnIndex("end"))
            Log.d(
                TAG,
                "Next calendar event is loaded. id = $id, title = $title, location = $location, dtStart = $begin, dtEnd = $end",
            )
            return CalendarSimpleData(id, title, begin, end, location)
        }
    }
}
