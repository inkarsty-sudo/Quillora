// File: app/src/main/java/com/quillora/novelwriter/ui/stats/StatsScreen.kt
// Statistics screen: summary cards plus Vico column and line charts of the last 14 days.

package com.quillora.novelwriter.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.FloatEntry
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.WaveTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    onBack: () -> Unit,
    viewModel: StatsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val state = uiState

    Scaffold(
        topBar = {
            WaveTopBar(
                title = { Text(stringResource(R.string.stats_title)) },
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
        when (state) {
            StatsViewModel.UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            is StatsViewModel.UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(state.messageRes),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            is StatsViewModel.UiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(
                            label = stringResource(R.string.stats_today),
                            value = state.todayWords.toString(),
                            modifier = Modifier.weight(1f),
                        )
                        StatCard(
                            label = stringResource(R.string.stats_total_words),
                            value = state.totalWords.toString(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(
                            label = stringResource(R.string.stats_streak),
                            value = state.streakDays.toString(),
                            modifier = Modifier.weight(1f),
                        )
                        StatCard(
                            label = stringResource(R.string.stats_best_day),
                            value = state.bestDayWords.toString(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(
                            label = stringResource(R.string.stats_sessions),
                            value = state.sessionCount.toString(),
                            modifier = Modifier.weight(1f),
                        )
                        StatCard(
                            label = stringResource(R.string.stats_avg_per_day),
                            value = state.avgPerActiveDay.toString(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (state.dailyGoal > 0) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = stringResource(R.string.stats_daily_goal),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = if (state.todayWords >= state.dailyGoal) {
                                        stringResource(R.string.stats_goal_met)
                                    } else {
                                        stringResource(
                                            R.string.stats_goal_of,
                                            state.todayWords,
                                            state.dailyGoal,
                                        )
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                LinearProgressIndicator(
                                    progress = {
                                        (state.todayWords.toFloat() / state.dailyGoal)
                                            .coerceIn(0f, 1f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                )
                            }
                        }
                    }
                    ChartCard(title = stringResource(R.string.stats_chart_daily)) {
                        DailyColumnChart(daily = state.daily)
                    }
                    ChartCard(title = stringResource(R.string.stats_chart_cumulative)) {
                        CumulativeLineChart(daily = state.daily)
                    }
                    ChartCard(title = stringResource(R.string.stats_heatmap_title)) {
                        HeatmapGrid(heatmap = state.heatmap)
                    }
                    ChartCard(title = stringResource(R.string.stats_analytics_title)) {
                        AnalyticsList(analytics = state.analytics)
                    }
                    ChartCard(title = stringResource(R.string.stats_deadline_title)) {
                        DeadlineSection(
                            totalWords = state.totalWords,
                            targetWords = state.targetWords,
                            deadlineAt = state.deadlineAt,
                            onSetDeadline = { viewModel.setDeadline(it) },
                        )
                    }
                    ChartCard(title = stringResource(R.string.stats_sprint_title)) {
                        SprintSection()
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChartCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            content()
        }
    }
}

@Composable
private fun DailyColumnChart(daily: List<StatsViewModel.DayStat>) {
    val producer = remember { ChartEntryModelProducer() }
    LaunchedEffect(daily) {
        producer.setEntries(
            daily.mapIndexed { index, day ->
                FloatEntry(x = index.toFloat(), y = day.words.toFloat())
            },
        )
    }
    val labelFormatter = AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
        daily.getOrNull(value.toInt())?.date?.takeLast(5) ?: ""
    }
    Chart(
        chart = columnChart(),
        chartModelProducer = producer,
        startAxis = rememberStartAxis(),
        bottomAxis = rememberBottomAxis(valueFormatter = labelFormatter),
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(top = 8.dp),
    )
}

@Composable
private fun CumulativeLineChart(daily: List<StatsViewModel.DayStat>) {
    val producer = remember { ChartEntryModelProducer() }
    LaunchedEffect(daily) {
        var cumulative = 0
        producer.setEntries(
            daily.mapIndexed { index, day ->
                cumulative += day.words
                FloatEntry(x = index.toFloat(), y = cumulative.toFloat())
            },
        )
    }
    val labelFormatter = AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
        daily.getOrNull(value.toInt())?.date?.takeLast(5) ?: ""
    }
    Chart(
        chart = lineChart(),
        chartModelProducer = producer,
        startAxis = rememberStartAxis(),
        bottomAxis = rememberBottomAxis(valueFormatter = labelFormatter),
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(top = 8.dp),
    )
}

@Composable
private fun HeatmapGrid(heatmap: List<StatsViewModel.DayStat>) {
    val maxWords = (heatmap.maxOfOrNull { it.words } ?: 0).coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        heatmap.chunked(7).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { day ->
                    val intensity = (day.words.toFloat() / maxWords).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .background(
                                color = if (day.words > 0) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.25f + 0.75f * intensity)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = MaterialTheme.shapes.small,
                            ),
                    )
                }
                repeat(7 - week.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AnalyticsList(analytics: StatsViewModel.Analytics) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.stats_echoes) +
                if (analytics.echoWords.isEmpty()) {
                    " —"
                } else {
                    ": " + analytics.echoWords.joinToString(", ")
                },
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = stringResource(R.string.stats_adverbs, analytics.adverbCount),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = stringResource(R.string.stats_passive, analytics.passiveCount),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = stringResource(
                R.string.stats_avg_sentence,
                String.format(java.util.Locale.getDefault(), "%.1f", analytics.avgSentenceWords),
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeadlineSection(
    totalWords: Int,
    targetWords: Int,
    deadlineAt: Long?,
    onSetDeadline: (Long) -> Unit,
) {
    var pickerOpen by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (deadlineAt != null) {
            val daysLeft = java.time.Duration.between(
                java.time.Instant.now(),
                java.time.Instant.ofEpochMilli(deadlineAt),
            ).toDays().coerceAtLeast(0)
            val remaining = (targetWords - totalWords).coerceAtLeast(0)
            Text(
                text = stringResource(R.string.stats_deadline_days, daysLeft.toInt()),
                style = MaterialTheme.typography.bodyMedium,
            )
            if (daysLeft > 0 && remaining > 0) {
                Text(
                    text = stringResource(
                        R.string.stats_deadline_per_day,
                        (remaining / daysLeft).toInt(),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        } else {
            Text(
                text = stringResource(R.string.stats_deadline_none),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Button(onClick = { pickerOpen = true }) {
            Text(stringResource(R.string.stats_set_deadline))
        }
    }
    if (pickerOpen) {
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { pickerOpen = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let(onSetDeadline)
                        pickerOpen = false
                    },
                ) {
                    Text(stringResource(R.string.save))
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun SprintSection() {
    var totalSeconds by remember { mutableStateOf(25 * 60) }
    var remainingSeconds by remember { mutableStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running, totalSeconds) {
        if (running) {
            while (remainingSeconds > 0) {
                kotlinx.coroutines.delay(1000)
                remainingSeconds--
            }
            running = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(15, 25, 50).forEach { minutes ->
                FilterChip(
                    selected = totalSeconds == minutes * 60,
                    onClick = {
                        totalSeconds = minutes * 60
                        remainingSeconds = minutes * 60
                        running = false
                    },
                    label = { Text(stringResource(R.string.stats_sprint_minutes, minutes)) },
                )
            }
        }
        Text(
            text = "%02d:%02d".format(remainingSeconds / 60, remainingSeconds % 60),
            style = MaterialTheme.typography.headlineMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { running = !running }) {
                Text(
                    stringResource(
                        if (running) R.string.stats_sprint_pause else R.string.stats_sprint_start,
                    ),
                )
            }
            TextButton(
                onClick = {
                    running = false
                    remainingSeconds = totalSeconds
                },
            ) {
                Text(stringResource(R.string.reset))
            }
        }
    }
}
