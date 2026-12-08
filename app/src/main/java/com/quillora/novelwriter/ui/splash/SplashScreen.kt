// File: app/src/main/java/com/quillora/novelwriter/ui/splash/SplashScreen.kt
// Branded splash with logo and tagline, then routes to Onboarding or Home.

package com.quillora.novelwriter.ui.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.QuilloraLogo
import kotlinx.coroutines.delay

private const val SPLASH_DELAY_MS = 700L

@Composable
fun SplashScreen(
    onFinished: (onboardingCompleted: Boolean) -> Unit,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is SplashViewModel.UiState.Success -> {
                delay(SPLASH_DELAY_MS)
                onFinished(state.onboardingCompleted)
            }
            is SplashViewModel.UiState.Error -> {
                // Stay on screen; the user can continue manually.
            }
            SplashViewModel.UiState.Loading -> Unit
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        QuilloraLogo(size = 120.dp)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.tagline),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (uiState is SplashViewModel.UiState.Error) {
            Spacer(modifier = Modifier.height(32.dp))
            TextButton(onClick = { onFinished(false) }) {
                Text(text = stringResource(R.string.splash_error_continue))
            }
        }
    }
}
