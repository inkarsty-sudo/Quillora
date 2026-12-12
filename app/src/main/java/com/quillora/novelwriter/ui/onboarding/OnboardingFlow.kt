// File: app/src/main/java/com/quillora/novelwriter/ui/onboarding/OnboardingFlow.kt
// The guided setup flow — five pages in the approved dark stage design:
// pen name, notifications, backup, optional online services and the final
// "All Set!" celebration. Each page reproduces its reference layout: big
// Baloo 2 headline, the tilted-card illustration family, and the bottom
// sheet with the step counter and its big teal button.

package com.quillora.novelwriter.ui.onboarding

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.layout.aspectRatio
import com.quillora.novelwriter.R
import com.quillora.novelwriter.data.preferences.UserPreferenceKeys
import com.quillora.novelwriter.data.preferences.userDataStore
import com.quillora.novelwriter.core.theme.BalooFamily
import androidx.datastore.preferences.core.edit
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.rememberPressScale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val EmphasizedDecelerate = androidx.compose.animation.core.CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
private val EmphasizedAccelerate = androidx.compose.animation.core.CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
private val canvas = Color(0xFF071220)
private val sheetFill = Color(0xFF13202E)
private val inkWhite = Color(0xFFDCE6F8)
private val inkCyan = Color(0xFF6DD4E0)
private val bodyText = Color(0xFFB3BFCF)
private val cardFill = Color(0xFF1F2B39)
private val badgeFill = Color(0xFF263241)
private val tealButton = Color(0xFF004F5A)
private val lightButton = Color(0xFF74D6E3)
private val placeholderGray = Color(0xFF8E9FBB)
private val dimText = Color(0xFF7E8EA2)

@Composable
fun OnboardingFlowScreen(
    onCompleted: () -> Unit,
    viewModel: OnboardingFlowViewModel = hiltViewModel(),
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    val context = LocalContext.current
    var notifGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> notifGranted = granted }
    val services by viewModel.services.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvas),
    ) {
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (
                    slideInHorizontally(
                        animationSpec = tween(420, easing = EmphasizedDecelerate),
                    ) { it / 3 } + fadeIn(tween(320, easing = EmphasizedDecelerate))
                    ) togetherWith
                    (
                        slideOutHorizontally(
                            animationSpec = tween(200, easing = EmphasizedAccelerate),
                        ) { -it / 3 } + fadeOut(tween(160, easing = EmphasizedAccelerate))
                        )
            },
            label = "flow_step",
        ) { s ->
            when (s) {
                0 -> Box(modifier = Modifier.fillMaxSize()) { PenNamePage(
                    name = viewModel.penName,
                    onName = viewModel::updatePenName,
                    onNext = { step = 1 },
                )
                }
                1 -> Box(modifier = Modifier.fillMaxSize()) { NotificationsPage(
                    granted = notifGranted,
                    onEnable = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                    onNext = { step = 2 },
                )
                }
                2 -> Box(modifier = Modifier.fillMaxSize()) { BackupPage(
                    onImport = { uri -> viewModel.importBackup(uri) { } },
                    onNext = { step = 3 },
                )
                }
                3 -> Box(modifier = Modifier.fillMaxSize()) { ServicesPage(
                    services = services,
                    onSpell = viewModel::setOnlineSpell,
                    onAi = viewModel::setAi,
                    onUpdates = viewModel::setUpdates,
                    onNext = { step = 4 },
                )
                }
                else -> Box(modifier = Modifier.fillMaxSize()) { AllSetPage(
                    onDone = {
                        viewModel.complete()
                        onCompleted()
                    },
                )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- pages

@Composable
private fun PenNamePage(
    name: String,
    onName: (String) -> Unit,
    onNext: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = stringResource(R.string.penname_top),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 44.sp,
            lineHeight = 42.sp,
            color = inkWhite,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        Text(
            text = stringResource(R.string.penname_accent),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 44.sp,
            lineHeight = 42.sp,
            color = inkCyan,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        Spacer(modifier = Modifier.height(57.dp))

        // The pen-name field: pill with pencil, divider, then the input.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(58.dp)
                .clip(CircleShape)
                .background(Color(0xFF102131))
                .border(1.5.dp, Color(0xFF26384C), CircleShape)
                .padding(horizontal = 20.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null,
                tint = placeholderGray,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .height(26.dp)
                    .background(Color(0xFF3A4B60)),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (name.isEmpty()) {
                    Text(
                        text = stringResource(R.string.penname_hint),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp,
                        color = placeholderGray,
                    )
                }
                BasicTextField(
                    value = name,
                    onValueChange = onName,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp,
                        color = inkWhite,
                    ),
                    cursorBrush = SolidColor(inkCyan),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(modifier = Modifier.height(61.dp))
        com.quillora.novelwriter.ui.components.PenArt(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .aspectRatio(3f / 2f)
                .align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(30.dp))
        Text(
            text = stringResource(R.string.penname_subtitle),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 17.sp,
            color = inkWhite,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.weight(1f))
    }
    FlowSheet(
        label = stringResource(R.string.penname_skip),
        labelColor = inkWhite,
        button = SheetButton.ARROW,
        circle = true,
        onClick = onNext,
    )
}

@Composable
private fun NotificationsPage(
    granted: Boolean,
    onEnable: () -> Unit,
    onNext: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(36.dp))
        Text(
            text = stringResource(R.string.notif_title),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 36.sp,
            color = inkWhite,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.notif_body),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 17.sp,
            lineHeight = 24.sp,
            color = bodyText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 34.dp),
        )
        Spacer(modifier = Modifier.height(42.dp))
        FlowArt(kind = ArtKind.NOTIFICATIONS)
        Spacer(modifier = Modifier.height(46.dp))
        if (granted) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF1D2939))
                    .padding(horizontal = 28.dp, vertical = 15.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = dimText,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.notif_granted),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp,
                    color = dimText,
                )
            }
        } else {
            val press = rememberPressScale()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .pressScale(press)
                    .clip(CircleShape)
                    .background(Color(0x1A6DD4E0))
                    .border(1.5.dp, Color(0x666DD4E0), CircleShape)
                    .bouncyClick(press, onClick = onEnable)
                    .padding(horizontal = 28.dp, vertical = 15.dp),
            ) {
                Text(
                    text = stringResource(R.string.notif_enable),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp,
                    color = inkCyan,
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
    }
    FlowSheet(
        label = stringResource(R.string.flow_step_of, 2, 5),
        labelColor = bodyText,
        button = SheetButton.ARROW,
        circle = false,
        onClick = onNext,
    )
}

