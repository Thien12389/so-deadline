package com.example.model

import androidx.annotation.StringRes
import com.example.R

/**
 * Mức độ ưu tiên của bài tập.
 */
enum class Priority(
    val storageKey: String,
    @StringRes val labelRes: Int,
    val sortOrder: Int
) {
    THAP(storageKey = "LOW", labelRes = R.string.priority_low, sortOrder = 0),
    VUA(storageKey = "MEDIUM", labelRes = R.string.priority_medium, sortOrder = 1),
    CAO(storageKey = "HIGH", labelRes = R.string.priority_high, sortOrder = 2);

    companion object {
        fun fromStorageKey(key: String?): Priority =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: VUA
    }
}

/**
 * Bộ lọc hiển thị danh sách bài tập.
 */
enum class FilterType(@StringRes val labelRes: Int) {
    TAT_CA(R.string.filter_all),
    CHUA_XONG(R.string.filter_pending),
    DA_XONG(R.string.filter_completed),
    QUA_HAN(R.string.filter_overdue)
}

/**
 * Chế độ giao diện sáng / tối / theo hệ thống.
 */
enum class ThemeMode(val storageKey: String) {
    SYSTEM("SYSTEM"),
    LIGHT("LIGHT"),
    DARK("DARK");

    companion object {
        fun fromStorageKey(key: String?): ThemeMode =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: SYSTEM
    }
}

/**
 * Trạng thái hạn nộp của bài tập tại thời điểm hiện tại.
 */
enum class DeadlineStatus {
    COMPLETED,
    OVERDUE,
    DUE_SOON, // Còn dưới 24 giờ và chưa quá hạn
    UPCOMING
}

/**
 * Mô hình dữ liệu một bài tập / deadline.
 */
data class Assignment(
    val id: String,
    val title: String,
    val subject: String,
    val dueAtMillis: Long,
    val priority: Priority,
    val isCompleted: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)
