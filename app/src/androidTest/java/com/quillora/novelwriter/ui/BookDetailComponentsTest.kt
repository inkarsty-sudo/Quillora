// File: app/src/androidTest/java/com/quillora/novelwriter/ui/BookDetailComponentsTest.kt
// UI tests for the corkboard scene card and chapter edit dialog.

package com.quillora.novelwriter.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.quillora.novelwriter.domain.model.ChapterStatus
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.model.SceneStatus
import com.quillora.novelwriter.ui.bookdetail.ChapterEditDialog
import com.quillora.novelwriter.ui.bookdetail.SceneCard
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BookDetailComponentsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val scene = Scene(
        id = "scene-1",
        chapterId = "chapter-1",
        title = "The Harbor at Dawn",
        content = "Gulls wheeled over the harbor.",
        orderIndex = 0,
        wordCount = 42,
        notes = "",
        updatedAt = 0L,
        povCharacterId = null,
        locationId = null,
        storyDate = null,
        storyTime = null,
        sceneStatus = SceneStatus.DRAFT,
        goal = null,
        conflict = null,
        outcome = null,
    )

    @Test
    fun sceneCard_displaysTitleWordsAndStatus() {
        composeRule.setContent {
            MaterialTheme {
                SceneCard(
                    scene = scene,
                    povName = null,
                    locationName = null,
                    onClick = {},
                    dragHandle = {},
                )
            }
        }
        composeRule.onNodeWithText("The Harbor at Dawn").assertIsDisplayed()
        composeRule.onNodeWithText("42 words").assertIsDisplayed()
        composeRule.onNodeWithText("Draft").assertIsDisplayed()
    }

    @Test
    fun chapterEditDialog_savesTrimmedTitle() {
        var savedTitle: String? = null
        composeRule.setContent {
            MaterialTheme {
                ChapterEditDialog(
                    initial = null,
                    onDismiss = {},
                    onConfirm = { title, _, _ -> savedTitle = title },
                )
            }
        }
        composeRule.onNodeWithText("Chapter title").performTextInput("  Chapter One  ")
        composeRule.onNodeWithText("Save").performClick()
        assertEquals("Chapter One", savedTitle)
    }

    @Test
    fun chapterEditDialog_switchesStatus() {
        var savedStatus: ChapterStatus? = null
        composeRule.setContent {
            MaterialTheme {
                ChapterEditDialog(
                    initial = null,
                    onDismiss = {},
                    onConfirm = { _, status, _ -> savedStatus = status },
                )
            }
        }
        composeRule.onNodeWithText("Chapter title").performTextInput("Chapter")
        composeRule.onNodeWithText("Revised").performClick()
        composeRule.onNodeWithText("Save").performClick()
        assertEquals(ChapterStatus.REVISED, savedStatus)
    }
}