@Composable
private fun BackupPage(
    onImport: (android.net.Uri) -> Unit,
    onNext: () -> Unit,
) {
    val context = LocalContext.current
    var status by remember { mutableStateOf<Int?>(null) }
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onImport(uri)
            status = R.string.backup_restored
        } else {
            status = null
        }
    }
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            text = stringResource(R.string.backup_title),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 38.sp,
            lineHeight = 42.sp,
            color = inkWhite,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = stringResource(R.string.backup_body),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 17.sp,
            lineHeight = 24.sp,
            color = bodyText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        )
        Spacer(modifier = Modifier.height(36.dp))
        FlowArt(kind = ArtKind.BACKUP)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.backup_skip),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 19.sp,
            color = Color(0xFF72C8D5),
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onNext)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        )
        Spacer(modifier = Modifier.height(18.dp))
        val press = rememberPressScale()
        Box(
            modifier = Modifier
                .pressScale(press)
                .clip(CircleShape)
                .background(lightButton)
                .bouncyClick(press, onClick = { picker.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) })
                .padding(horizontal = 42.dp, vertical = 15.dp),
        ) {
            Text(
                text = stringResource(R.string.backup_import),
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = Color(0xFF06222B),
            )
        }
        status?.let { res ->
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(res),
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = bodyText,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
    FlowSheet(
        label = stringResource(R.string.flow_step_of, 3, 5),
        labelColor = bodyText,
        button = SheetButton.ARROW,
        circle = false,
        onClick = onNext,
    )
}

