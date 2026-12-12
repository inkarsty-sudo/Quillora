// File: app/src/main/java/com/quillora/novelwriter/ui/onboarding/WelcomeScreen.kt
// The first page of first-run onboarding — an exact reproduction of the
// approved design: deep-navy canvas, huge Baloo 2 headline, pill chips,
// the writer illustration over its wave, and the "Let's Write!" bottom
// sheet with the big circular arrow. Fixed colours: this page is its own
// dark stage on every device.

package com.quillora.novelwriter.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.Palette
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.draw.rotate
import kotlinx.coroutines.launch
import androidx.compose.runtime.remember
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.rememberPressScale

private val canvas = Color(0xFF071220)
private val sheetFill = Color(0xFF13202E)
private val inkWhite = Color(0xFFDCE6F8)
private val inkCyan = Color(0xFF6DD4E0)
private val chipFill = Color(0xFF102230)
private val chipBorder = Color(0xFF2C4159)

@Composable
fun WelcomeScreen(onNext: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvas),
    ) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Spacer(modifier = Modifier.height(28.dp))

            // The huge three-line headline: "Welcome / to / Quillora".
            val headlineTop = stringResource(R.string.welcome_headline_top)
            val headlineName = stringResource(R.string.app_name)
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = inkWhite)) {
                        append(headlineTop)
                    }
                    withStyle(SpanStyle(color = inkCyan)) {
                        append(headlineName)
                    }
                },
                fontFamily = BalooFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 52.sp,
                lineHeight = 48.sp,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(horizontal = 24.dp),
            )

            Spacer(modifier = Modifier.height(72.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Pill(
                    icon = {
                        Image(
                            painter = painterResource(R.drawable.ic_brand_quill),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(Color(0xFF6DD4E0)),
                            modifier = Modifier.size(15.dp),
                        )
                    },
                    label = stringResource(R.string.welcome_chip_beta),
                    filled = false,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Pill(
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = Color(0xFFBFF0F5),
                            modifier = Modifier.size(15.dp),
                        )
                    },
                    label = stringResource(R.string.welcome_chip_theme),
                    filled = true,
                )
            }

            Spacer(modifier = Modifier.height(63.dp))

            com.quillora.novelwriter.ui.components.WriterArt(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .aspectRatio(4f / 3f)
                    .align(Alignment.CenterHorizontally),
            )

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = stringResource(R.string.welcome_subtitle),
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 17.sp,
                color = inkWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(45.dp))
            Spacer(modifier = Modifier.weight(1f))
        }

        // Bottom sheet: "Let's Write!" + the big circular arrow.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(sheetFill)
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 20.dp, top = 34.dp, bottom = 30.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.welcome_cta),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 27.sp,
                    color = inkCyan,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onNext)
                        .padding(4.dp),
                )
                Spacer(modifier = Modifier.weight(1f))
                val press = rememberPressScale()
                val spin = remember { androidx.compose.animation.core.Animatable(0f) }
                val spinScope = androidx.compose.runtime.rememberCoroutineScope()
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .pressScale(press)
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFF0A5A66), Color(0xFF004450)),
                            ),
                            shape = CircleShape,
                        )
                        .bouncyClick(
                            press,
                            onClick = {
                                spinScope.launch {
                                    spin.animateTo(
                                        spin.value + 360f,
                                        androidx.compose.animation.core.spring(
                                            dampingRatio = 0.55f,
                                            stiffness = 190f,
                                        ),
                                    )
                                    onNext()
                                }
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = stringResource(R.string.welcome_cd_continue),
                        tint = Color(0xFFBFF0F5),
                        modifier = Modifier
                            .size(30.dp)
                            .rotate(spin.value),
                    )
                }
            }
        }
    }
}

@Composable
private fun Pill(icon: @Composable () -> Unit, label: String, filled: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(if (filled) chipFill else Color.Transparent)
            .then(
                if (filled) {
                    Modifier
                } else {
                    Modifier.border(1.5.dp, chipBorder, CircleShape)
                },
            )
            .padding(horizontal = 18.dp),
    ) {
        icon()
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontFamily = BalooFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = inkWhite,
        )
    }
}
