// File: app/src/main/java/com/quillora/novelwriter/ui/editor/EditorSidebar.kt
// Right-side binder drawer: scene tree + scene tools + app tools, restyled to
// the stage language — 20dp rows on deep slate, teal gradient icon tiles,
// soft-cyan selected highlight, Baloo 2 titles. No outlines, no chevrons.

package com.quillora.novelwriter.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.StageColors
import com.quillora.novelwriter.ui.components.SectionLabel
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.rememberPressScale
import com.quillora.novelwriter.ui.settings.SettingsIconTile

@Composable
fun EditorSidebar(
    rows: List<OutlineRow>,
    currentSceneId: String,
    isBoneyard: Boolean,
    commentsCount: Int,
    onSceneClick: (String) -> Unit,
    onSceneDetails: () -> Unit,
    onSnapshots: () -> Unit,
    onComments: () -> Unit,
    onSplitScene: () -> Unit,
    onMergeNext: () -> Unit,
    onBoneyard: () -> Unit,
    onOutline: () -> Unit,
    onCharacters: () -> Unit,
    onWorld: () -> Unit,
    onAi: () -> Unit,
    onSprint: () -> Unit,
    onSpellCheck: () -> Unit,
    onFocusMode: () -> Unit,
    onEditorSettings: () -> Unit,
) {
    ModalDrawerSheet(
        drawerContainerColor = StageColors.Canvas,
        drawerContentColor = StageColors.Ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.binder_title),
                fontFamily = com.quillora.novelwriter.core.theme.BalooFamily,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.headlineSmall,
                color = StageColors.Ink,
                modifier = Modifier.padding(start = 24.dp, end = 28.dp, top = 24.dp, bottom = 10.dp),
            )
            rows.forEach { row ->
                BinderRow(
                    row = row,
                    selected = row.kind == OutlineRow.Kind.SCENE && row.id == currentSceneId,
                    onClick = {
                        if (row.kind == OutlineRow.Kind.SCENE) {
                            onSceneClick(row.id)
                        }
                    },
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                color = StageColors.Chip,
            )
            SectionLabel(
                text = stringResource(R.string.binder_scene_tools),
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
            )
            ToolRow(Icons.Default.Info, R.string.editor_metadata, onSceneDetails)
            ToolRow(Icons.Default.Refresh, R.string.editor_snapshots, onSnapshots)
            ToolRow(
                Icons.Default.List,
                R.string.binder_comments,
                onComments,
                badge = if (commentsCount > 0) commentsCount.toString() else null,
            )
            ToolRow(Icons.Default.Create, R.string.editor_split_scene, onSplitScene)
            ToolRow(Icons.Default.Add, R.string.editor_merge_next, onMergeNext)
            ToolRow(
                Icons.Default.Delete,
                if (isBoneyard) R.string.editor_restore else R.string.editor_boneyard,
                onBoneyard,
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                color = StageColors.Chip,
            )
            SectionLabel(
                text = stringResource(R.string.binder_tools),
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
            )
            ToolRow(Icons.AutoMirrored.Filled.MenuBook, R.string.binder_outline, onOutline)
            ToolRow(Icons.Default.Person, R.string.binder_characters, onCharacters)
            ToolRow(Icons.Default.Place, R.string.binder_world, onWorld)
            ToolRow(Icons.Default.Star, R.string.binder_ai, onAi)
            ToolRow(Icons.Default.Timer, R.string.binder_sprint, onSprint)
            ToolRow(Icons.Default.CheckCircle, R.string.spellcheck_title, onSpellCheck)
            ToolRow(Icons.Default.Lock, R.string.editor_focus_mode, onFocusMode)
            ToolRow(Icons.Default.Settings, R.string.editor_settings, onEditorSettings)
        }
    }
}

@Composable
private fun BinderRow(
    row: OutlineRow,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val container = when {
        selected -> StageColors.Highlight
        row.kind == OutlineRow.Kind.PART -> StageColors.Chip
        row.kind == OutlineRow.Kind.CHAPTER -> StageColors.Row
        else -> Color.Transparent
    }
    val onContainer = if (selected) StageColors.Ink else StageColors.Ink
    val press = rememberPressScale()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .pressScale(press)
            .clip(RoundedCornerShape(20.dp))
            .background(container)
            .bouncyClick(
                press,
                enabled = row.kind == OutlineRow.Kind.SCENE,
                onClick = onClick,
            )
            .padding(
                start = (12 + row.level * 14).dp,
                end = 12.dp,
                top = 10.dp,
                bottom = 10.dp,
            ),
    ) {
        Icon(
            imageVector = when (row.kind) {
                OutlineRow.Kind.PART -> Icons.Default.Folder
                OutlineRow.Kind.CHAPTER -> Icons.AutoMirrored.Filled.MenuBook
                OutlineRow.Kind.SCENE -> Icons.Default.Description
            },
            contentDescription = null,
            tint = if (selected) StageColors.Cyan else StageColors.Dim,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = row.title.ifBlank { "…" },
            style = when (row.kind) {
                OutlineRow.Kind.PART -> MaterialTheme.typography.titleSmall
                OutlineRow.Kind.CHAPTER -> MaterialTheme.typography.titleSmall
                OutlineRow.Kind.SCENE -> MaterialTheme.typography.bodyMedium
            },
            fontWeight = if (selected || row.kind != OutlineRow.Kind.SCENE) {
                FontWeight.SemiBold
            } else {
                FontWeight.Normal
            },
            color = onContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (row.wordCount > 0) {
            Text(
                text = formatWordCount(row.wordCount),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) StageColors.Cyan else StageColors.Body,
            )
        }
    }
}

@Composable
private fun ToolRow(
    icon: ImageVector,
    labelRes: Int,
    onClick: () -> Unit,
    badge: String? = null,
) {
    val press = rememberPressScale()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .pressScale(press)
            .clip(RoundedCornerShape(20.dp))
            .background(StageColors.Row)
            .bouncyClick(press, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        SettingsIconTile(icon = icon, size = 32.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = StageColors.Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (badge != null) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = StageColors.Cyan,
            )
        }
    }
}

private fun formatWordCount(words: Int): String = when {
    words >= 1000 -> (words / 1000).toString() + "." + ((words % 1000) / 100) + "k"
    else -> words.toString()
}