@Composable
private fun ServicesPage(
    services: ServiceFlags,
    onSpell: (Boolean) -> Unit,
    onAi: (Boolean) -> Unit,
    onUpdates: (Boolean) -> Unit,
    onNext: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(46.dp))
        Text(
            text = stringResource(R.string.services_title),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = inkWhite,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.services_body),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 23.sp,
            color = bodyText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        )
        Spacer(modifier = Modifier.height(28.dp))
        ServiceCard(
            icon = Icons.Default.Edit,
            title = stringResource(R.string.services_spell_title),
            desc = stringResource(R.string.services_spell_desc),
            checked = services.onlineSpell,
            onCheckedChange = onSpell,
        )
        ServiceCard(
            icon = Icons.Default.AutoAwesome,
            title = stringResource(R.string.services_ai_title),
            desc = stringResource(R.string.services_ai_desc),
            checked = services.ai,
            onCheckedChange = onAi,
        )
        ServiceCard(
            icon = Icons.Default.ShowChart,
            title = stringResource(R.string.services_updates_title),
            desc = stringResource(R.string.services_updates_desc),
            checked = services.updates,
            onCheckedChange = onUpdates,
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
    FlowSheet(
        label = stringResource(R.string.flow_step_of, 4, 5),
        labelColor = bodyText,
        button = SheetButton.ARROW,
        circle = false,
        onClick = onNext,
    )
}

@Composable
private fun ServiceCard(
    icon: ImageVector,
    title: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 7.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(cardFill)
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = inkCyan,
            modifier = Modifier.size(28.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = inkWhite,
            )
            Text(
                text = desc,
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                color = bodyText,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF00373E),
                checkedTrackColor = Color(0xFF77D5E1),
                checkedBorderColor = Color(0xFF77D5E1),
                uncheckedThumbColor = Color(0xFF8E9FBB),
                uncheckedTrackColor = Color(0xFF33414F),
                uncheckedBorderColor = Color(0xFF33414F),
            ),
        )
    }
}

@Composable
private fun AllSetPage(onDone: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.weight(0.55f))
        Text(
            text = stringResource(R.string.allset_title),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 38.sp,
            color = inkWhite,
        )
        Spacer(modifier = Modifier.height(26.dp))
        FlowArt(kind = ArtKind.ALLSET)
        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = stringResource(R.string.allset_subtitle),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            color = bodyText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        )
        Spacer(modifier = Modifier.weight(1f))
    }
    FlowSheet(
        label = stringResource(R.string.flow_step_of, 5, 5),
        labelColor = bodyText,
        button = SheetButton.CHECK,
        circle = false,
        onClick = onDone,
    )
}

// ------------------------------------------------------------- sheet

private enum class SheetButton { ARROW, CHECK }

@Composable
private fun FlowSheet(
    label: String,
    labelColor: Color,
    button: SheetButton,
    circle: Boolean,
    onClick: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(sheetFill)
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 20.dp, top = 24.dp, bottom = 22.dp),
        ) {
            Text(
                text = label,
                fontFamily = BalooFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 19.sp,
                color = labelColor,
            )
            Spacer(modifier = Modifier.weight(1f))
            val press = rememberPressScale()
            val spin = remember { androidx.compose.animation.core.Animatable(0f) }
            val spinScope = androidx.compose.runtime.rememberCoroutineScope()
            Box(
                modifier = Modifier
                    .size(if (circle) 72.dp else 88.dp)
                    .pressScale(press)
                    .clip(if (circle) CircleShape else RoundedCornerShape(28.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF0A5A66), Color(0xFF004450)),
                        ),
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
                                onClick()
                            }
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (button == SheetButton.CHECK) {
                        Icons.Default.Check
                    } else {
                        Icons.Default.ArrowForward
                    },
                    contentDescription = stringResource(R.string.flow_cd_next),
                    tint = Color(0xFFBFF0F5),
                    modifier = Modifier
                        .size(if (circle) 30.dp else 34.dp)
                        .rotate(spin.value),
                )
            }
        }
    }
}

// --------------------------------------------------------------- art

private enum class ArtKind { NOTIFICATIONS, BACKUP, ALLSET }

/**
 * The tilted-card illustration family from the reference designs: one big
 * rounded card with a bold outline icon in a ringed circle, plus small
 * floating badges — adapted to Quillora's writing symbols.
 */
