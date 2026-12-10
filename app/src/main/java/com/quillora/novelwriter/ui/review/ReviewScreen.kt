// File: app/src/main/java/com/quillora/novelwriter/ui/review/ReviewScreen.kt
// Manuscript review screen: continuity flags, style report, and writing pace.

package com.quillora.novelwriter.ui.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.WaveTopBar
import com.quillora.novelwriter.core.theme.WaveLoader
import com.quillora.novelwriter.core.theme.EditorialDisplay
import com.quillora.novelwriter.ui.components.Hairline
import com.quillora.novelwriter.ui.components.SectionLabel
import java.text.NumberFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    onBack: () -> Unit,
    viewModel: ReviewViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val numberFormat = androidx.compose.runtime.remember { NumberFormat.getIntegerInstance() }

    Scaffold(
        topBar = {
            WaveTopBar(
                title = { Text(text = stringResource(R.string.review_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.editor_back),
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        when (val state = uiState) {
            ReviewViewModel.UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    WaveLoader()
                }
            }
            is ReviewViewModel.UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(state.messageRes),
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            is ReviewViewModel.UiState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 48.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                ) {
                    item {
                        SectionLabel(
                            text = stringResource(
                                R.string.review_scenes_analyzed,
                                state.sceneCount,
                            ),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row {
                            StatBlock(
                                value = numberFormat.format(state.prose.wordCount),
                                label = stringResource(R.string.review_words),
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            StatBlock(
                                value = "${state.prose.dialogueRatioPercent}%",
                                label = stringResource(R.string.review_dialogue_ratio),
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            StatBlock(
                                value = String.format(LocaleDefault, "%.1f", state.prose.avgSentenceWords),
                                label = stringResource(R.string.review_avg_sentence),
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(10.dp)) }
                    item { Hairline() }
                    item { Spacer(modifier = Modifier.height(10.dp)) }

                    item {
                        SectionLabel(text = stringResource(R.string.review_continuity))
                        Spacer(modifier = Modifier.height(10.dp))
                        if (state.continuity.nearDuplicates.isEmpty() &&
                            state.continuity.singleUse.isEmpty()
                        ) {
                            Text(
                                text = stringResource(R.string.review_none_flagged),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        state.continuity.nearDuplicates.forEach { (a, b) ->
                            Text(
                                text = stringResource(R.string.review_inconsistency, a, b),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(vertical = 2.dp),
                            )
                        }
                        state.continuity.singleUse.take(12).forEach { name ->
                            Text(
                                text = stringResource(R.string.review_single_use, name),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 1.dp),
                            )
                        }
                        if (state.continuity.names.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            SectionLabel(text = stringResource(R.string.review_names_in_use))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = state.continuity.names.take(16).joinToString("  ·  ") { (name, count) ->
                                    "$name ($count)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (state.presenceCount > 0) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.review_presence, state.presenceCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        state.forgotten.forEach { (name, percent) ->
                            Text(
                                text = stringResource(R.string.review_forgotten, name, percent),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(vertical = 2.dp),
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(10.dp)) }
                    item { Hairline() }
                    item { Spacer(modifier = Modifier.height(10.dp)) }

                    item {
                        SectionLabel(text = stringResource(R.string.review_style_section))
                        Spacer(modifier = Modifier.height(10.dp))
                        if (state.prose.fillerHits.isEmpty()) {
                            Text(
                                text = stringResource(R.string.review_none_flagged),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        state.prose.fillerHits.forEach { (word, count) ->
                            Text(
                                text = stringResource(R.string.review_fillers_row, word, count),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 1.dp),
                            )
                        }
                        if (state.prose.repeatedPhrases.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            SectionLabel(text = stringResource(R.string.review_repeated_phrases))
                            Spacer(modifier = Modifier.height(6.dp))
                            state.prose.repeatedPhrases.forEach { (phrase, count) ->
                                Text(
                                    text = stringResource(R.string.review_phrase_row, phrase, count),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 1.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(
                                R.string.review_long_sentences,
                                state.prose.longSentencePercent,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    item { Spacer(modifier = Modifier.height(10.dp)) }
                    item { Hairline() }
                    item { Spacer(modifier = Modifier.height(10.dp)) }

                    item {
                        SectionLabel(text = stringResource(R.string.review_pace))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.review_pace_avg, state.avgPerActiveDay),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.projectedFinish?.let {
                                stringResource(R.string.review_projected, it)
                            } ?: stringResource(R.string.review_projected_none),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private val LocaleDefault = java.util.Locale.getDefault()

@Composable
private fun StatBlock(value: String, label: String) {
    Column {
        Text(
            text = value,
            style = EditorialDisplay,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        SectionLabel(text = label)
    }
}
