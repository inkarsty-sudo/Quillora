// File: app/src/main/java/com/quillora/novelwriter/ui/components/UpdateDialog.kt
// In-app update flow: check, download, and hand off to the Android installer.

package com.quillora.novelwriter.ui.components

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.quillora.novelwriter.data.preferences.userDataStore
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.WaveLoader
import com.quillora.novelwriter.core.update.UpdateChecker
import com.quillora.novelwriter.core.update.UpdateInstaller
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val info: UpdateChecker.UpdateInfo) : UpdateState
    data object Downloading : UpdateState
    data class ReadyToInstall(val file: File) : UpdateState
    data object Failed : UpdateState
}

class UpdateController(private val scope: CoroutineScope) {

    var state by mutableStateOf<UpdateState>(UpdateState.Idle)

    fun check(context: Context, silentUnlessUpdate: Boolean) {
        if (state is UpdateState.Checking || state is UpdateState.Downloading) return
        if (!silentUnlessUpdate) {
            state = UpdateState.Checking
        }
        val appContext = context.applicationContext
        scope.launch {
            val current = runCatching {
                appContext.packageManager.getPackageInfo(appContext.packageName, 0).versionName
            }.getOrNull() ?: "0.0.0"
            val info = withContext(Dispatchers.IO) {
                UpdateChecker.checkForUpdate(current)
            }
            state = when {
                info != null -> UpdateState.Available(info)
                silentUnlessUpdate -> UpdateState.Idle
                else -> UpdateState.UpToDate
            }
        }
    }

    fun download(context: Context, info: UpdateChecker.UpdateInfo) {
        val appContext = context.applicationContext
        val url = info.apkUrl
        if (url.isNullOrBlank()) {
            state = UpdateState.Failed
            return
        }
        state = UpdateState.Downloading
        scope.launch {
            val file = withContext(Dispatchers.IO) {
                UpdateInstaller.download(appContext, url)
            }
            state = if (file != null) {
                UpdateState.ReadyToInstall(file)
            } else {
                UpdateState.Failed
            }
        }
    }

    fun install(context: Context, file: File) {
        runCatching { UpdateInstaller.install(context.applicationContext, file) }
        state = UpdateState.Idle
    }

    fun dismiss() {
        if (state !is UpdateState.Downloading) {
            state = UpdateState.Idle
        }
    }

}

@Composable
fun rememberUpdateController(): UpdateController {
    val scope = rememberCoroutineScope()
    return remember(scope) { UpdateController(scope) }
}

/** Dialog for the update flow; renders nothing when idle. */
@Composable
fun UpdateDialog(controller: UpdateController, onDismiss: () -> Unit) {
    val context = LocalContext.current
    when (val state = controller.state) {
        UpdateState.Idle -> Unit
        UpdateState.Checking -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.update_title)) },
                text = {
                    Column {
                        Text(stringResource(R.string.update_checking))
                        Spacer(modifier = Modifier.height(12.dp))
                        WaveLoader()
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.cancel))
                    }
                },
            )
        }
        UpdateState.UpToDate -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.update_title)) },
                text = { Text(stringResource(R.string.update_up_to_date)) },
                confirmButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.update_close))
                    }
                },
            )
        }
        is UpdateState.Available -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = {
                    Text(stringResource(R.string.update_available, state.info.version))
                },
                text = {
                    Text(
                        text = state.info.notes.take(600),
                        style = MaterialTheme.typography.bodySmall,
                    )
                },
                confirmButton = {
                    TextButton(onClick = { controller.download(context, state.info) }) {
                        Text(stringResource(R.string.update_download))
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.update_later))
                    }
                },
            )
        }
        UpdateState.Downloading -> {
            AlertDialog(
                onDismissRequest = {},
                title = { Text(stringResource(R.string.update_title)) },
                text = {
                    Column {
                        Text(stringResource(R.string.update_downloading))
                        Spacer(modifier = Modifier.height(12.dp))
                        WaveLoader()
                    }
                },
                confirmButton = {},
            )
        }
        is UpdateState.ReadyToInstall -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.update_title)) },
                text = { Text(stringResource(R.string.update_install_prompt)) },
                confirmButton = {
                    TextButton(onClick = { controller.install(context, state.file) }) {
                        Text(stringResource(R.string.update_install))
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.update_close))
                    }
                },
            )
        }
        UpdateState.Failed -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.update_title)) },
                text = { Text(stringResource(R.string.update_failed)) },
                confirmButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.update_close))
                    }
                },
            )
        }
    }
}

/** Silently checks on first composition; shows the dialog only when an update exists. */
@Composable
fun AutoUpdateCheck() {
    val controller = rememberUpdateController()
    val started = remember { mutableStateOf(false) }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        if (!started.value) {
            started.value = true
            val updatesOn = context.userDataStore.data.first()[
                com.quillora.novelwriter.data.preferences.UserPreferenceKeys.UPDATES_SERVICES,
            ] ?: true
            if (updatesOn) {
                controller.check(context, silentUnlessUpdate = true)
            }
        }
    }
    UpdateDialog(controller = controller, onDismiss = { controller.dismiss() })
}