@Composable
private fun FlowArt(kind: ArtKind) {
    Box(
        modifier = Modifier
            .fillMaxWidth(0.86f)
            .height(232.dp),
        contentAlignment = Alignment.Center,
    ) {
        // The big tilted card.
        Box(
            modifier = Modifier
                .size(width = 240.dp, height = 170.dp)
                .rotate(-6f)
                .shadow(8.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(cardFill),
        )
        // The main ringed circle with the page's icon.
        Box(
            modifier = Modifier
                .size(118.dp)
                .clip(CircleShape)
                .background(Color(0xFF101D2C))
                .border(5.dp, inkCyan, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            val mainIcon = when (kind) {
                ArtKind.NOTIFICATIONS -> Icons.Default.Notes
                ArtKind.BACKUP -> Icons.Default.UploadFile
                ArtKind.ALLSET -> Icons.Default.Check
            }
            Icon(
                imageVector = mainIcon,
                contentDescription = null,
                tint = inkCyan,
                modifier = Modifier.size(if (kind == ArtKind.ALLSET) 58.dp else 52.dp),
            )
        }
        // Floating badges — top-left, top-right, bottom-left, bottom-right.
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 4.dp, top = 12.dp)
                .size(74.dp)
                .clip(CircleShape)
                .background(badgeFill),
            contentAlignment = Alignment.Center,
        ) {
            val tlIcon = when (kind) {
                ArtKind.NOTIFICATIONS -> Icons.Default.Edit
                ArtKind.BACKUP -> Icons.Default.FormatListBulleted
                ArtKind.ALLSET -> Icons.Default.Favorite
            }
            Icon(
                imageVector = tlIcon,
                contentDescription = null,
                tint = if (kind == ArtKind.ALLSET) Color(0xFFB3BED2) else dimText,
                modifier = Modifier.size(30.dp),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 8.dp, top = 6.dp)
                .size(width = 70.dp, height = 54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(badgeFill),
            contentAlignment = Alignment.Center,
        ) {
            val trIcon = when (kind) {
                ArtKind.NOTIFICATIONS -> Icons.Default.MenuBook
                ArtKind.BACKUP -> Icons.Default.Notes
                ArtKind.ALLSET -> Icons.Default.Favorite
            }
            Icon(
                imageVector = trIcon,
                contentDescription = null,
                tint = Color(0xFFB3BED2),
                modifier = Modifier.size(28.dp),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, bottom = 8.dp)
                .size(66.dp)
                .clip(CircleShape)
                .background(badgeFill),
            contentAlignment = Alignment.Center,
        ) {
            val blIcon = when (kind) {
                ArtKind.NOTIFICATIONS -> Icons.Default.Star
                ArtKind.BACKUP -> Icons.Default.ShowChart
                ArtKind.ALLSET -> Icons.Default.Settings
            }
            Icon(
                imageVector = blIcon,
                contentDescription = null,
                tint = if (kind == ArtKind.ALLSET) Color(0xFFB8C4F0) else dimText,
                modifier = Modifier.size(28.dp),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 4.dp, bottom = 12.dp)
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0xFF14222E)),
            contentAlignment = Alignment.Center,
        ) {
            val brIcon = when (kind) {
                ArtKind.NOTIFICATIONS -> Icons.Default.AutoAwesome
                ArtKind.BACKUP -> Icons.Default.Settings
                ArtKind.ALLSET -> Icons.Default.Celebration
            }
            Icon(
                imageVector = brIcon,
                contentDescription = null,
                tint = inkCyan,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

// -------------------------------------------------- shared off-state

@Composable
fun ServiceOffScreen(
    title: String,
    body: String,
    enableLabel: String,
    onEnable: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvas),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = dimText,
                modifier = Modifier.size(56.dp),
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = title,
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = inkWhite,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = body,
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = bodyText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 36.dp),
            )
            Spacer(modifier = Modifier.height(26.dp))
            val press = rememberPressScale()
            Box(
                modifier = Modifier
                    .pressScale(press)
                    .clip(CircleShape)
                    .background(lightButton)
                    .bouncyClick(press, onClick = onEnable)
                    .padding(horizontal = 32.dp, vertical = 14.dp),
            ) {
                Text(
                    text = enableLabel,
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF06222B),
                )
            }
        }
    }
}

/**
 * Gate for the AI assistant: when the optional service is off (from setup),
 * show the off-state instead of the assistant. Enable writes the pref.
 */
@Composable
fun AiServiceGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var enabled by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(Unit) {
        enabled = context.userDataStore.data.first()[UserPreferenceKeys.AI_SERVICES] ?: true
    }
    when (enabled) {
        null -> Box(modifier = Modifier.fillMaxSize().background(canvas))
        true -> content()
        else -> ServiceOffScreen(
            title = stringResource(R.string.ai_off_title),
            body = stringResource(R.string.ai_off_body),
            enableLabel = stringResource(R.string.ai_off_enable),
            onEnable = {
                scope.launch {
                    context.userDataStore.edit { it[UserPreferenceKeys.AI_SERVICES] = true }
                    enabled = true
                }
            },
        )
    }
}
