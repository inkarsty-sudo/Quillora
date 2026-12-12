// File: app/src/main/java/com/quillora/novelwriter/ui/timeline/TimelineScreen.kt
// Timeline screen: the story chronology on the stage — scenes in order with
// editable story dates, an accent rail and the app's expressive entrances.

package com.quillora.novelwriter.ui.timeline

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.core.theme.StageColors
import com.quillora.novelwriter.ui.bookdetail.labelRes
import com.quillora.novelwriter.ui.components.QuilloraTopBar
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.rememberPressScale

@Composable
fun TimelineScreen(
    onBack: () -> Unit,
    onSceneClick: (String) -> Unit,
    viewModel: TimelineViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var dateEditEntry by remember { mutableStateOf<TimelineViewModel.UiState.Entry?>(null) }
    val state = uiState

    Scaffold(
        containerColor = StageColors.Canvas,
        topBar = {
            QuilloraTopBar(onBack = onBack)
        },
    ) { paddingValues ->
        when (state) {
            TimelineViewModel.UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = StageColors.CyanBright)
                }
            }
            is TimelineViewModel.UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(state.messageRes),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        color = StageColors.Warning,
                    )
                }
            }
            is TimelineViewModel.UiState.Success -> {
                Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                    Text(
                        text = stringResource(R.string.timeline_title),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp,
                        color = StageColors.Ink,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    )
                    Text(
                        text = stringResource(R.string.timeline_subtitle, state.entries.size),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = StageColors.Body,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    if (state.entries.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.timeline_no_scenes),
                                fontFamily = BalooFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                color = StageColors.Dim,
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                        ) {
                            itemsIndexed(
                                items = state.entries,
                                key = { _, entry -> entry.scene.id },
                            ) { index, entry ->
                                AppearOnLoad(delayMillis = 80 + index * 55) {
                                    TimelineRow(
                                        entry = entry,
                                        isLast = index == state.entries.lastIndex,
                                        onClick = { onSceneClick(entry.scene.id) },
                                        onEditDate = { dateEditEntry = entry },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    dateEditEntry?.let { entry ->
        var dateText by remember { mutableStateOf(entry.scene.storyDate ?: "") }
        AlertDialog(
            onDismissRequest = { dateEditEntry = null },
            title = {
                Text(
                    text = stringResource(R.string.timeline_edit_date),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Bold,
                    color = StageColors.Ink,
                )
            },
            text = {
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text(stringResource(R.string.timeline_story_date)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updateStoryDate(entry.scene.id, dateText.trim().ifBlank { null })
                        dateEditEntry = null
                    },
                ) {
                    Text(
                        text = stringResource(R.string.dialog_save),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Bold,
                        color = StageColors.CyanBright,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { dateEditEntry = null }) {
                    Text(
                        text = stringResource(R.string.dialog_cancel),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Medium,
                        color = StageColors.Body,
                    )
                }
            },
        )
    }
}

@Composable
private fun AppearOnLoad(
    delayMillis: Int = 0,
    content: @Composable () -> Unit,
) {
    val visibleState = remember {
        MutableTransitionState(false).apply { targetState = true }
    }
    AnimatedVisibility(
        visibleState = visibleState,
        enter = com.quillora.novelwriter.ui.components.stageEnter(delayMillis),
    ) {
        content()
    }
}

@Composable
private fun TimelineRow(
    entry: TimelineViewModel.UiState.Entry,
    isLast: Boolean,
    onClick: () -> Unit,
    onEditDate: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .background(StageColors.CyanBright, CircleShape),
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(84.dp)
                        .background(StageColors.Chip),
                )
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        val press = rememberPressScale()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 10.dp)
                .pressScale(press)
                .clip(RoundedCornerShape(20.dp))
                .background(StageColors.Row)
                .bouncyClick(press, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(StageColors.Highlight)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = entry.scene.storyDate
                                ?: stringResource(R.string.timeline_no_date),
                            fontFamily = BalooFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = StageColors.Cyan,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = entry.scene.title,
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = StageColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = entry.chapterTitle + entry.povName?.let { " · " + it }.orEmpty(),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = StageColors.Body,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(entry.scene.sceneStatus.labelRes()) + " · " +
                        stringResource(R.string.bookdetail_words, entry.scene.wordCount),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = StageColors.Dim,
                )
            }
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.bookshelf_book_options),
                    tint = StageColors.Dim,
                )
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.timeline_edit_date),
                            fontFamily = BalooFamily,
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onEditDate()
                    },
                )
            }
        }
    }
}
