// File: app/src/main/java/com/quillora/novelwriter/ui/globalsearch/GlobalSearchScreen.kt
// One search field, every book: scenes, characters and places.

package com.quillora.novelwriter.ui.globalsearch

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.WaveTopBar
import com.quillora.novelwriter.ui.components.SectionLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchScreen(
    onBack: () -> Unit,
    onOpenScene: (String) -> Unit,
    onOpenBook: (String) -> Unit,
    viewModel: GlobalSearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            WaveTopBar(
                title = { Text(stringResource(R.string.search_all_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.query.value = it },
                placeholder = { Text(stringResource(R.string.search_all_hint)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
            when (val state = uiState) {
                GlobalSearchViewModel.UiState.Loading -> Unit
                is GlobalSearchViewModel.UiState.Error -> {
                    Text(
                        text = stringResource(state.messageRes),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp),
                    )
                }
                is GlobalSearchViewModel.UiState.Success -> {
                    if (state.query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_all_empty_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    } else if (
                        state.sceneHits.isEmpty() &&
                        state.characterHits.isEmpty() &&
                        state.locationHits.isEmpty()
                    ) {
                        Text(
                            text = stringResource(R.string.search_all_no_results, state.query),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                horizontal = 16.dp,
                                vertical = 8.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (state.sceneHits.isNotEmpty()) {
                                item {
                                    SectionLabel(
                                        text = stringResource(R.string.search_all_scenes),
                                        modifier = Modifier.padding(top = 8.dp),
                                    )
                                }
                                items(state.sceneHits, key = { "s" + it.sceneId }) { hit ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenScene(hit.sceneId) },
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme
                                                .surfaceContainerLow,
                                        ),
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = hit.sceneTitle,
                                                style = MaterialTheme.typography.titleMedium,
                                            )
                                            Text(
                                                text = listOf(
                                                    hit.bookTitle,
                                                    hit.chapterTitle,
                                                ).filter { it.isNotBlank() }
                                                    .joinToString("  ·  "),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = highlight(
                                                    hit.snippet,
                                                    hit.highlightStart,
                                                    hit.highlightEnd,
                                                ),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                            if (state.characterHits.isNotEmpty()) {
                                item {
                                    SectionLabel(
                                        text = stringResource(R.string.search_all_characters),
                                        modifier = Modifier.padding(top = 8.dp),
                                    )
                                }
                                items(state.characterHits, key = { "c" + it.id }) { hit ->
                                    EntityRow(
                                        icon = { Icon(Icons.Default.Person, contentDescription = null) },
                                        name = hit.name,
                                        detail = hit.detail,
                                        bookTitle = hit.bookTitle,
                                        onClick = { onOpenBook(hit.bookId) },
                                    )
                                }
                            }
                            if (state.locationHits.isNotEmpty()) {
                                item {
                                    SectionLabel(
                                        text = stringResource(R.string.search_all_locations),
                                        modifier = Modifier.padding(top = 8.dp),
                                    )
                                }
                                items(state.locationHits, key = { "l" + it.id }) { hit ->
                                    EntityRow(
                                        icon = {
                                            Icon(
                                                Icons.Default.LocationOn,
                                                contentDescription = null,
                                            )
                                        },
                                        name = hit.name,
                                        detail = hit.detail,
                                        bookTitle = hit.bookTitle,
                                        onClick = { onOpenBook(hit.bookId) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EntityRow(
    icon: @Composable () -> Unit,
    name: String,
    detail: String,
    bookTitle: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp),
        ) {
            icon()
            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
            Column {
                Text(text = name, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = listOf(detail, bookTitle).filter { it.isNotBlank() }
                        .joinToString("  ·  "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun highlight(text: String, start: Int, end: Int): AnnotatedString {
    if (start < 0 || end > text.length || start >= end) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text.substring(0, start))
        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
            append(text.substring(start, end))
        }
        append(text.substring(end))
    }
}
