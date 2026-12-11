// File: app/src/main/java/com/quillora/novelwriter/MainActivity.kt
// Single Activity: edge-to-edge Compose host, theme application, and ACTION_SEND -> inbox handling.

package com.quillora.novelwriter

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import kotlinx.coroutines.flow.first
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.core.theme.AppTheme
import com.quillora.novelwriter.core.theme.QuilloraTheme
import com.quillora.novelwriter.ui.main.MainViewModel
import com.quillora.novelwriter.ui.lock.LockGate
import com.quillora.novelwriter.ui.navigation.QuilloraNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    @javax.inject.Inject
    lateinit var observeOnboardingUseCase: com.quillora.novelwriter.domain.usecase.ObserveOnboardingUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (com.quillora.novelwriter.core.crash.CrashReporter.showIfPresent(this)) {
            return
        }
        enableEdgeToEdge()
        addOnNewIntentListener { intent -> runCatching { handleShareIntent(intent) } }
        runCatching { handleShareIntent(intent) }

        // No splash screen: decide the first destination in microseconds and go.
        val onboardingCompleted = kotlinx.coroutines.runBlocking(kotlinx.coroutines.Dispatchers.IO) {
            observeOnboardingUseCase().first()
        }

        setContent {
            val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(Unit) {
                mainViewModel.inboxEvents.collect { messageRes ->
                    snackbarHostState.showSnackbar(getString(messageRes))
                }
            }

            val successState = uiState as? MainViewModel.UiState.Success
            val theme = successState?.theme ?: AppTheme.MIDNIGHT
            val design = successState?.design ?: com.quillora.novelwriter.core.theme.AppDesign.CLASSIC
            val accent = successState?.accentColor
            androidx.compose.runtime.LaunchedEffect(accent) {
                if (accent != null) {
                    com.quillora.novelwriter.core.theme.StageAccentState.current =
                        com.quillora.novelwriter.core.theme.StageAccentState.fromColor(
                            androidx.compose.ui.graphics.Color(accent),
                        )
                }
            }
            QuilloraTheme {
                val selectionColor = MaterialTheme.colorScheme.primary
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.foundation.text.selection.LocalTextSelectionColors provides
                        androidx.compose.foundation.text.selection.TextSelectionColors(
                            handleColor = selectionColor,
                            backgroundColor = selectionColor.copy(alpha = 0.20f),
                        ),
                ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    LockGate(content = { QuilloraNavHost(onboardingCompleted = onboardingCompleted) })
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
                com.quillora.novelwriter.ui.components.AutoUpdateCheck()
                }
            }
        }
    }

    private fun handleShareIntent(intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_SEND -> {
                val text = intent.getStringExtra(Intent.EXTRA_TEXT)
                val uri = extractSingleUri(intent)
                mainViewModel.onShareReceived(text, listOfNotNull(uri))
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                val text = intent.getStringExtra(Intent.EXTRA_TEXT)
                val uris = extractUriList(intent)
                mainViewModel.onShareReceived(text, uris)
            }
        }
    }

    private fun extractSingleUri(intent: Intent): Uri? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_STREAM)
        }

    private fun extractUriList(intent: Intent): List<Uri> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java).orEmpty()
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM).orEmpty()
        }
}
