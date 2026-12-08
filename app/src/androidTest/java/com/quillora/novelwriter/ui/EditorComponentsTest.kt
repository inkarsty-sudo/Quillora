// File: app/src/androidTest/java/com/quillora/novelwriter/ui/EditorComponentsTest.kt
// UI tests for the editor stats bar and find & replace dialog.

package com.quillora.novelwriter.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.quillora.novelwriter.ui.editor.FindReplaceDialog
import com.quillora.novelwriter.ui.editor.StatsBar
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class EditorComponentsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun statsBar_displaysCountsAndSaveState() {
        composeRule.setContent {
            MaterialTheme {
                StatsBar(words = 123, chars = 456, readingMinutes = 1, unsavedChanges = true)
            }
        }
        composeRule.onNodeWithText("123 words").assertIsDisplayed()
        composeRule.onNodeWithText("456 characters").assertIsDisplayed()
        composeRule.onNodeWithText("~1 min read").assertIsDisplayed()
        composeRule.onNodeWithText("Unsaved changes").assertIsDisplayed()
    }

    @Test
    fun findReplaceDialog_replacesAll() {
        var find = ""
        var replace = ""
        var replaceAllCount = 0
        composeRule.setContent {
            MaterialTheme {
                FindReplaceDialog(
                    find = find,
                    replace = replace,
                    onFindChange = { find = it },
                    onReplaceChange = { replace = it },
                    onReplaceAll = { replaceAllCount++ },
                    onDismiss = {},
                )
            }
        }
        composeRule.onNodeWithText("Find").performTextInput("dragon")
        assertEquals("dragon", find)
        composeRule.onNodeWithText("Replace with").performTextInput("wyrm")
        assertEquals("wyrm", replace)
        composeRule.onNodeWithText("Replace all").performClick()
        assertEquals(1, replaceAllCount)
    }
}
