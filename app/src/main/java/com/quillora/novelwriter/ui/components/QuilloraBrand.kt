// File: app/src/main/java/com/quillora/novelwriter/ui/components/QuilloraBrand.kt
// Reusable brand mark and tagline composables.

package com.quillora.novelwriter.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quillora.novelwriter.R

@Composable
fun QuilloraLogo(
    size: Dp,
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
) {
    Image(
        painter = painterResource(R.drawable.ic_launcher_fg_sapphire),
        contentDescription = stringResource(R.string.content_description_logo),
        alpha = alpha,
        modifier = modifier.size(size),
    )
}

@Composable
fun QuilloraTagline(
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(R.string.tagline),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier,
    )
}
