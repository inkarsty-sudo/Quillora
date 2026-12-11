// File: app/src/main/java/com/quillora/novelwriter/ui/settings/SettingsStyle.kt
// Shared style kit for the settings pages — the app's dark stage design:
// canvas background, clean filled cards with no outlines, Baloo 2 typography,
// cyan accents, and one coherent corner-radius scale.

package com.quillora.novelwriter.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.rememberPressScale

internal val settingsCanvas = Color(0xFF071220)
internal val settingsCard = Color(0xFF12212F)
internal val settingsChip = Color(0xFF1B2A38)
internal val settingsInk = Color(0xFFEAF2FF)
internal val settingsBody = Color(0xFFB3BFCF)
internal val settingsDim = Color(0xFF8FA0B4)
internal val settingsCyan = Color(0xFF77D5E1)
internal val settingsOnCyan = Color(0xFF06222B)

@Composable
internal fun SettingsScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        containerColor = settingsCanvas,
        topBar = { SettingsTopBar(title = title, onBack = onBack) },
    ) { padding ->
        content(padding)
    }
}

@Composable
internal fun SettingsTopBar(title: String, onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.editor_back),
                tint = settingsInk,
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = title,
            fontFamily = BalooFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            color = settingsInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun SettingsSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontFamily = BalooFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = settingsDim,
        modifier = modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp),
    )
}

@Composable
internal fun SettingsNavRow(
    title: String,
    subtitle: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val press = rememberPressScale()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(press)
            .clip(RoundedCornerShape(20.dp))
            .background(settingsCard)
            .bouncyClick(press, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = settingsCyan,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(14.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = settingsInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = settingsBody,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = stringResource(R.string.settings_open),
            tint = settingsDim,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
internal fun SettingsToggleRow(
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
            .clip(RoundedCornerShape(20.dp))
            .background(settingsCard)
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = settingsCyan,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = settingsInk,
            )
            Text(
                text = desc,
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = settingsBody,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF00373E),
                checkedTrackColor = settingsCyan,
                checkedBorderColor = settingsCyan,
                uncheckedThumbColor = settingsDim,
                uncheckedTrackColor = Color(0xFF33414F),
                uncheckedBorderColor = Color(0xFF33414F),
            ),
        )
    }
}

@Composable
internal fun SettingsChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val press = rememberPressScale()
    Box(
        modifier = Modifier
            .pressScale(press)
            .clip(CircleShape)
            .background(if (selected) settingsCyan else settingsChip)
            .bouncyClick(press, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            fontFamily = BalooFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = if (selected) settingsOnCyan else settingsBody,
        )
    }
}

@Composable
internal fun SettingsPrimaryButton(
    label: String,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val press = rememberPressScale()
    Box(
        modifier = modifier
            .pressScale(press)
            .clip(CircleShape)
            .background(if (enabled) settingsCyan else settingsChip)
            .bouncyClick(press, onClick = { if (enabled) onClick() })
            .padding(horizontal = 28.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = if (enabled) settingsOnCyan else settingsDim,
        )
    }
}

@Composable
internal fun SettingsGhostButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val press = rememberPressScale()
    Box(
        modifier = modifier
            .pressScale(press)
            .clip(CircleShape)
            .background(settingsChip)
            .bouncyClick(press, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = BalooFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = settingsCyan,
        )
    }
}

@Composable
internal fun SettingsCardBox(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(settingsCard)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        content()
    }
}
