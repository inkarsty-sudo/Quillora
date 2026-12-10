// File: app/src/main/java/com/quillora/novelwriter/ui/tools/NameGeneratorScreen.kt
// Character name generator with style and gender filters plus copy-to-clipboard.

package com.quillora.novelwriter.ui.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.WaveTopBar
import com.quillora.novelwriter.core.utils.NameGenerator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NameGeneratorScreen(onBack: () -> Unit) {
    var style by remember { mutableStateOf(NameGenerator.Style.FANTASY) }
    var gender by remember { mutableStateOf(NameGenerator.Gender.ANY) }
    var names by remember {
        mutableStateOf(NameGenerator.generate(style, gender))
    }
    val clipboard = LocalClipboardManager.current

    Scaffold(
        topBar = {
            WaveTopBar(
                title = { Text(stringResource(R.string.names_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { names = NameGenerator.generate(style, gender) },
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.names_generate),
                        )
                    }
                },
            )
        },
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(16.dp),
        ) {
            Text(
                text = stringResource(R.string.names_style),
                style = MaterialTheme.typography.labelLarge,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NameGenerator.Style.entries.forEach { entry ->
                    FilterChip(
                        selected = style == entry,
                        onClick = {
                            style = entry
                            names = NameGenerator.generate(entry, gender)
                        },
                        label = { Text(entry.label) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = gender == NameGenerator.Gender.ANY,
                    onClick = {
                        gender = NameGenerator.Gender.ANY
                        names = NameGenerator.generate(style, gender)
                    },
                    label = { Text(stringResource(R.string.names_any)) },
                )
                FilterChip(
                    selected = gender == NameGenerator.Gender.FEMININE,
                    onClick = {
                        gender = NameGenerator.Gender.FEMININE
                        names = NameGenerator.generate(style, gender)
                    },
                    label = { Text(stringResource(R.string.names_feminine)) },
                )
                FilterChip(
                    selected = gender == NameGenerator.Gender.MASCULINE,
                    onClick = {
                        gender = NameGenerator.Gender.MASCULINE
                        names = NameGenerator.generate(style, gender)
                    },
                    label = { Text(stringResource(R.string.names_masculine)) },
                )
            }
            Button(
                onClick = {
                    clipboard.setText(AnnotatedString(names.joinToString("\n")))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
            ) {
                Text(stringResource(R.string.copy))
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(names) { name ->
                    Text(
                        text = name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                    )
                }
            }
        }
    }
}
