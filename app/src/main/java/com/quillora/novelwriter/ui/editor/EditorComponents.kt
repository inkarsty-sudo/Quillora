// File: app/src/main/java/com/quillora/novelwriter/ui/editor/EditorComponents.kt
// Editor building blocks: stats bar, dialogs, metadata sheet, workspace tabs, floating toolbar.
// Editor Pro building blocks: stats bar, find & replace, metadata sheet, snapshot history, character card.

package com.quillora.novelwriter.ui.editor

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.KeyboardTab
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.rememberPressScale
import com.quillora.novelwriter.domain.model.Character
import com.quillora.novelwriter.domain.model.EditorFontFamily
import com.quillora.novelwriter.domain.model.EditorPrefs
import com.quillora.novelwriter.domain.model.Location
import com.quillora.novelwriter.domain.model.Scene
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
        StatChip(stringResource(R.string.editor_words, words))
        Spacer(modifier = Modifier.width(8.dp))
        StatChip(stringResource(R.string.editor_chars, chars))
        Spacer(modifier = Modifier.width(8.dp))
        StatChip(stringResource(R.string.editor_reading_time, readingMinutes))
        Spacer(modifier = Modifier.weight(1f))
        val saveTint by androidx.compose.animation.animateColorAsState(
            targetValue = if (unsavedChanges) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            animationSpec = tween(280, easing = com.quillora.novelwriter.ui.components.EmphasizedDecelerate),
            label = "saveTint",
        )
        androidx.compose.animation.Crossfade(
            targetState = unsavedChanges,
            animationSpec = tween(260, easing = com.quillora.novelwriter.ui.components.EmphasizedDecelerate),
            label = "saveState",
        ) { unsaved ->
            Text(
                text = stringResource(if (unsaved) R.string.editor_unsaved else R.string.editor_saved),
                style = MaterialTheme.typography.labelMedium,
                color = saveTint,
            )
        }
    }
}

