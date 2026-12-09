// File: app/src/main/java/com/quillora/novelwriter/ui/navigation/QuilloraBottomBar.kt
// The app's spine: five stations, with the pen at the center.

package com.quillora.novelwriter.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quillora.novelwriter.R
import com.quillora.novelwriter.data.preferences.UserPreferenceKeys
import com.quillora.novelwriter.data.preferences.userDataStore
import kotlinx.coroutines.flow.first

/**
 * Persistent bottom navigation. The center station is the pen: one tap
 * continues where the writer left off.
 */
@Composable
fun QuilloraBottomBar(
    currentRoute: String,
    onLibrary: () -> Unit,
    onFocus: () -> Unit,
    onWrite: (sceneId: String?) -> Unit,
    onNames: () -> Unit,
    onSettings: () -> Unit,
) {
    val context = LocalContext.current
    var lastSceneId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        lastSceneId = context.userDataStore.data.first()[UserPreferenceKeys.LAST_SCENE_ID]
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
    NavigationBar(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        tonalElevation = 0.dp,
    ) {
        NavigationBarItem(
            selected = currentRoute.endsWith("BookshelfRoute"),
            onClick = onLibrary,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                )
            },
            label = { Text(stringResource(R.string.nav_library)) },
        )
        NavigationBarItem(
            selected = currentRoute.endsWith("SprintRoute"),
            onClick = onFocus,
            icon = {
                Icon(imageVector = Icons.Default.Timer, contentDescription = null)
            },
            label = { Text(stringResource(R.string.nav_focus)) },
        )
        NavigationBarItem(
            selected = false,
            onClick = { onWrite(lastSceneId) },
            icon = {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(44.dp)
                        .offset(y = 4.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_launcher_fg_sapphire),
                        contentDescription = stringResource(R.string.write_cd),
                        colorFilter = ColorFilter.tint(Color.White),
                        modifier = Modifier.padding(11.dp),
                    )
                }
            },
            label = { Text(stringResource(R.string.nav_write)) },
        )
        NavigationBarItem(
            selected = currentRoute.endsWith("NameGeneratorRoute"),
            onClick = onNames,
            icon = {
                Icon(imageVector = Icons.Default.Person, contentDescription = null)
            },
            label = { Text(stringResource(R.string.nav_names)) },
        )
        NavigationBarItem(
            selected = currentRoute.endsWith("SettingsRoute"),
            onClick = onSettings,
            icon = {
                Icon(imageVector = Icons.Default.Settings, contentDescription = null)
            },
            label = { Text(stringResource(R.string.nav_settings)) },
        )
    }
    }
}
