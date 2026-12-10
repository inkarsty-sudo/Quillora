// File: app/src/main/java/com/quillora/novelwriter/core/settings/AppIconManager.kt
package com.quillora.novelwriter.core.settings

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import com.quillora.novelwriter.R

/**
 * Launcher icon colorways. Each variant is an activity-alias in the manifest;
 * switching enables the chosen alias and disables the rest without killing the app.
 */
object AppIconManager {

    data class IconOption(
        val id: String,
        val labelRes: Int,
        @DrawableRes val previewRes: Int,
    )

    val options: List<IconOption> = listOf(
        IconOption("sapphire", R.string.icon_sapphire, R.drawable.ic_launcher_fg_sapphire),
        IconOption("violet", R.string.icon_violet, R.drawable.ic_launcher_fg_violet),
        IconOption("emerald", R.string.icon_emerald, R.drawable.ic_launcher_fg_emerald),
        IconOption("ruby", R.string.icon_ruby, R.drawable.ic_launcher_fg_ruby),
        IconOption("amber", R.string.icon_amber, R.drawable.ic_launcher_fg_amber),
        IconOption("teal", R.string.icon_teal, R.drawable.ic_launcher_fg_teal),
        IconOption("indigo", R.string.icon_indigo, R.drawable.ic_launcher_fg_indigo),
        IconOption("graphite", R.string.icon_graphite, R.drawable.ic_launcher_fg_graphite),
    )

    const val DEFAULT_ID = "sapphire"

    fun apply(context: Context, id: String) {
        val pm = context.packageManager
        options.forEach { option ->
            val alias = option.id.replaceFirstChar { it.uppercase() }
            val component = ComponentName(context, context.packageName + ".Launcher" + alias)
            val state = if (option.id == id) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            pm.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
        }
    }
}
