package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Assignment
import com.example.model.DeadlineFormatter
import com.example.model.DeadlineStatus
import com.example.model.Priority
import com.example.ui.theme.LocalDeadlineColors

@Composable
fun AssignmentCard(
    assignment: Assignment,
    nowMillis: Long,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalDeadlineColors.current
    val status = DeadlineFormatter.computeStatus(assignment, nowMillis)
    val isCompleted = status == DeadlineStatus.COMPLETED

    val targetBorderColor = when (status) {
        DeadlineStatus.OVERDUE -> semantic.overdueBorder
        DeadlineStatus.DUE_SOON -> semantic.dueSoonBorder
        DeadlineStatus.COMPLETED -> MaterialTheme.colorScheme.outlineVariant
        DeadlineStatus.UPCOMING -> MaterialTheme.colorScheme.outlineVariant
    }
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(220),
        label = "card_border_color"
    )
    val borderWidth = when (status) {
        DeadlineStatus.OVERDUE, DeadlineStatus.DUE_SOON -> 1.8.dp
        else -> 1.dp
    }

    val targetCardBg = when (status) {
        DeadlineStatus.COMPLETED -> MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
        else -> MaterialTheme.colorScheme.surface
    }
    val cardBg by animateColorAsState(
        targetValue = targetCardBg,
        animationSpec = tween(220),
        label = "card_bg_color"
    )

    val contentAlpha = if (isCompleted) 0.55f else 1f
    val textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None

    val statusBadgeBg: Color
    val statusBadgeFg: Color
    val statusIcon = when (status) {
        DeadlineStatus.OVERDUE -> {
            statusBadgeBg = semantic.overdueContainer
            statusBadgeFg = semantic.overdueOnContainer
            Icons.Rounded.ErrorOutline
        }
        DeadlineStatus.DUE_SOON -> {
            statusBadgeBg = semantic.dueSoonContainer
            statusBadgeFg = semantic.dueSoonOnContainer
            Icons.Rounded.WarningAmber
        }
        DeadlineStatus.COMPLETED -> {
            statusBadgeBg = semantic.completedContainer
            statusBadgeFg = semantic.completedOnContainer
            Icons.Outlined.CheckCircle
        }
        DeadlineStatus.UPCOMING -> {
            statusBadgeBg = MaterialTheme.colorScheme.surfaceVariant
            statusBadgeFg = MaterialTheme.colorScheme.onSurfaceVariant
            Icons.Outlined.Schedule
        }
    }

    val priorityBg: Color
    val priorityFg: Color
    when (assignment.priority) {
        Priority.THAP -> {
            priorityBg = semantic.priorityLowBg
            priorityFg = semantic.priorityLowFg
        }
        Priority.VUA -> {
            priorityBg = semantic.priorityMedBg
            priorityFg = semantic.priorityMedFg
        }
        Priority.CAO -> {
            priorityBg = semantic.priorityHighBg
            priorityFg = semantic.priorityHighFg
        }
    }

    val remainingText = DeadlineFormatter.formatRemainingLabel(assignment, nowMillis)
    val dueDateTimeText = DeadlineFormatter.formatDueDateTime(assignment.dueAtMillis)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("assignment_card_${assignment.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(borderWidth, borderColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isCompleted) 0.dp else 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Completion toggle button (guaranteed >= 48dp touch target)
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.testTag("toggle_complete_${assignment.id}")
                ) {
                    Icon(
                        imageVector = if (isCompleted) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.RadioButtonUnchecked
                        },
                        contentDescription = stringResource(
                            if (isCompleted) R.string.action_mark_undone else R.string.action_mark_done
                        ),
                        tint = when (status) {
                            DeadlineStatus.COMPLETED -> semantic.completedAccent
                            DeadlineStatus.OVERDUE -> semantic.overdueBorder
                            DeadlineStatus.DUE_SOON -> semantic.dueSoonBorder
                            DeadlineStatus.UPCOMING -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Title, subject, priority
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onEdit)
                        .padding(top = 10.dp, end = 4.dp, bottom = 4.dp)
                        .alpha(contentAlpha)
                ) {
                    Text(
                        text = assignment.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = textDecoration
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Book,
                                contentDescription = stringResource(R.string.cd_subject_icon),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = assignment.subject.ifBlank {
                                    stringResource(R.string.subject_unspecified)
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    textDecoration = textDecoration
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Priority pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(priorityBg)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = stringResource(assignment.priority.labelRes),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = priorityFg,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Edit & Delete actions (unsized IconButtons preserve 48dp touch targets)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_button_${assignment.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.action_edit),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_button_${assignment.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = if (isCompleted) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                semantic.overdueBorder.copy(alpha = 0.85f)
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Footer row: exact due date/time + remaining time badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp, end = 10.dp)
                    .alpha(if (isCompleted) 0.7f else 1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = dueDateTimeText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        textDecoration = textDecoration
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = CircleShape,
                    color = statusBadgeBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = statusBadgeFg,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = remainingText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = statusBadgeFg,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
