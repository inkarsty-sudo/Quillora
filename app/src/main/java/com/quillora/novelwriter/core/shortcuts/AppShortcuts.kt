// File: app/src/main/java/com/quillora/novelwriter/core/shortcuts/AppShortcuts.kt
// Publishes the four dynamic launcher shortcuts (matching the static shortcuts.xml entries).

package com.quillora.novelwriter.core.shortcuts

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.quillora.novelwriter.R

object AppShortcuts {

    private const val ID_NEW_BOOK = "new_book"
    private const val ID_NEW_SCENE = "new_scene"
    private const val ID_FOCUS_MODE = "focus_mode"
    private const val ID_TODAY_GOAL = "today_goal"

    fun publish(context: Context) {
        val shortcuts = listOf(
            buildShortcut(
                context = context,
                id = ID_NEW_BOOK,
                shortLabelRes = R.string.shortcut_new_book_short,
                longLabelRes = R.string.shortcut_new_book_long,
                iconRes = R.drawable.ic_shortcut_new_book,
                uri = "quillora://new-book",
            ),
            buildShortcut(
                context = context,
                id = ID_NEW_SCENE,
                shortLabelRes = R.string.shortcut_new_scene_short,
                longLabelRes = R.string.shortcut_new_scene_long,
                iconRes = R.drawable.ic_shortcut_new_scene,
                uri = "quillora://new-scene",
            ),
            buildShortcut(
                context = context,
                id = ID_FOCUS_MODE,
                shortLabelRes = R.string.shortcut_focus_short,
                longLabelRes = R.string.shortcut_focus_long,
                iconRes = R.drawable.ic_shortcut_focus,
                uri = "quillora://focus-mode",
            ),
            buildShortcut(
                context = context,
                id = ID_TODAY_GOAL,
                shortLabelRes = R.string.shortcut_goal_short,
                longLabelRes = R.string.shortcut_goal_long,
                iconRes = R.drawable.ic_shortcut_goal,
                uri = "quillora://today-goal",
            ),
        )
        ShortcutManagerCompat.setDynamicShortcuts(context, shortcuts)
    }

    private fun buildShortcut(
        context: Context,
        id: String,
        shortLabelRes: Int,
        longLabelRes: Int,
        iconRes: Int,
        uri: String,
    ): ShortcutInfoCompat =
        ShortcutInfoCompat.Builder(context, id)
            .setShortLabel(context.getString(shortLabelRes))
            .setLongLabel(context.getString(longLabelRes))
            .setIcon(IconCompat.createWithResource(context, iconRes))
            .setIntent(
                Intent(Intent.ACTION_VIEW, Uri.parse(uri)).setPackage(context.packageName)
            )
            .build()
}
