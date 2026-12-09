// File: app/src/main/java/com/quillora/novelwriter/ui/bookdetail/BookDetailComponents.kt
// Outline rows, corkboard scene card and the add/edit/delete dialogs for the book structure.

package com.quillora.novelwriter.ui.bookdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quillora.novelwriter.R
import com.quillora.novelwriter.domain.model.Chapter
import com.quillora.novelwriter.domain.model.ChapterStatus
import com.quillora.novelwriter.domain.model.Part
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.model.SceneStatus

@Composable
fun PartRowContent(
    part: Part,
    chapterCount: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    onAddChapter: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    dragHandle: @Composable () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onToggle) {
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowRight,
                contentDescription = stringResource(
                    if (expanded) R.string.content_description_collapse else R.string.content_description_expand
                ),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = part.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.bookdetail_chapter_count, chapterCount),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onAddChapter) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.bookdetail_add_chapter),
            )
        }
        IconButton(onClick = { menuExpanded = true }) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = stringResource(R.string.bookshelf_book_options),
            )
        }
        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.bookdetail_edit)) },
                onClick = {
                    menuExpanded = false
                    onEdit()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.dialog_delete)) },
                onClick = {
                    menuExpanded = false
                    onDelete()
                },
            )
        }
        dragHandle()
    }
}

@Composable
fun ChapterRowContent(
    chapter: Chapter,
    sceneCount: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    onAddScene: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    dragHandle: @Composable () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onToggle) {
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowRight,
                contentDescription = stringResource(
                    if (expanded) R.string.content_description_collapse else R.string.content_description_expand
                ),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = chapter.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(chapter.status.labelRes()) + " · " +
                    stringResource(R.string.bookdetail_scene_count, sceneCount),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onAddScene) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.bookdetail_add_scene),
            )
        }
        IconButton(onClick = { menuExpanded = true }) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = stringResource(R.string.bookshelf_book_options),
            )
        }
        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.bookdetail_edit)) },
                onClick = {
                    menuExpanded = false
                    onEdit()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.dialog_delete)) },
                onClick = {
                    menuExpanded = false
                    onDelete()
                },
            )
        }
        dragHandle()
    }
}

@Composable
fun SceneRowContent(
    scene: Scene,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    dragHandle: @Composable () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 48.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = scene.title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.bookdetail_words, scene.wordCount) + " · " +
                    stringResource(scene.sceneStatus.labelRes()) + " · " +
                    stringResource(
                        R.string.read_time_minutes,
                        com.quillora.novelwriter.core.utils.ReadingTime.minutesFor(scene.wordCount),
                    ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = { menuExpanded = true }) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = stringResource(R.string.bookshelf_book_options),
            )
        }
        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.bookdetail_edit)) },
                onClick = {
                    menuExpanded = false
                    onEdit()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.dialog_delete)) },
                onClick = {
                    menuExpanded = false
                    onDelete()
                },
            )
        }
        dragHandle()
    }
}

@Composable
fun SceneCard(
    scene: Scene,
    povName: String?,
    locationName: String?,
    onClick: () -> Unit,
    dragHandle: @Composable () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = scene.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                dragHandle()
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = povName ?: stringResource(R.string.editor_pov_none),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = locationName ?: stringResource(R.string.editor_location_none),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.bookdetail_words, scene.wordCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                StatusDot(status = scene.sceneStatus)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(scene.sceneStatus.labelRes()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun StatusDot(status: SceneStatus) {
    val color = when (status) {
        SceneStatus.IDEA -> MaterialTheme.colorScheme.surfaceVariant
        SceneStatus.OUTLINED -> MaterialTheme.colorScheme.outline
        SceneStatus.FIRST_DRAFT -> MaterialTheme.colorScheme.secondary
        SceneStatus.DRAFT -> MaterialTheme.colorScheme.outline
        SceneStatus.REVISED -> MaterialTheme.colorScheme.secondary
        SceneStatus.POLISHED -> MaterialTheme.colorScheme.tertiary
        SceneStatus.FINAL -> MaterialTheme.colorScheme.primary
    }
    Spacer(
        modifier = Modifier
            .size(8.dp)
            .background(color, CircleShape),
    )
}

@Composable
fun TitleDialog(
    titleRes: Int,
    initial: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(titleRes)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(
                enabled = text.isNotBlank(),
                onClick = { onConfirm(text.trim()) },
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

@Composable
fun ChapterEditDialog(
    initial: Chapter?,
    onDismiss: () -> Unit,
    onConfirm: (title: String, status: ChapterStatus, beatType: String?) -> Unit,
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var status by remember { mutableStateOf(initial?.status ?: ChapterStatus.OUTLINE) }
    var beatType by remember { mutableStateOf(initial?.beatType ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (initial == null) R.string.bookdetail_add_chapter else R.string.bookdetail_edit
                ),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.bookdetail_chapter_title_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.bookdetail_chapter_status),
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    ChapterStatus.entries.forEach { option ->
                        FilterChip(
                            selected = status == option,
                            onClick = { status = option },
                            label = { Text(stringResource(option.labelRes())) },
                        )
                    }
                }
                OutlinedTextField(
                    value = beatType,
                    onValueChange = { beatType = it },
                    label = { Text(stringResource(R.string.bookdetail_beat_type)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = { onConfirm(title.trim(), status, beatType.trim().ifBlank { null }) },
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

@Composable
fun ConfirmDeleteDialog(
    titleRes: Int,
    bodyRes: Int,
    bodyArg: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(titleRes)) },
        text = { Text(stringResource(bodyRes, bodyArg)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.dialog_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

fun ChapterStatus.labelRes(): Int = when (this) {
    ChapterStatus.OUTLINE -> R.string.chapter_status_outline
    ChapterStatus.DRAFT -> R.string.chapter_status_draft
    ChapterStatus.REVISED -> R.string.chapter_status_revised
    ChapterStatus.FINAL -> R.string.chapter_status_final
}

fun SceneStatus.labelRes(): Int = when (this) {
    SceneStatus.IDEA -> R.string.scene_status_idea
    SceneStatus.OUTLINED -> R.string.scene_status_outlined
    SceneStatus.FIRST_DRAFT -> R.string.scene_status_first_draft
    SceneStatus.DRAFT -> R.string.scene_status_draft
    SceneStatus.REVISED -> R.string.scene_status_revised
    SceneStatus.POLISHED -> R.string.scene_status_polished
    SceneStatus.FINAL -> R.string.scene_status_final
}
