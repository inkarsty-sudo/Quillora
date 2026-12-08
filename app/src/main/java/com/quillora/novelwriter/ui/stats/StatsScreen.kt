// File: app/src/main/java/com/quillora/novelwriter/ui/stats/StatsScreen.kt
// Statistics screen: summary cards plus Vico column and line charts of the last 14 days.

package com.quillora.novelwriter.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
            TopAppBar(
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