@Composable
private fun StatChip(text: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .animateContentSize(
                animationSpec = tween(240, easing = com.quillora.novelwriter.ui.components.EmphasizedDecelerate),
            )
            .clip(RoundedCornerShape(14.dp))
            .background(com.quillora.novelwriter.core.theme.StageColors.Chip)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = com.quillora.novelwriter.core.theme.StageColors.Body,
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
    notes: String,
    characters: List<Character>,
    participatingCharacterIds: List<String>,
    locationNames: List<Pair<String, String>>,
    onDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onPovChange: (String?) -> Unit,
    onParticipationChange: (List<String>) -> Unit,
    onLocationChange: (String?) -> Unit,
    onStoryDateChange: (String?) -> Unit,
    onStatusChange: (SceneStatus) -> Unit,
    onGoalChange: (String?) -> Unit,
    onConflictChange: (String?) -> Unit,
    onOutcomeChange: (String?) -> Unit,
    onNotesChange: (String) -> Unit,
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
                text = stringResource(R.string.editor_characters_label),
                style = MaterialTheme.typography.labelLarge,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                characters.forEach { character ->
                    val selected = character.id in participatingCharacterIds
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onParticipationChange(
                                if (selected) {
                                    participatingCharacterIds - character.id
                                } else {
                                    participatingCharacterIds + character.id
                                }
                            )
                        },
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
            OutlinedTextField(
                value = notes,
                onValueChange = onNotesChange,
                label = { Text(stringResource(R.string.editor_notes)) },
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

@Composable
fun LocationCardDialog(
    location: Location,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(location.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = listOfNotNull(location.type, location.climate).joinToString(" · "),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = location.description,
                    style = MaterialTheme.typography.bodyMedium,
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

@Composable
fun AccessoryToolbar(
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onInsert: (String) -> Unit,
    onTab: () -> Unit,
    onBold: () -> Unit = {},
    onItalic: () -> Unit = {},
    onImage: (() -> Unit)? = null,
) {
    val appear = remember {
        androidx.compose.animation.core.MutableTransitionState(false).apply { targetState = true }
    }
    androidx.compose.animation.AnimatedVisibility(
        visibleState = appear,
        enter = androidx.compose.animation.fadeIn(
            tween(300, easing = com.quillora.novelwriter.ui.components.EmphasizedDecelerate),
        ) + androidx.compose.animation.slideInVertically(
            animationSpec = tween(320, easing = com.quillora.novelwriter.ui.components.EmphasizedDecelerate),
            initialOffsetY = { it / 2 },
        ),
    ) {
    androidx.compose.material3.Surface(
        shape = androidx.compose.foundation.shape.CircleShape,
        color = com.quillora.novelwriter.core.theme.StageColors.Pill,
        shadowElevation = 8.dp,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        ToolbarButton(
            icon = Icons.AutoMirrored.Filled.Undo,
            description = stringResource(R.string.editor_toolbar_undo),
            onClick = onUndo,
        )
        ToolbarButton(
            icon = Icons.AutoMirrored.Filled.Redo,
            description = stringResource(R.string.editor_toolbar_redo),
            onClick = onRedo,
        )
        ToolbarButton(
            label = "B",
            description = stringResource(R.string.editor_toolbar_bold),
            onClick = onBold,
        )
        ToolbarButton(
            label = "I",
            description = stringResource(R.string.editor_toolbar_italic),
            onClick = onItalic,
        )
        ToolbarButton(
            label = "—",
            description = stringResource(R.string.editor_toolbar_em_dash),
            onClick = { onInsert("—") },
        )
        ToolbarButton(
            label = "–",
            description = stringResource(R.string.editor_toolbar_en_dash),
            onClick = { onInsert("–") },
        )
        ToolbarButton(
            label = "“ ”",
            description = stringResource(R.string.editor_toolbar_quotes),
            onClick = { onInsert("“”") },
        )
        ToolbarButton(
            label = "*",
            description = stringResource(R.string.editor_toolbar_scene_break),
            onClick = { onInsert("\n\n*\n\n") },
        )
        ToolbarButton(
            label = "***",
            description = stringResource(R.string.editor_toolbar_scene_break),
            onClick = { onInsert("\n\n***\n\n") },
        )
        ToolbarButton(
            label = "@",
            description = stringResource(R.string.editor_mention_title),
            onClick = { onInsert("@") },
        )
        ToolbarButton(
            label = "H",
            description = stringResource(R.string.editor_formatting),
            onClick = { onInsert("\n## ") },
        )
        ToolbarButton(
            label = "\u201C",
            description = stringResource(R.string.editor_toolbar_quotes),
            onClick = { onInsert("\n> ") },
        )
        ToolbarButton(
            label = "\u2022",
            description = stringResource(R.string.editor_formatting),
            onClick = { onInsert("\n- ") },
        )
        ToolbarButton(
            label = "\u25A3",
            description = stringResource(R.string.editor_insert_image),
            onClick = { onImage?.invoke() ?: onInsert("![]( )") },
        )
        ToolbarButton(
            icon = Icons.AutoMirrored.Filled.KeyboardTab,
            description = stringResource(R.string.editor_toolbar_tab),
            onClick = onTab,
        )
    }
    }
    }
}

/** Workspace tab strip: jump between editor, outline, characters, world and notes. */
@Composable
fun WorkspaceTabs(
    bookId: String,
    onOutline: (String) -> Unit,
    onCharacters: (String) -> Unit,
    onWorld: (String) -> Unit,
    onNotes: () -> Unit,
) {
    val primary = com.quillora.novelwriter.core.theme.StageColors.TileIcon
    val muted = com.quillora.novelwriter.core.theme.StageColors.Body
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
    ) {
        WorkspaceTab(stringResource(R.string.workspace_tab_editor), selected = true, color = primary) {}
        WorkspaceTab(stringResource(R.string.workspace_tab_outline), selected = false, color = muted) {
            onOutline(bookId)
        }
        WorkspaceTab(stringResource(R.string.workspace_tab_characters), selected = false, color = muted) {
            onCharacters(bookId)
        }
        WorkspaceTab(stringResource(R.string.workspace_tab_world), selected = false, color = muted) {
            onWorld(bookId)
        }
        WorkspaceTab(stringResource(R.string.workspace_tab_notes), selected = false, color = muted) {
            onNotes()
        }
    }
}

@Composable
private fun WorkspaceTab(
    label: String,
    selected: Boolean,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    val press = com.quillora.novelwriter.ui.components.rememberPressScale()
    val pill by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) {
            com.quillora.novelwriter.core.theme.StageColors.Highlight
        } else {
            androidx.compose.ui.graphics.Color.Transparent
        },
        animationSpec = tween(280, easing = com.quillora.novelwriter.ui.components.EmphasizedDecelerate),
        label = "tabPill",
    )
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (selected) 1f else 0.97f,
        animationSpec = tween(280, easing = com.quillora.novelwriter.ui.components.EmphasizedDecelerate),
        label = "tabScale",
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .pressScale(press)
            .clip(RoundedCornerShape(14.dp))
            .background(color = pill)
            .bouncyClick(press, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontFamily = com.quillora.novelwriter.core.theme.BalooFamily,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = color,
            modifier = Modifier.scale(scale),
        )
    }
}

