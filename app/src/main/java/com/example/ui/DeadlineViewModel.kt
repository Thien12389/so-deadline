package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AssignmentStorage
import com.example.model.Assignment
import com.example.model.DeadlineFormatter
import com.example.model.FilterType
import com.example.model.Priority
import com.example.model.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

/**
 * Trạng thái form thêm / sửa bài tập. Đặt trong ViewModel để không mất dữ liệu khi xoay màn hình.
 */
data class AssignmentEditorState(
    val editingId: String? = null,
    val title: String = "",
    val subject: String = "",
    val dueDate: LocalDate = LocalDate.now().plusDays(1),
    val dueTime: LocalTime = LocalTime.of(23, 59),
    val priority: Priority = Priority.VUA,
    val showTitleError: Boolean = false
) {
    val isEditing: Boolean get() = editingId != null
}

/**
 * Toàn bộ trạng thái giao diện của màn hình chính.
 */
data class DeadlineUiState(
    val assignments: List<Assignment> = emptyList(),
    val selectedFilter: FilterType = FilterType.TAT_CA,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val nowMillis: Long = System.currentTimeMillis(),
    val editorState: AssignmentEditorState? = null,
    val deleteCandidate: Assignment? = null
) {
    val pendingCount: Int get() = assignments.count { !it.isCompleted }
    val completedCount: Int get() = assignments.count { it.isCompleted }
    val overdueCount: Int get() = assignments.count { !it.isCompleted && it.dueAtMillis < nowMillis }
    val totalCount: Int get() = assignments.size

    val visibleAssignments: List<Assignment>
        get() = DeadlineFormatter.filterAndSort(assignments, selectedFilter, nowMillis)

    fun countForFilter(filter: FilterType): Int = when (filter) {
        FilterType.TAT_CA -> totalCount
        FilterType.CHUA_XONG -> pendingCount
        FilterType.DA_XONG -> completedCount
        FilterType.QUA_HAN -> overdueCount
    }
}

sealed interface DeadlineEvent {
    data object Added : DeadlineEvent
    data object Updated : DeadlineEvent
    data class Deleted(val assignment: Assignment) : DeadlineEvent
    data class ToggledCompletion(val title: String, val isCompleted: Boolean) : DeadlineEvent
}

class DeadlineViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = AssignmentStorage(application)

    private val _uiState = MutableStateFlow(
        DeadlineUiState(
            assignments = storage.loadAssignments(),
            themeMode = storage.loadThemeMode(),
            nowMillis = System.currentTimeMillis()
        )
    )
    val uiState: StateFlow<DeadlineUiState> = _uiState.asStateFlow()

    private val _lastDeleted = MutableStateFlow<Assignment?>(null)

    init {
        // Cập nhật đồng hồ mỗi 30 giây để thời gian còn lại & trạng thái quá hạn luôn chính xác.
        viewModelScope.launch {
            while (isActive) {
                delay(30_000L)
                _uiState.update { it.copy(nowMillis = System.currentTimeMillis()) }
            }
        }
    }

    fun selectFilter(filter: FilterType) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun cycleThemeMode() {
        val current = _uiState.value.themeMode
        val next = when (current) {
            ThemeMode.SYSTEM -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.SYSTEM
        }
        storage.saveThemeMode(next)
        _uiState.update { it.copy(themeMode = next) }
    }

    fun openAddEditor() {
        val defaultDate = LocalDate.now().plusDays(1)
        _uiState.update {
            it.copy(
                editorState = AssignmentEditorState(
                    editingId = null,
                    title = "",
                    subject = "",
                    dueDate = defaultDate,
                    dueTime = LocalTime.of(23, 59),
                    priority = Priority.VUA,
                    showTitleError = false
                )
            )
        }
    }

    fun openEditEditor(assignment: Assignment) {
        _uiState.update {
            it.copy(
                editorState = AssignmentEditorState(
                    editingId = assignment.id,
                    title = assignment.title,
                    subject = assignment.subject,
                    dueDate = DeadlineFormatter.millisToLocalDate(assignment.dueAtMillis),
                    dueTime = DeadlineFormatter.millisToLocalTime(assignment.dueAtMillis),
                    priority = assignment.priority,
                    showTitleError = false
                )
            )
        }
    }

    fun dismissEditor() {
        _uiState.update { it.copy(editorState = null) }
    }

    fun updateEditorTitle(value: String) {
        _uiState.update { state ->
            val editor = state.editorState ?: return@update state
            state.copy(
                editorState = editor.copy(
                    title = value,
                    showTitleError = if (value.isNotBlank()) false else editor.showTitleError
                )
            )
        }
    }

    fun updateEditorSubject(value: String) {
        _uiState.update { state ->
            val editor = state.editorState ?: return@update state
            state.copy(editorState = editor.copy(subject = value))
        }
    }

    fun updateEditorDate(date: LocalDate) {
        _uiState.update { state ->
            val editor = state.editorState ?: return@update state
            state.copy(editorState = editor.copy(dueDate = date))
        }
    }

    fun updateEditorTime(time: LocalTime) {
        _uiState.update { state ->
            val editor = state.editorState ?: return@update state
            state.copy(editorState = editor.copy(dueTime = time))
        }
    }

    fun updateEditorPriority(priority: Priority) {
        _uiState.update { state ->
            val editor = state.editorState ?: return@update state
            state.copy(editorState = editor.copy(priority = priority))
        }
    }

    fun saveEditor(): DeadlineEvent? {
        val editor = _uiState.value.editorState ?: return null
        val trimmedTitle = editor.title.trim()
        if (trimmedTitle.isEmpty()) {
            _uiState.update { state ->
                state.copy(editorState = editor.copy(showTitleError = true))
            }
            return null
        }

        val trimmedSubject = editor.subject.trim()
        val dueAtMillis = DeadlineFormatter.combineDateAndTime(editor.dueDate, editor.dueTime)
        val now = System.currentTimeMillis()
        val event: DeadlineEvent

        val updatedList = if (editor.editingId != null) {
            event = DeadlineEvent.Updated
            _uiState.value.assignments.map { existing ->
                if (existing.id == editor.editingId) {
                    existing.copy(
                        title = trimmedTitle,
                        subject = trimmedSubject,
                        dueAtMillis = dueAtMillis,
                        priority = editor.priority
                    )
                } else {
                    existing
                }
            }
        } else {
            event = DeadlineEvent.Added
            _uiState.value.assignments + Assignment(
                id = UUID.randomUUID().toString(),
                title = trimmedTitle,
                subject = trimmedSubject,
                dueAtMillis = dueAtMillis,
                priority = editor.priority,
                isCompleted = false,
                createdAtMillis = now
            )
        }

        storage.saveAssignments(updatedList)
        _uiState.update {
            it.copy(
                assignments = updatedList,
                editorState = null,
                nowMillis = now
            )
        }
        return event
    }

    fun toggleCompletion(assignment: Assignment): DeadlineEvent {
        val newCompleted = !assignment.isCompleted
        val updatedList = _uiState.value.assignments.map { item ->
            if (item.id == assignment.id) item.copy(isCompleted = newCompleted) else item
        }
        storage.saveAssignments(updatedList)
        _uiState.update {
            it.copy(
                assignments = updatedList,
                nowMillis = System.currentTimeMillis()
            )
        }
        return DeadlineEvent.ToggledCompletion(assignment.title, newCompleted)
    }

    fun requestDelete(assignment: Assignment) {
        _uiState.update { it.copy(deleteCandidate = assignment) }
    }

    fun dismissDelete() {
        _uiState.update { it.copy(deleteCandidate = null) }
    }

    fun confirmDelete(): DeadlineEvent.Deleted? {
        val target = _uiState.value.deleteCandidate ?: return null
        val updatedList = _uiState.value.assignments.filterNot { it.id == target.id }
        _lastDeleted.value = target
        storage.saveAssignments(updatedList)
        _uiState.update {
            it.copy(
                assignments = updatedList,
                deleteCandidate = null,
                nowMillis = System.currentTimeMillis()
            )
        }
        return DeadlineEvent.Deleted(target)
    }

    fun undoLastDelete() {
        val item = _lastDeleted.value ?: return
        _lastDeleted.value = null
        val current = _uiState.value.assignments
        if (current.any { it.id == item.id }) return
        val updatedList = current + item
        storage.saveAssignments(updatedList)
        _uiState.update {
            it.copy(
                assignments = updatedList,
                nowMillis = System.currentTimeMillis()
            )
        }
    }
}
