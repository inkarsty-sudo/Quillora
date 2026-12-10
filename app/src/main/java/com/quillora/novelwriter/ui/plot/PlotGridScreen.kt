// File: app/src/main/java/com/quillora/novelwriter/ui/plot/PlotGridScreen.kt
// Plot grid: one row per scene with POV, location, status and goal/conflict/outcome.

package com.quillora.novelwriter.ui.plot

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.WaveTopBar
import com.quillora.novelwriter.domain.model.StructureTemplate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlotGridScreen(
    onBack: () -> Unit,
    onOpenScene: (String) -> Unit,
    viewModel: PlotGridViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showTemplates by remember { mutableStateOf(false) }
    var pendingTemplate by remember { mutableStateOf(StructureTemplate.THREE_ACT) }
    val hScroll = rememberScrollState()

    Scaffold(
        topBar = {
            WaveTopBar(
                title = { Text(stringResource(R.string.plot_grid_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { showTemplates = true }) {
                        Text(stringResource(R.string.plot_grid_template))
                    }
                },
            )
        },
    ) { inner ->
        when (val state = uiState) {
            is PlotGridViewModel.UiState.Loading -> {
                Spacer(modifier = Modifier.padding(inner))
            }
            is PlotGridViewModel.UiState.Error -> {
                Text(
                    text = stringResource(state.messageRes),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .padding(inner)
                        .padding(16.dp),
                )
            }
            is PlotGridViewModel.UiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(inner),
                ) {
                    Row(
                        modifier = Modifier
                            .horizontalScroll(hScroll)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        GridHeader(Modifier.width(120.dp), stringResource(R.string.plot_col_chapter))
                        GridHeader(Modifier.width(180.dp), stringResource(R.string.plot_col_scene))
                        GridHeader(Modifier.width(120.dp), stringResource(R.string.editor_pov))
                        GridHeader(Modifier.width(120.dp), stringResource(R.string.editor_location))
                        GridHeader(Modifier.width(120.dp), stringResource(R.string.scene_status))
                        GridHeader(Modifier.width(180.dp), stringResource(R.string.editor_goal))
                        GridHeader(Modifier.width(180.dp), stringResource(R.string.editor_conflict))
                        GridHeader(Modifier.width(180.dp), stringResource(R.string.editor_outcome))
                    }
                    HorizontalDivider()
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.rows, key = { it.scene.id }) { row ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .horizontalScroll(hScroll)
                                    .clickable { onOpenScene(row.scene.id) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                GridCell(Modifier.width(120.dp), row.chapterTitle)
                                GridCell(
                                    Modifier.width(180.dp),
                                    row.scene.title,
                                    fontWeight = FontWeight.Medium,
                                )
                                GridCell(Modifier.width(120.dp), row.povName ?: "—")
                                GridCell(Modifier.width(120.dp), row.locationName ?: "—")
                                GridCell(Modifier.width(120.dp), row.scene.sceneStatus.name)
                                GridCell(Modifier.width(180.dp), row.scene.goal ?: "—")
                                GridCell(Modifier.width(180.dp), row.scene.conflict ?: "—")
                                GridCell(Modifier.width(180.dp), row.scene.outcome ?: "—")
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }

    if (showTemplates) {
        AlertDialog(
            onDismissRequest = { showTemplates = false },
            title = { Text(stringResource(R.string.plot_template_pick)) },
            text = {
                Column {
                    StructureTemplate.entries.forEach { template ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { pendingTemplate = template },
                        ) {
                            RadioButton(
                                selected = pendingTemplate == template,
                                onClick = { pendingTemplate = template },
                            )
                            Column {
                                Text(template.displayName, fontWeight = FontWeight.Medium)
                                Text(
                                    text = template.beats.joinToString(" · ") { it.first },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.plot_template_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showTemplates = false
                        viewModel.applyTemplate(pendingTemplate)
                    },
                ) {
                    Text(stringResource(R.string.plot_apply_template))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTemplates = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun GridHeader(modifier: Modifier, text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(end = 8.dp),
    )
}

@Composable
private fun GridCell(
    modifier: Modifier,
    text: String,
    fontWeight: FontWeight? = null,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = fontWeight,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.padding(end = 8.dp),
    )
}
