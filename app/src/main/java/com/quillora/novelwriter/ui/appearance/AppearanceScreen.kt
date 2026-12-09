// File: app/src/main/java/com/quillora/novelwriter/ui/appearance/AppearanceScreen.kt
// Appearance screen: theme picker plus the notification permission card.

package com.quillora.novelwriter.ui.appearance

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.core.edit
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.settings.AppIconManager
import com.quillora.novelwriter.data.preferences.UserPreferenceKeys
import com.quillora.novelwriter.data.preferences.userDataStore
import com.quillora.novelwriter.core.theme.AppTheme
import com.quillora.novelwriter.ui.components.QuilloraTagline
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.quillora.novelwriter.ui.components.ThemeSelector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceScreen(
    onBack: () -> Unit,
    viewModel: AppearanceViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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

    val theme = (uiState as? AppearanceViewModel.UiState.Success)?.theme ?: AppTheme.MIDNIGHT
    val design = (uiState as? AppearanceViewModel.UiState.Success)?.design
        ?: com.quillora.novelwriter.core.theme.AppDesign.CLASSIC
    val accent = (uiState as? AppearanceViewModel.UiState.Success)?.accentColor

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.home_appearance_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.editor_back),
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            QuilloraTagline()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.home_appearance_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(16.dp))
            com.quillora.novelwriter.ui.components.SectionLabel(
                text = stringResource(R.string.design_title),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp),
            )
            DesignSelector(
                design = design,
                onDesignChange = { viewModel.setDesign(it) },
            )
            if (design == com.quillora.novelwriter.core.theme.AppDesign.MATERIAL) {
                Text(
                    text = stringResource(R.string.design_hint_material),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            com.quillora.novelwriter.ui.components.SectionLabel(
                text = stringResource(R.string.accent_title),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp),
            )
            AccentSelector(
                accent = accent,
                onAccentChange = { viewModel.setAccentColor(it) },
            )
            com.quillora.novelwriter.ui.components.SectionLabel(
                text = stringResource(R.string.appearance_theme_title),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp),
            )
            ThemeSelector(
                selected = theme,
                onSelect = viewModel::selectTheme,
                modifier = Modifier.fillMaxWidth(),
            )
            com.quillora.novelwriter.ui.components.SectionLabel(
                text = stringResource(R.string.app_icon_section),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp),
            )
            var selectedIcon by remember { mutableStateOf(AppIconManager.DEFAULT_ID) }
            val iconScope = rememberCoroutineScope()
            LaunchedEffect(Unit) {
                selectedIcon = context.userDataStore.data.first()[UserPreferenceKeys.APP_ICON]
                    ?: AppIconManager.DEFAULT_ID
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppIconManager.options.forEach { option ->
                    val selected = option.id == selectedIcon
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                } else {
                                    Color.Transparent
                                },
                            )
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
                            color = Color.White,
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
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            NotificationInfoCard(permissionDenied = permissionDenied)
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun NotificationInfoCard(permissionDenied: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.home_notifications_info),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (permissionDenied) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.home_permission_denied),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun DesignSelector(
    design: com.quillora.novelwriter.core.theme.AppDesign,
    onDesignChange: (com.quillora.novelwriter.core.theme.AppDesign) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        com.quillora.novelwriter.core.theme.AppDesign.entries.forEach { option ->
            FilterChip(
                selected = design == option,
                onClick = { onDesignChange(option) },
                label = { Text(option.label) },
            )
        }
    }
}

@Composable
private fun AccentSelector(
    accent: Int?,
    onAccentChange: (Int?) -> Unit,
) {
    val swatches = listOf(
        0xFF8B5CF6.toInt(),
        0xFF14607F.toInt(),
        0xFF3F51B5.toInt(),
        0xFF7E57C2.toInt(),
        0xFFC2185B.toInt(),
        0xFFD32F2F.toInt(),
        0xFFEF6C00.toInt(),
        0xFFF9A825.toInt(),
        0xFF2E7D32.toInt(),
        0xFF00897B.toInt(),
        0xFF00ACC1.toInt(),
        0xFF455A64.toInt(),
        0xFF6D4C41.toInt(),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(vertical = 4.dp),
        ) {
            swatches.forEach { color ->
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(color = Color(color))
                        .clickable { onAccentChange(color) },
                )
            }
        }
        FilterChip(
            selected = accent == null,
            onClick = { onAccentChange(null) },
            label = { Text(stringResource(R.string.accent_none)) },
        )
    }
}
