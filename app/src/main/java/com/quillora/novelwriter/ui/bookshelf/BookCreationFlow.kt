// File: app/src/main/java/com/quillora/novelwriter/ui/bookshelf/BookCreationFlow.kt
// Guided onboarding for a new book — four joyful steps instead of a form:
// name it, pick the world, shape the journey, breathe the premise. Big
// pill buttons, springy press feedback, slide-and-fade step transitions.

package com.quillora.novelwriter.ui.bookshelf

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.Brand
import com.quillora.novelwriter.core.theme.RibbonStrip
import com.quillora.novelwriter.domain.model.BookStatus
import com.quillora.novelwriter.ui.components.BigPillButton
import com.quillora.novelwriter.ui.components.SelectableChoiceCard
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.rememberPressScale

private data class GenreChoice(val labelRes: Int)

private val genreChoices = listOf(
    GenreChoice(R.string.genre_fantasy),
    GenreChoice(R.string.genre_scifi),
    GenreChoice(R.string.genre_romance),
    GenreChoice(R.string.genre_mystery),
    GenreChoice(R.string.genre_thriller),
    GenreChoice(R.string.genre_horror),
    GenreChoice(R.string.genre_historical),
    GenreChoice(R.string.genre_literary),
    GenreChoice(R.string.genre_ya),
    GenreChoice(R.string.genre_adventure),
)

private val coverSwatches = listOf(
    0xFF1668D9.toInt(),
    0xFF6D3BE0.toInt(),
    0xFF12A05F.toInt(),
    0xFFD22F45.toInt(),
    0xFFE07E12.toInt(),
    0xFF129DBD.toInt(),
    0xFF4644D8.toInt(),
    0xFF3A3B42.toInt(),
)

private val targetChoices = listOf(50_000, 80_000, 100_000, 120_000, 200_000)
private val dailyChoices = listOf(300, 500, 1000, 2000)

@Composable
fun BookCreationFlow(
    onDismiss: () -> Unit,
    onCreate: (
        title: String,
        author: String,
        genre: String,
        description: String,
        coverColor: Int,
        targetWordCount: Int,
        dailyGoal: Int,
        status: BookStatus,
    ) -> Unit,
) {
    var step by remember { mutableIntStateOf(0) }
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var genreSelected by remember { mutableStateOf(setOf<Int>()) }
    var status by remember { mutableStateOf(BookStatus.WRITING) }
    var coverColor by remember { mutableStateOf(coverSwatches[0]) }
    var target by remember { mutableIntStateOf(100_000) }
    var daily by remember { mutableIntStateOf(1000) }
    var premise by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf(false) }
    val genreLabels = genreChoices.map { stringResource(it.labelRes) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.create_flow_dismiss_cd),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    StepPills(
                        step = step,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(52.dp))
                }

                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 3 } + fadeOut())
                    },
                    label = "create_step",
                    modifier = Modifier.weight(1f),
                ) { s ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp),
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.create_step_of, s + 1, 4),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        StepHero(step = s)
                        Spacer(modifier = Modifier.height(18.dp))
                        when (s) {
                            0 -> StepIdentity(
                                title = title,
                                onTitle = { title = it; titleError = false },
                                author = author,
                                onAuthor = { author = it },
                                titleError = titleError,
                            )
                            1 -> StepWorld(
                                genreSelected = genreSelected,
                                onGenreToggle = { id ->
                                    genreSelected = if (id in genreSelected) genreSelected - id else genreSelected + id
                                },
                                status = status,
                                onStatus = { status = it },
                            )
                            2 -> StepJourney(
                                coverColor = coverColor,
                                onCover = { coverColor = it },
                                target = target,
                                onTarget = { target = it },
                                daily = daily,
                                onDaily = { daily = it },
                            )
                            else -> StepPremise(
                                premise = premise,
                                onPremise = { premise = it },
                                genreLabels = genreLabels,
                                title = title,
                                genreSelected = genreSelected,
                                status = status,
                                target = target,
                                daily = daily,
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (step > 0) {
                        BigPillButton(
                            text = stringResource(R.string.create_btn_back),
                            onClick = { step -= 1 },
                            emphasized = false,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    BigPillButton(
                        text = if (step == 3) {
                            stringResource(R.string.create_btn_create)
                        } else {
                            stringResource(R.string.create_btn_next)
                        },
                        gradient = true,
                        onClick = {
                            if (step == 0 && title.isBlank()) {
                                titleError = true
                            } else if (step == 3) {
                                onCreate(
                                    title.trim(),
                                    author.trim(),
                                    genreSelected
                                        .map { id -> genreLabels[genreChoices.indexOfFirst { it.labelRes == id }] }
                                        .joinToString(", "),
                                    premise.trim(),
                                    coverColor,
                                    target,
                                    daily,
                                    status,
                                )
                            } else {
                                step += 1
                            }
                        },
                        modifier = Modifier.weight(1.6f),
                    )
                }
            }
        }
    }
}

