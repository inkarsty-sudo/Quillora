// File: app/src/main/java/com/quillora/novelwriter/ui/editor/EditorComponents.kt
// Editor Pro building blocks: stats bar, find & replace, metadata sheet, snapshot history, character card.

package com.quillora.novelwriter.ui.editor

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import com.quillora.novelwriter.R
import com.quillora.novelwriter.domain.model.Character
import com.quillora.novelwriter.domain.model.SceneStatus
import com.quillora.novelwriter.domain.model.Snapshot
import com.quillora.novelwriter.ui.bookdetail.labelRes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsBar(
    words: Int,
    chars: Int,
    readingMinutes: Int,
    unsavedChanges: Boolean,
    onPreviousScene: (() -> Unit)? = null,
    onNextScene: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onPreviousScene != null) {
            IconButton(onClick = onPreviousScene) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = stringResource(R.string.editor_prev_scene),
                )
            }
        }
        if (onNextScene != null) {
            IconButton(onClick = onNextScene) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = stringResource(R.string.editor_next_scene),
                )
            }
        }
        Text(
            text = stringResource(R.string.editor_words, words),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = stringResource(R.string.editor_chars, chars),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = stringResource(R.string.editor_reading_time, readingMinutes),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(if (unsavedChanges) R.string.editor_unsaved else R.string.editor_saved),
            style = MaterialTheme.typography.labelMedium,
            color = if (unsavedChanges) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
fun FindReplaceDialog(
    find: String,
    replace: String,
    onFindChange: (String) -> Unit,
    onReplaceChange: (String) -> Unit,
    onReplaceAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.editor_find_replace)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = find,
                    onValueChange = onFindChange,
                    label = { Text(stringResource(R.string.editor_find_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = replace,
                    onValueChange = onReplaceChange,
                    label = { Text(stringResource(R.string.editor_replace_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = find.isNotEmpty(),
                onClick = onReplaceAll,
            ) {
                Text(stringResource(R.string.editor_replace_all))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetadataSheet(
    title: String,
    povCharacterId: String?,
    locationId: String?,
    storyDate: String?,
    sceneStatus: SceneStatus,
    goal: String?,
    conflict: String?,
    outcome: String?,
    characters: List<Character>,
    locationNames: List<Pair<String, String>>,
    onDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onPovChange: (String?) -> Unit,
    onLocationChange: (String?) -> Unit,
    onStoryDateChange: (String?) -> Unit,
    onStatusChange: (SceneStatus) -> Unit,
    onGoalChange: (String?) -> Unit,
    onConflictChange: (String?) -> Unit,
    onOutcomeChange: (String?) -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.editor_metadata),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text(stringResource(R.string.editor_title_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.editor_pov_label),
                style = MaterialTheme.typography.labelLarge,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                FilterChip(
                    selected = povCharacterId == null,
                    onClick = { onPovChange(null) },
                    label = { Text(stringResource(R.string.editor_pov_none)) },
                )
                characters.forEach { character ->
                    FilterChip(
                        selected = povCharacterId == character.id,
                        onClick = { onPovChange(character.id) },
                        label = { Text(character.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                }
            }
            Text(
                text = stringResource(R.string.editor_location_label),
                style = MaterialTheme.typography.labelLarge,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                FilterChip(
                    selected = locationId == null,
                    onClick = { onLocationChange(null) },
                    label = { Text(stringResource(R.string.editor_location_none)) },
                )
                locationNames.forEach { (id, name) ->
                    FilterChip(
                        selected = locationId == id,
                        onClick = { onLocationChange(id) },
                        label = { Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                }
            }
            OutlinedTextField(
                value = storyDate ?: "",
                onValueChange = { onStoryDateChange(it.ifBlank { null }) },
                label = { Text(stringResource(R.string.editor_story_date)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.editor_status_label),
                style = MaterialTheme.typography.labelLarge,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                SceneStatus.entries.forEach { status ->
                    FilterChip(
                        selected = sceneStatus == status,
                        onClick = { onStatusChange(status) },
                        label = { Text(stringResource(status.labelRes())) },
                    )
                }
            }
            OutlinedTextField(
                value = goal ?: "",
                onValueChange = { onGoalChange(it.ifBlank { null }) },
                label = { Text(stringResource(R.string.editor_goal)) },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = conflict ?: "",
                onValueChange = { onConflictChange(it.ifBlank { null }) },
                label = { Text(stringResource(R.string.editor_conflict)) },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = outcome ?: "",
                onValueChange = { onOutcomeChange(it.ifBlank { null }) },
                label = { Text(stringResource(R.string.editor_outcome)) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnapshotsSheet(
    snapshots: List<Snapshot>,
    onCreate: () -> Unit,
    onRestore: (String) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.editor_snapshots),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onCreate) {
                    Text(stringResource(R.string.editor_snapshot_create))
                }
            }
            if (snapshots.isEmpty()) {
                Text(
                    text = stringResource(R.string.editor_no_snapshots),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            snapshots.forEach { snapshot ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = snapshot.title,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = dateFormat.format(Date(snapshot.createdAt)) + " · " +
                                stringResource(
                                    R.string.bookdetail_words,
                                    com.quillora.novelwriter.core.utils.WordCounter.countWords(snapshot.content),
                                ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                        TextButton(onClick = { onRestore(snapshot.id) }) {
                            Text(stringResource(R.string.editor_snapshot_restore))
                        }
                        TextButton(onClick = { onDelete(snapshot.id) }) {
                            Text(stringResource(R.string.dialog_delete))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CharacterCardDialog(
    character: Character,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(character.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = character.role,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = character.appearance,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = character.traits,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = character.backstory,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}
