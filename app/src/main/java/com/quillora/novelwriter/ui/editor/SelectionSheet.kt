// File: app/src/main/java/com/quillora/novelwriter/ui/editor/SelectionSheet.kt
// Floating action for selected text: AI rewrites and spelling fixes.

package com.quillora.novelwriter.ui.editor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.ShimmerBar
import com.quillora.novelwriter.ui.components.SparkleLoader

/**
 * Bottom sheet shown by the Enhance floating button: act on the selected
 * text with the writing partner or the spelling engine.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectionSheet(
    selectionText: String,
    aiState: EditorViewModel.AiEditState,
    onPolish: () -> Unit,
    onShorten: () -> Unit,
    onExpand: () -> Unit,
    onSpellFix: () -> Unit,
    onReplace: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismissRequest) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Text(
                text = stringResource(R.string.selection_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) {
                Text(
                    text = selectionText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(14.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            when (val state = aiState) {
                is EditorViewModel.AiEditState.Idle -> {
                    ActionRow(Icons.Default.AutoFixHigh, R.string.selection_polish, onPolish)
                    ActionRow(Icons.Default.UnfoldLess, R.string.selection_shorten, onShorten)
                    ActionRow(Icons.Default.UnfoldMore, R.string.selection_expand, onExpand)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    ActionRow(Icons.Default.CheckCircle, R.string.selection_spell, onSpellFix)
                }
                is EditorViewModel.AiEditState.Working -> {
                    SparkleLoader(
                        modifier = Modifier
                            .size(64.dp)
                            .align(Alignment.CenterHorizontally),
                    )
                    ShimmerBar(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .padding(top = 14.dp),
                    )
                    if (state.text.isNotBlank()) {
                        Text(
                            text = state.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 8,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                }
                is EditorViewModel.AiEditState.Done -> {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = state.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            maxLines = 10,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                    Row(modifier = Modifier.padding(top = 14.dp)) {
                        Button(onClick = onReplace) {
                            Text(stringResource(R.string.selection_replace))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        OutlinedButton(onClick = onDismissRequest) {
                            Text(stringResource(R.string.selection_cancel))
                        }
                    }
                }
                is EditorViewModel.AiEditState.Failed -> {
                    Text(
                        text = stringResource(state.messageRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    ActionRow(Icons.Default.AutoFixHigh, R.string.selection_polish, onPolish)
                    ActionRow(Icons.Default.CheckCircle, R.string.selection_spell, onSpellFix)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActionRow(
    icon: ImageVector,
    labelRes: Int,
    onClick: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.small,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