@Composable
private fun StepPills(step: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(4) { index ->
            val active = index <= step
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(if (index == step) 28.dp else 12.dp)
                    .background(
                        color = if (active) {
                            Brand.ribbon[index % Brand.ribbon.size]
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                        shape = CircleShape,
                    ),
            )
        }
    }
}

@Composable
private fun StepIdentity(
    title: String,
    onTitle: (String) -> Unit,
    author: String,
    onAuthor: (String) -> Unit,
    titleError: Boolean,
) {
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = title,
        onValueChange = onTitle,
        label = { Text(stringResource(R.string.book_field_title)) },
        isError = titleError,
        supportingText = if (titleError) {
            { Text(stringResource(R.string.book_error_title_required)) }
        } else {
            null
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        textStyle = MaterialTheme.typography.titleLarge,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(14.dp))
    OutlinedTextField(
        value = author,
        onValueChange = onAuthor,
        label = { Text(stringResource(R.string.book_field_author)) },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        textStyle = MaterialTheme.typography.titleMedium,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun StepWorld(
    genreSelected: Set<Int>,
    onGenreToggle: (Int) -> Unit,
    status: BookStatus,
    onStatus: (BookStatus) -> Unit,
) {
    Spacer(modifier = Modifier.height(8.dp))
    FlowChips(
        labels = genreChoices.map { stringResource(it.labelRes) },
        selected = genreSelected.map { genreChoices.indexOfFirst { c -> c.labelRes == it } }.toSet(),
        onToggle = { index -> onGenreToggle(genreChoices[index].labelRes) },
    )
    Spacer(modifier = Modifier.height(24.dp))
    Text(
        text = stringResource(R.string.create_status_label),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(modifier = Modifier.height(10.dp))
    val statuses = listOf(
        BookStatus.PLANNING to R.string.book_status_planning,
        BookStatus.WRITING to R.string.book_status_writing,
        BookStatus.REVISING to R.string.book_status_revising,
        BookStatus.COMPLETED to R.string.book_status_completed,
    )
    statuses.forEach { (value, labelRes) ->
        SelectableChoiceCard(
            title = stringResource(labelRes),
            selected = status == value,
            onClick = { onStatus(value) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        )
    }
}

@Composable
private fun StepJourney(
    coverColor: Int,
    onCover: (Int) -> Unit,
    target: Int,
    onTarget: (Int) -> Unit,
    daily: Int,
    onDaily: (Int) -> Unit,
) {
    Spacer(modifier = Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        coverSwatches.take(4).forEach { swatch ->
            CoverSwatch(color = Color(swatch), selected = coverColor == swatch, onClick = { onCover(swatch) })
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        coverSwatches.drop(4).forEach { swatch ->
            CoverSwatch(color = Color(swatch), selected = coverColor == swatch, onClick = { onCover(swatch) })
        }
    }
    Spacer(modifier = Modifier.height(24.dp))
    Text(
        text = stringResource(R.string.create_hint_target),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(modifier = Modifier.height(10.dp))
    FlowChips(
        labels = targetChoices.map { formatCount(it) },
        selected = setOf(targetChoices.indexOf(target)),
        onToggle = { index -> onTarget(targetChoices[index]) },
    )
    Spacer(modifier = Modifier.height(20.dp))
    Text(
        text = stringResource(R.string.create_hint_daily),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(modifier = Modifier.height(10.dp))
    FlowChips(
        labels = dailyChoices.map { formatCount(it) },
        selected = setOf(dailyChoices.indexOf(daily)),
        onToggle = { index -> onDaily(dailyChoices[index]) },
    )
}

@Composable
private fun StepPremise(
    premise: String,
    onPremise: (String) -> Unit,
    genreLabels: List<String>,
    title: String,
    genreSelected: Set<Int>,
    status: BookStatus,
    target: Int,
    daily: Int,
) {
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = premise,
        onValueChange = onPremise,
        label = { Text(stringResource(R.string.book_field_description)) },
        shape = RoundedCornerShape(28.dp),
        textStyle = MaterialTheme.typography.bodyLarge,
        minLines = 4,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(20.dp))
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title.ifBlank { stringResource(R.string.book_field_title) },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = listOfNotNull(
                    genreSelected.takeIf { it.isNotEmpty() }?.joinToString(", ") { id ->
                        genreLabels[genreChoices.indexOfFirst { it.labelRes == id }]
                    },
                    stringResource(
                        when (status) {
                            BookStatus.PLANNING -> R.string.book_status_planning
                            BookStatus.WRITING -> R.string.book_status_writing
                            BookStatus.REVISING -> R.string.book_status_revising
                            BookStatus.COMPLETED -> R.string.book_status_completed
                        },
                    ),
                    formatCount(target),
                    formatCount(daily) + "/d",
                ).joinToString("  ·  "),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CoverSwatch(color: Color, selected: Boolean, onClick: () -> Unit) {
    val press = rememberPressScale()
    Box(
        modifier = Modifier
            .size(64.dp)
            .pressScale(press)
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(color, color.copy(alpha = 0.78f)),
                ),
                shape = RoundedCornerShape(20.dp),
            )
            .then(
                if (selected) {
                    Modifier.background(
                        Color.Transparent,
                        RoundedCornerShape(20.dp),
                    )
                } else {
                    Modifier
                },
            )
            .bouncyClick(press, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun FlowChips(
    labels: List<String>,
    selected: Set<Int>,
    onToggle: (Int) -> Unit,
) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val isSelected = index in selected
            val press = rememberPressScale()
            Box(
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .pressScale(press)
                    .background(
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        shape = CircleShape,
                    )
                    .bouncyClick(press, onClick = { onToggle(index) })
                    .padding(horizontal = 18.dp, vertical = 11.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
            }
        }
    }
}

@Composable
private fun StepHero(step: Int) {
    val (titleRes, hintRes) = when (step) {
        0 -> R.string.create_step_title to R.string.create_hint_title
        1 -> R.string.create_step_genre to R.string.create_genre_hint
        2 -> R.string.create_step_setup to R.string.create_hint_cover
        else -> R.string.create_step_premise to R.string.create_hint_premise
    }
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(28.dp))
            .background(Brand.blueGradient)
            .padding(22.dp),
    ) {
        Text(
            text = "Q",
            style = MaterialTheme.typography.displayLarge,
            color = Color.White.copy(alpha = 0.13f),
            modifier = Modifier.align(Alignment.BottomEnd),
        )
        Column {
            RibbonStrip(modifier = Modifier.width(120.dp))
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(hintRes),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f),
            )
        }
    }
}

private fun formatCount(value: Int): String = when {
    value >= 1000 && value % 1000 == 0 -> "${value / 1000}k"
    else -> "%,d".format(value)
}
