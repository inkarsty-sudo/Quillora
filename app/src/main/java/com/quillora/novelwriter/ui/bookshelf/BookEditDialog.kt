// File: app/src/main/java/com/quillora/novelwriter/ui/bookshelf/BookEditDialog.kt
// Create/edit book dialog: fields, cover color swatches, status chips.

package com.quillora.novelwriter.ui.bookshelf

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.BookCoverColor
import com.quillora.novelwriter.core.theme.BookCoverColors
import com.quillora.novelwriter.domain.model.Book
import com.quillora.novelwriter.domain.model.BookStatus

data class BookDraft(
    val title: String,
    val author: String,
    val genre: String,
    val description: String,
    val coverColor: Int,
    val targetWordCount: Int,
    val dailyGoal: Int,
    val status: BookStatus,
    val coverImage: String? = null,
    val coverPattern: Int = -1,
)

@Composable
fun BookEditDialog(
    existing: Book?,
    onDismiss: () -> Unit,
    onConfirm: (BookDraft) -> Unit,
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var author by remember { mutableStateOf(existing?.author ?: "") }
    var genre by remember { mutableStateOf(existing?.genre ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var coverColor by remember { mutableStateOf(existing?.coverColor ?: BookCoverColors.Amber) }
    var coverImage by remember { mutableStateOf(existing?.coverImage) }
    var coverPattern by remember { mutableStateOf(existing?.coverPattern ?: -1) }
    var coverEditorOpen by remember { mutableStateOf(false) }
    var targetWords by remember { mutableStateOf(existing?.targetWordCount?.toString() ?: "") }
    var dailyGoal by remember { mutableStateOf(existing?.dailyGoal?.toString() ?: "") }
    var status by remember { mutableStateOf(existing?.status ?: BookStatus.PLANNING) }
    var titleError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (existing == null) R.string.bookshelf_create_book else R.string.bookshelf_edit_book
                ),
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val coverPress = com.quillora.novelwriter.ui.components.rememberPressScale()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (!coverImage.isNullOrBlank()) {
                        coil3.compose.AsyncImage(
                            model = coverImage,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 44.dp, height = 60.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                    } else {
                        com.quillora.novelwriter.ui.components.ShapeCover(
                            seed = existing?.id?.hashCode() ?: 0,
                            pattern = coverPattern,
                            modifier = Modifier
                                .size(width = 44.dp, height = 60.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    TextButton(onClick = { coverEditorOpen = true }) {
                        Text(
                            text = stringResource(R.string.cover_edit),
                            fontFamily = BalooFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = false
                    },
                    label = { Text(stringResource(R.string.book_field_title)) },
                    isError = titleError,
                    supportingText = if (titleError) {
                        { Text(stringResource(R.string.book_error_title_required)) }
                    } else {
                        null
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text(stringResource(R.string.book_field_author)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text(stringResource(R.string.book_field_genre)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.book_field_description)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.book_field_cover_color),
                    style = MaterialTheme.typography.labelLarge,
                )
                CoverColorRow(
                    selected = coverColor,
                    onSelect = { coverColor = it },
                )
                OutlinedTextField(
                    value = targetWords,
                    onValueChange = { targetWords = it.filter(Char::isDigit) },
                    label = { Text(stringResource(R.string.book_field_target_words)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = dailyGoal,
                    onValueChange = { dailyGoal = it.filter(Char::isDigit) },
                    label = { Text(stringResource(R.string.book_field_daily_goal)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.book_field_status),
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    BookStatus.entries.forEach { option ->
                        FilterChip(
                            selected = status == option,
                            onClick = { status = option },
                            label = { Text(stringResource(option.labelRes())) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            com.quillora.novelwriter.ui.components.BigPillButton(
                text = stringResource(R.string.dialog_save),
                onClick = {
                    if (title.isBlank()) {
                        titleError = true
                    } else {
                        onConfirm(
                            BookDraft(
                                title = title.trim(),
                                author = author.trim(),
                                genre = genre.trim(),
                                description = description.trim(),
                                coverColor = coverColor,
                                targetWordCount = targetWords.toIntOrNull() ?: 0,
                                dailyGoal = dailyGoal.toIntOrNull() ?: 500,
                                status = status,,
                                coverImage = coverImage,
                                coverPattern = coverPattern
                            ),
                            )
                    }
                },
            )
        },
        dismissButton = {
            com.quillora.novelwriter.ui.components.BigPillButton(
                text = stringResource(R.string.dialog_cancel),
                onClick = onDismiss,
                emphasized = false,
            )
        },
    )

    if (coverEditorOpen) {
        com.quillora.novelwriter.ui.cover.CoverEditorSheet(
            title = title.ifBlank { existing?.title ?: "" },
            seed = existing?.id?.hashCode() ?: 0,
            initial = com.quillora.novelwriter.ui.cover.CoverChoice(coverColor, coverImage, coverPattern),
            onDismiss = { coverEditorOpen = false },
            onApply = { choice ->
                coverColor = choice.color
                coverImage = choice.image
                coverPattern = choice.pattern
                coverEditorOpen = false
            },
        )
    }
}

@Composable
private fun CoverColorRow(
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
    ) {
        BookCoverColors.All.forEach { option: BookCoverColor ->
            val name = stringResource(option.nameRes)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .border(
                        width = if (selected == option.argb) 3.dp else 1.dp,
                        color = if (selected == option.argb) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = CircleShape,
                    )
                    .padding(4.dp)
                    .background(Color(option.argb), CircleShape)
                    .clickable(
                        role = Role.RadioButton,
                        onClickLabel = name,
                        onClick = { onSelect(option.argb) },
                    ),
            )
        }
    }
}

fun BookStatus.labelRes(): Int = when (this) {
    BookStatus.PLANNING -> R.string.book_status_planning
    BookStatus.WRITING -> R.string.book_status_writing
    BookStatus.REVISING -> R.string.book_status_revising
    BookStatus.COMPLETED -> R.string.book_status_completed
}
