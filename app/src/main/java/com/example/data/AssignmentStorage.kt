package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.Assignment
import com.example.model.Priority
import com.example.model.ThemeMode
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Lưu trữ toàn bộ dữ liệu offline bằng SharedPreferences dưới dạng chuỗi JSON
 * (sử dụng org.json có sẵn trong Android SDK, không dùng Room hay thư viện ngoài).
 */
class AssignmentStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadAssignments(): List<Assignment> {
        val rawJson = prefs.getString(KEY_ASSIGNMENTS_JSON, null)
        return decodeAssignmentsJson(rawJson)
    }

    fun saveAssignments(assignments: List<Assignment>) {
        val json = encodeAssignmentsJson(assignments)
        prefs.edit().putString(KEY_ASSIGNMENTS_JSON, json).apply()
    }

    fun loadThemeMode(): ThemeMode {
        val raw = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.storageKey)
        return ThemeMode.fromStorageKey(raw)
    }

    fun saveThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.storageKey).apply()
    }

    companion object {
        private const val PREFS_NAME = "so_deadline_prefs"
        private const val KEY_ASSIGNMENTS_JSON = "assignments_json"
        private const val KEY_THEME_MODE = "theme_mode"

        internal fun encodeAssignmentsJson(assignments: List<Assignment>): String {
            val array = JSONArray()
            for (item in assignments) {
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("subject", item.subject)
                    put("dueAtMillis", item.dueAtMillis)
                    put("priority", item.priority.storageKey)
                    put("isCompleted", item.isCompleted)
                    put("createdAtMillis", item.createdAtMillis)
                }
                array.put(obj)
            }
            return array.toString()
        }

        internal fun decodeAssignmentsJson(rawJson: String?): List<Assignment> {
            if (rawJson.isNullOrBlank()) return emptyList()
            return try {
                val array = JSONArray(rawJson)
                buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        val title = obj.optString("title", "").trim()
                        if (title.isEmpty()) continue
                        val id = obj.optString("id", "").ifBlank { UUID.randomUUID().toString() }
                        val dueAt = obj.optLong("dueAtMillis", System.currentTimeMillis())
                        val createdAt = obj.optLong("createdAtMillis", dueAt)
                        add(
                            Assignment(
                                id = id,
                                title = title,
                                subject = obj.optString("subject", "").trim(),
                                dueAtMillis = dueAt,
                                priority = Priority.fromStorageKey(obj.optString("priority", null)),
                                isCompleted = obj.optBoolean("isCompleted", false),
                                createdAtMillis = createdAt
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                // Nếu chuỗi JSON bị lỗi, không làm crash ứng dụng.
                emptyList()
            }
        }
    }
}
