package com.example.model

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs

object DeadlineFormatter {
    const val TWENTY_FOUR_HOURS_MILLIS: Long = 24L * 60L * 60L * 1000L
    private const val MINUTE_MILLIS: Long = 60L * 1000L
    private const val HOUR_MILLIS: Long = 60L * MINUTE_MILLIS
    private const val DAY_MILLIS: Long = 24L * HOUR_MILLIS

    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm · dd/MM/yyyy")

    fun computeStatus(assignment: Assignment, nowMillis: Long): DeadlineStatus {
        if (assignment.isCompleted) return DeadlineStatus.COMPLETED
        val diff = assignment.dueAtMillis - nowMillis
        return when {
            diff < 0L -> DeadlineStatus.OVERDUE
            diff < TWENTY_FOUR_HOURS_MILLIS -> DeadlineStatus.DUE_SOON
            else -> DeadlineStatus.UPCOMING
        }
    }

    /**
     * Sắp xếp danh sách: bài chưa hoàn thành lên trước (theo hạn gần nhất),
     * bài đã hoàn thành xếp sau (cũng theo hạn gần nhất).
     */
    fun sortAssignments(items: List<Assignment>): List<Assignment> {
        return items.sortedWith(
            compareBy<Assignment> { it.isCompleted }
                .thenBy { it.dueAtMillis }
                .thenByDescending { it.priority.sortOrder }
                .thenBy { it.createdAtMillis }
        )
    }

    /**
     * Lọc danh sách theo bộ lọc đang chọn và sắp xếp theo hạn gần nhất.
     */
    fun filterAndSort(
        items: List<Assignment>,
        filter: FilterType,
        nowMillis: Long
    ): List<Assignment> {
        val filtered = when (filter) {
            FilterType.TAT_CA -> items
            FilterType.CHUA_XONG -> items.filter { !it.isCompleted }
            FilterType.DA_XONG -> items.filter { it.isCompleted }
            FilterType.QUA_HAN -> items.filter { !it.isCompleted && it.dueAtMillis < nowMillis }
        }
        return sortAssignments(filtered)
    }

    fun formatDurationVietnamese(absDiffMillis: Long): String {
        val totalMinutes = absDiffMillis / MINUTE_MILLIS
        val days = absDiffMillis / DAY_MILLIS
        val hours = (absDiffMillis % DAY_MILLIS) / HOUR_MILLIS
        val minutes = (absDiffMillis % HOUR_MILLIS) / MINUTE_MILLIS

        return when {
            days > 0L && hours > 0L -> "$days ngày $hours giờ"
            days > 0L -> "$days ngày"
            hours > 0L && minutes > 0L -> "$hours giờ $minutes phút"
            hours > 0L -> "$hours giờ"
            totalMinutes > 0L -> "$totalMinutes phút"
            else -> "dưới 1 phút"
        }
    }

    fun formatRemainingLabel(assignment: Assignment, nowMillis: Long): String {
        if (assignment.isCompleted) return "Đã hoàn thành"
        val diff = assignment.dueAtMillis - nowMillis
        return when {
            diff < 0L -> "Quá hạn ${formatDurationVietnamese(abs(diff))}"
            diff < MINUTE_MILLIS -> "Đến hạn ngay bây giờ"
            else -> "Còn ${formatDurationVietnamese(diff)}"
        }
    }

    fun formatDate(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate().format(dateFormatter)
    }

    fun formatLocalDate(date: LocalDate): String = date.format(dateFormatter)

    fun formatTime(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(millis).atZone(zoneId).toLocalTime().format(timeFormatter)
    }

    fun formatLocalTime(time: LocalTime): String = time.format(timeFormatter)

    fun formatDueDateTime(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(millis).atZone(zoneId).format(dateTimeFormatter)
    }

    fun combineDateAndTime(
        date: LocalDate,
        time: LocalTime,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        return date.atTime(time).atZone(zoneId).toInstant().toEpochMilli()
    }

    fun millisToLocalDate(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): LocalDate {
        return Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
    }

    fun millisToLocalTime(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): LocalTime {
        return Instant.ofEpochMilli(millis).atZone(zoneId).toLocalTime()
    }

    /**
     * DatePicker của Material 3 dùng UTC midnight millis.
     */
    fun utcMillisToLocalDate(utcMillis: Long): LocalDate {
        return Instant.ofEpochMilli(utcMillis).atZone(ZoneId.of("UTC")).toLocalDate()
    }

    fun localDateToUtcMillis(date: LocalDate): Long {
        return date.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
    }
}
