// File: app/src/main/java/com/quillora/novelwriter/ui/splash/SplashScreen.kt
// Editorial title page: wordmark, rule, tagline — then onward.

package com.quillora.novelwriter.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.WaveDivider
import com.quillora.novelwriter.ui.components.OrnamentDivider
import com.quillora.novelwriter.ui.components.QuilloraLogo
import com.quillora.novelwriter.ui.components.SectionLabel
import kotlinx.coroutines.delay

private const val SPLASH_DELAY_MS = 700L

@Composable
fun SplashScreen(
    onFinished: (onboardingCompleted: Boolean) -> Unit,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val showErrorContinue = uiState is SplashViewModel.UiState.Error
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val enterAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 550),
    )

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

    Box(modifier = Modifier.fillMaxSize()) {
    com.quillora.novelwriter.ui.components.MaterialBackdrop(modifier = Modifier.fillMaxSize())
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        QuilloraLogo(size = 112.dp, alpha = enterAlpha)
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = enterAlpha),
        )
        Spacer(modifier = Modifier.height(14.dp))
        WaveDivider(
            modifier = Modifier
                .width(140.dp)
                .height(12.dp)
                .alpha(enterAlpha),
        )
        Spacer(modifier = Modifier.height(14.dp))
        com.quillora.novelwriter.core.theme.RibbonDots(
            modifier = Modifier.alpha(enterAlpha),
            dotSize = 9.dp,
        )
        Spacer(modifier = Modifier.height(14.dp))
        SectionLabel(text = stringResource(R.string.tagline))
        if (showErrorContinue) {
            Spacer(modifier = Modifier.height(24.dp))
            TextButton(onClick = { onFinished(false) }) {
                Text(
                    text = stringResource(R.string.splash_error_continue),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
    }
}
