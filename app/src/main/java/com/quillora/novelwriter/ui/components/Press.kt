// File: app/src/main/java/com/quillora/novelwriter/ui/components/Press.kt
// PixelPlayer-inspired touch language: springy press-scale feedback, oversized
// pill buttons and big selectable cards. Every tappable surface gets a joyful,
// physical response — the animation guide's "ripple, expanding, morphing" made
// touchable.

package com.quillora.novelwriter.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * State for springy press-scale feedback. Feed its [interactionSource] into the
 * clickable that owns the surface so presses shrink the whole thing and
 * releases bounce it back — the physical "animation on click" language.
 */
@Stable
class PressScaleState internal constructor(
    val interactionSource: MutableInteractionSource,
    internal val scale: Animatable<Float, androidx.compose.animation.core.AnimationVector1D>,
)

@Composable
fun rememberPressScale(): PressScaleState {
    val state = remember {
        PressScaleState(
            interactionSource = MutableInteractionSource(),
            scale = Animatable(1f),
        )
    }
    LaunchedEffect(state) {
        state.interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> state.scale.animateTo(
                    0.93f,
                    spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 1400f),
                )
                is PressInteraction.Release,
                is PressInteraction.Cancel,
                -> state.scale.animateTo(
                    1f,
                    spring(dampingRatio = 0.62f, stiffness = 900f),
                )
                else -> Unit
            }
        }
    }
    return state
}

/** Scales the node down while [state] is pressed. */
@Composable
fun Modifier.pressScale(state: PressScaleState): Modifier = scale(state.scale.value)

/**
 * Click handler wired to [state]'s interaction source so [pressScale] reacts.
 * Use together: `Modifier.pressScale(state).bouncyClick(state, onClick = …)`.
 */
@Composable
fun Modifier.bouncyClick(
    state: PressScaleState,
    enabled: Boolean = true,
    indication: Indication? = LocalIndication.current,
    onClick: () -> Unit,
): Modifier = clickable(
    interactionSource = state.interactionSource,
    indication = indication,
    enabled = enabled,
    onClick = onClick,
)

/**
 * The oversized pill button: 56dp tall, full pill, bold label — the primary
 * action language everywhere (onboarding, dialogs, empty states).
 */
@Composable
fun BigPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = true,
    gradient: Boolean = false,
    enabled: Boolean = true,
) {
    val press = rememberPressScale()
    val container = when {
        !enabled -> MaterialTheme.colorScheme.surfaceContainerHighest
        emphasized -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val content = when {
        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        emphasized -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }
    val shape = CircleShape
    val base = if (gradient && enabled && emphasized) {
        Modifier.background(brush = com.quillora.novelwriter.core.theme.Brand.blueGradient, shape = shape)
    } else {
        Modifier.background(container, shape)
    }
    Box(
        modifier = modifier
            .height(56.dp)
            .pressScale(press)
            .then(base)
            .bouncyClick(press, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 28.dp),
        )
    }
}

/** The big round action button — 64dp circle with a tinted surface. */
@Composable
fun BigCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable BoxScope.() -> Unit,
) {
    val press = rememberPressScale()
    Box(
        modifier = modifier
            .size(size)
            .pressScale(press)
            .background(containerColor, CircleShape)
            .bouncyClick(press, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides contentColor,
        ) {
            content()
        }
    }
}

/**
 * A big selectable card for guided choices (genre, status, goals): 28dp
 * rounded rectangle, bold label, primary-container fill when selected.
 */
@Composable
fun SelectableChoiceCard(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val press = rememberPressScale()
    val shape = RoundedCornerShape(28.dp)
    Surface(
        shape = shape,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        modifier = modifier.pressScale(press).bouncyClick(press, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (selected) {
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
