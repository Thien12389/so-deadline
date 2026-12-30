package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AssignmentCard
import com.example.ui.components.AssignmentEditorSheet
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SummaryHeader
import kotlinx.coroutines.launch

@Composable
fun DeadlineScreen(
    viewModel: DeadlineViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun handleEvent(event: DeadlineEvent) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            when (event) {
                DeadlineEvent.Added -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_added),
                        duration = SnackbarDuration.Short
                    )
                }
                DeadlineEvent.Updated -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_updated),
                        duration = SnackbarDuration.Short
                    )
                }
                is DeadlineEvent.ToggledCompletion -> {
                    val msgRes = if (event.isCompleted) {
                        R.string.snackbar_completed
                    } else {
                        R.string.snackbar_reopened
                    }
                    snackbarHostState.showSnackbar(
                        message = context.getString(msgRes, event.title),
                        duration = SnackbarDuration.Short
                    )
                }
                is DeadlineEvent.Deleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_deleted, event.assignment.title),
                        actionLabel = context.getString(R.string.action_undo),
                        duration = SnackbarDuration.Long
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.undoLastDelete()
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = viewModel::openAddEditor,
                shape = RoundedCornerShape(18.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_assignment_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.action_add)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val visibleItems = uiState.visibleAssignments

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .testTag("deadline_list"),
                contentPadding = PaddingValues(bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "summary_header") {
                    SummaryHeader(
                        uiState = uiState,
                        onSelectFilter = viewModel::selectFilter,
                        onCycleTheme = viewModel::cycleThemeMode
                    )
                }

                if (visibleItems.isEmpty()) {
                    item(key = "empty_state") {
                        AnimatedContent(
                            targetState = uiState.selectedFilter,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "empty_state_transition"
                        ) { filter ->
                            EmptyStateView(filter = filter)
                        }
                    }
                } else {
                    items(
                        items = visibleItems,
                        key = { it.id }
                    ) { assignment ->
                        AssignmentCard(
                            assignment = assignment,
                            nowMillis = uiState.nowMillis,
                            onToggleComplete = {
                                handleEvent(viewModel.toggleCompletion(assignment))
                            },
                            onEdit = { viewModel.openEditEditor(assignment) },
                            onDelete = { viewModel.requestDelete(assignment) },
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .animateItem()
                        )
                    }
                }
            }
        }
    }

    // Add / Edit bottom sheet (state lives in ViewModel so rotation preserves input)
    uiState.editorState?.let { editor ->
        AssignmentEditorSheet(
            editorState = editor,
            onTitleChange = viewModel::updateEditorTitle,
            onSubjectChange = viewModel::updateEditorSubject,
            onDateSelected = viewModel::updateEditorDate,
            onTimeSelected = viewModel::updateEditorTime,
            onPrioritySelected = viewModel::updateEditorPriority,
            onSave = {
                viewModel.saveEditor()?.let(::handleEvent)
            },
            onDismiss = viewModel::dismissEditor
        )
    }

    // Delete confirmation dialog
    uiState.deleteCandidate?.let { candidate ->
        DeleteConfirmDialog(
            assignment = candidate,
            onConfirm = {
                viewModel.confirmDelete()?.let(::handleEvent)
            },
            onDismiss = viewModel::dismissDelete
        )
    }
}
