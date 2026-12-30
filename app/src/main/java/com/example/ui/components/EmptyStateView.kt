package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FilterType
import com.example.ui.theme.LocalDeadlineColors

@Composable
fun EmptyStateView(
    filter: FilterType,
    modifier: Modifier = Modifier
) {
    val semantic = LocalDeadlineColors.current

    val icon = when (filter) {
        FilterType.TAT_CA -> Icons.Rounded.MenuBook
        FilterType.CHUA_XONG -> Icons.Rounded.AssignmentTurnedIn
        FilterType.DA_XONG -> Icons.Rounded.CheckCircleOutline
        FilterType.QUA_HAN -> Icons.Rounded.Verified
    }
    val tint = when (filter) {
        FilterType.TAT_CA -> MaterialTheme.colorScheme.primary
        FilterType.CHUA_XONG -> semantic.completedAccent
        FilterType.DA_XONG -> MaterialTheme.colorScheme.onSurfaceVariant
        FilterType.QUA_HAN -> semantic.completedAccent
    }
    val bg = when (filter) {
        FilterType.TAT_CA -> MaterialTheme.colorScheme.primaryContainer
        FilterType.CHUA_XONG -> semantic.completedContainer
        FilterType.DA_XONG -> MaterialTheme.colorScheme.surfaceVariant
        FilterType.QUA_HAN -> semantic.completedContainer
    }
    val titleRes = when (filter) {
        FilterType.TAT_CA -> R.string.empty_all_title
        FilterType.CHUA_XONG -> R.string.empty_pending_title
        FilterType.DA_XONG -> R.string.empty_completed_title
        FilterType.QUA_HAN -> R.string.empty_overdue_title
    }
    val descRes = when (filter) {
        FilterType.TAT_CA -> R.string.empty_all_desc
        FilterType.CHUA_XONG -> R.string.empty_pending_desc
        FilterType.DA_XONG -> R.string.empty_completed_desc
        FilterType.QUA_HAN -> R.string.empty_overdue_desc
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp)
            .testTag("empty_state_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(R.string.cd_empty_illustration),
                tint = tint,
                modifier = Modifier.size(44.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(descRes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