@Composable
private fun ToolbarButton(
    label: String = "",
    description: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val press = com.quillora.novelwriter.ui.components.rememberPressScale()
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .pressScale(press)
            .clip(androidx.compose.foundation.shape.CircleShape)
            .bouncyClick(press, onClick = onClick)
            .size(38.dp)
            .semantics { contentDescription = description },
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = com.quillora.novelwriter.core.theme.StageColors.Ink,
                modifier = Modifier.size(20.dp),
            )
        } else {
            Text(
                label,
                style = MaterialTheme.typography.titleMedium,
                color = com.quillora.novelwriter.core.theme.StageColors.Ink,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorSettingsSheet(
    prefs: EditorPrefs,
    onPrefsChange: (EditorPrefs) -> Unit,
    onDismiss: () -> Unit,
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
                text = stringResource(R.string.editor_settings),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.editor_settings_font),
                style = MaterialTheme.typography.labelLarge,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EditorFontFamily.entries.forEach { family ->
                    FilterChip(
                        selected = prefs.fontFamily == family,
                        onClick = { onPrefsChange(prefs.copy(fontFamily = family)) },
                        label = {
                            Text(
                                stringResource(
                                    when (family) {
                                        EditorFontFamily.SERIF -> R.string.editor_settings_font_serif
                                        EditorFontFamily.SANS -> R.string.editor_settings_font_sans
                                        EditorFontFamily.MONO -> R.string.editor_settings_font_mono
                                    },
                                ),
                            )
                        },
                    )
                }
            }
            Text(
                text = stringResource(R.string.editor_settings_font_size, prefs.fontSizeSp.toInt()),
                style = MaterialTheme.typography.labelLarge,
            )
            Slider(
                value = prefs.fontSizeSp,
                onValueChange = { onPrefsChange(prefs.copy(fontSizeSp = it)) },
                valueRange = 14f..28f,
            )
            Text(
                text = stringResource(R.string.editor_settings_line_height, prefs.lineHeightSp.toInt()),
                style = MaterialTheme.typography.labelLarge,
            )
            Slider(
                value = prefs.lineHeightSp,
                onValueChange = { onPrefsChange(prefs.copy(lineHeightSp = it)) },
                valueRange = 22f..48f,
            )
            Text(
                text = stringResource(R.string.editor_settings_margin, prefs.marginDp),
                style = MaterialTheme.typography.labelLarge,
            )
            Slider(
                value = prefs.marginDp.toFloat(),
                onValueChange = { onPrefsChange(prefs.copy(marginDp = it.toInt())) },
                valueRange = 8f..40f,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.editor_settings_typewriter),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = prefs.typewriterScrolling,
                    onCheckedChange = { onPrefsChange(prefs.copy(typewriterScrolling = it)) },
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.editor_settings_focus_highlight),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = prefs.focusHighlight,
                    onCheckedChange = { onPrefsChange(prefs.copy(focusHighlight = it)) },
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.editor_settings_smart_punctuation),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = prefs.smartPunctuation,
                    onCheckedChange = { onPrefsChange(prefs.copy(smartPunctuation = it)) },
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/** Horizontal scene navigator — where the writer is in the book. */
@Composable
fun SceneStrip(
    scenes: List<Scene>,
    currentSceneId: String,
    onSceneClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (scenes.size <= 1) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        scenes.forEach { scene ->
            FilterChip(
                selected = scene.id == currentSceneId,
                onClick = { onSceneClick(scene.id) },
                label = {
                    Text(
                        text = scene.title.ifBlank { "…" },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}
