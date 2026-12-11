// File: app/src/main/java/com/quillora/novelwriter/ui/appearance/AppearanceScreen.kt
// Appearance — dark stage design: clean filled cards, Baloo 2 typography, cyan
// accents. App icon colorways and the notification permission live here.

package com.quillora.novelwriter.ui.appearance

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.core.edit
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.draw.scale
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.settings.AppIconManager
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.data.preferences.UserPreferenceKeys
import com.quillora.novelwriter.data.preferences.userDataStore
import com.quillora.novelwriter.ui.settings.SettingsCardBox
import com.quillora.novelwriter.ui.settings.SettingsScaffold
import com.quillora.novelwriter.ui.settings.SettingsSectionTitle
import com.quillora.novelwriter.ui.settings.settingsBody
import com.quillora.novelwriter.ui.settings.settingsCyan
import com.quillora.novelwriter.ui.settings.settingsDim
import com.quillora.novelwriter.ui.settings.settingsInk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun AppearanceScreen(
    onBack: () -> Unit,
    viewModel: AppearanceViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    var permissionDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        permissionDenied = !granted
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    SettingsScaffold(title = stringResource(R.string.home_appearance_title), onBack = onBack) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.home_appearance_body),
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                color = settingsBody,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )

            SettingsSectionTitle(text = stringResource(R.string.material_you_section))
            SettingsCardBox {
                Text(
                    text = stringResource(R.string.material_you_title),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = settingsInk,
                )
                Text(
                    text = stringResource(R.string.material_you_body),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = settingsBody,
                )
            }

            SettingsSectionTitle(text = stringResource(R.string.appearance_color_section))
            SettingsCardBox {
                Text(
                    text = stringResource(R.string.appearance_color_body),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = settingsBody,
                )
                Spacer(modifier = Modifier.height(12.dp))
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    com.quillora.novelwriter.core.theme.AccentChoices.forEach { spec ->
                        val selected = com.quillora.novelwriter.core.theme.StageAccentState.current.key == spec.key
                        val swatchScale by androidx.compose.animation.core.animateFloatAsState(
                            targetValue = if (selected) 1.12f else 1f,
                            animationSpec = androidx.compose.animation.core.tween(
                                260,
                                easing = com.quillora.novelwriter.ui.components.EmphasizedDecelerate,
                            ),
                            label = "swatch",
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(46.dp)
                                .scale(swatchScale)
                                .clip(CircleShape)
                                .background(spec.base)
                                .clickable {
                                    com.quillora.novelwriter.core.theme.StageAccentState.current = spec
                                    viewModel.setAccentColor(spec.base.toArgb())
                                },
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = spec.onAccent,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }

            SettingsSectionTitle(text = stringResource(R.string.app_icon_section))
            var selectedIcon by remember { mutableStateOf(AppIconManager.DEFAULT_ID) }
            val iconScope = rememberCoroutineScope()
            LaunchedEffect(Unit) {
                selectedIcon = context.userDataStore.data.first()[UserPreferenceKeys.APP_ICON]
                    ?: AppIconManager.DEFAULT_ID
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppIconManager.options.forEach { option ->
                    val selected = option.id == selectedIcon
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) settingsCyan.copy(alpha = 0.14f) else androidx.compose.ui.graphics.Color.Transparent)
                            .clickable {
                                selectedIcon = option.id
                                AppIconManager.apply(context, option.id)
                                iconScope.launch {
                                    context.userDataStore.edit { prefs ->
                                        prefs[UserPreferenceKeys.APP_ICON] = option.id
                                    }
                                }
                                android.widget.Toast.makeText(
                                    context,
                                    R.string.app_icon_applied,
                                    android.widget.Toast.LENGTH_SHORT,
                                ).show()
                            }
                            .padding(10.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(52.dp),
                        ) {
                            Image(
                                painter = painterResource(option.previewRes),
                                contentDescription = null,
                                modifier = Modifier.padding(8.dp),
                            )
                        }
                        Text(
                            text = stringResource(option.labelRes),
                            fontFamily = BalooFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = if (selected) settingsCyan else settingsDim,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }

            SettingsSectionTitle(text = stringResource(R.string.settings_section_privacy))
            SettingsCardBox {
                Text(
                    text = stringResource(R.string.home_notifications_info),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    color = settingsBody,
                )
                if (permissionDenied) {
                    Text(
                        text = stringResource(R.string.home_permission_denied),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = androidx.compose.ui.graphics.Color(0xFFF14336),
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
