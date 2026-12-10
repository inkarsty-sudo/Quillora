// File: app/src/main/java/com/quillora/novelwriter/ui/editor/SpellCheckDialog.kt
// Spelling dialog: language picker, offline/online check and tap-to-replace suggestions.

package com.quillora.novelwriter.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import com.quillora.novelwriter.data.preferences.UserPreferenceKeys
import com.quillora.novelwriter.data.preferences.userDataStore
import kotlinx.coroutines.flow.first
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.spellcheck.SpellChecker
import com.quillora.novelwriter.core.spellcheck.SpellIssue
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun SpellCheckDialog(
    text: String,
    onReplace: (start: Int, end: Int, replacement: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var lang by remember {
        mutableStateOf(
            Locale.getDefault().language
                .takeIf { it in SpellChecker.languages } ?: "en",
        )
    }
    val spellContext = LocalContext.current
    var online by remember { mutableStateOf(false) }
    var spellServiceOn by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val prefs = spellContext.userDataStore.data.first()
        spellServiceOn = prefs[UserPreferenceKeys.ONLINE_SPELL_SERVICES] ?: true
        online = spellServiceOn
    }
    var running by remember { mutableStateOf(false) }
    var issues by remember { mutableStateOf<List<SpellIssue>>(emptyList()) }
    var checked by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.spellcheck_title)) },
        text = {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SpellChecker.languages.forEach { code ->
                        FilterChip(
                            selected = lang == code,
                            onClick = {
                                lang = code
                                checked = false
                                issues = emptyList()
                            },
                            label = { Text(code.uppercase()) },
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    if (spellServiceOn) {
                        Switch(checked = online, onCheckedChange = { online = it })
                    }
                    Text(
                        text = stringResource(R.string.spellcheck_online),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
                Button(
                    onClick = {
                        running = true
                        checked = true
                        scope.launch {
                            issues = SpellChecker.check(context, text, lang, online)
                            running = false
                        }
                    },
                    enabled = !running,
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    Text(stringResource(R.string.spellcheck_run))
                }
                when {
                    running -> CircularProgressIndicator(modifier = Modifier.padding(top = 12.dp))
                    !checked -> Unit
                    issues.isEmpty() -> Text(
                        text = stringResource(R.string.spellcheck_clean),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                    else -> LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                    ) {
                        items(issues, key = { it.start to it.end }) { issue ->
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Text(
                                    text = "“" + issue.word + "” — " + issue.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    issue.suggestions.take(4).forEach { suggestion ->
                                        SuggestionChip(
                                            onClick = {
                                                onReplace(issue.start, issue.end, suggestion)
                                            },
                                            label = { Text(suggestion) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        },
    )
}
