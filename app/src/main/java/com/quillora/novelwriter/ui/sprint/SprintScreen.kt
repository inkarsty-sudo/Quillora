// File: app/src/main/java/com/quillora/novelwriter/ui/sprint/SprintScreen.kt
package com.quillora.novelwriter.ui.sprint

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.WaveTopBar
import kotlinx.coroutines.delay

/**
 * Focus sprint: pick a duration, run the countdown, come back to a finished scene.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SprintScreen(onBack: () -> Unit) {
    val durations = listOf(15, 25, 45, 60)
    var totalSeconds by remember { mutableStateOf(25 * 60) }
    var remaining by remember { mutableStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running && remaining > 0) {
            delay(1000)
            remaining -= 1
            if (remaining <= 0) {
                remaining = 0
                running = false
                finished = true
            }
        }
    }

    Scaffold(
        topBar = {
            WaveTopBar(
                title = { Text(stringResource(R.string.sprint_title)) },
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
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.sprint_pick),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                durations.forEach { minutes ->
                    FilterChip(
                        selected = totalSeconds == minutes * 60,
                        onClick = {
                            totalSeconds = minutes * 60
                            remaining = minutes * 60
                            running = false
                            finished = false
                        },
                        label = { Text(stringResource(R.string.sprint_minutes, minutes)) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = {
                        if (totalSeconds == 0) {
                            0f
                        } else {
                            remaining.toFloat() / totalSeconds.toFloat()
                        }
                    },
                    modifier = Modifier.size(220.dp),
                    strokeWidth = 8.dp,
                )
                Text(
                    text = String.format(
                        java.util.Locale.getDefault(),
                        "%02d:%02d",
                        remaining / 60,
                        remaining % 60,
                    ),
                    style = MaterialTheme.typography.displayMedium,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (finished) {
                Text(
                    text = stringResource(R.string.sprint_done),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        if (finished) {
                            remaining = totalSeconds
                            finished = false
                            running = true
                        } else {
                            running = !running
                        }
                    },
                ) {
                    Text(
                        text = stringResource(
                            when {
                                running -> R.string.sprint_pause
                                finished -> R.string.sprint_start
                                remaining < totalSeconds -> R.string.sprint_resume
                                else -> R.string.sprint_start
                            },
                        ),
                    )
                }
                OutlinedButton(
                    onClick = {
                        running = false
                        finished = false
                        remaining = totalSeconds
                    },
                ) {
                    Text(stringResource(R.string.sprint_reset))
                }
            }
        }
    }
}
