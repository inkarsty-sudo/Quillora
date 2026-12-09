// File: app/src/test/java/com/quillora/novelwriter/data/mapper/MappersTest.kt
// Round-trip mapping tests for the richest entities.

package com.quillora.novelwriter.data.mapper

import com.quillora.novelwriter.data.local.entity.SceneEntity
import com.quillora.novelwriter.domain.model.SceneStatus
import kotlin.test.Test
import kotlin.test.assertEquals

class MappersTest {

    private val scene = SceneEntity(
        id = "scene-1",
        chapterId = "chapter-1",
        title = "The storm",
        content = "Rain lashed the harbor.",
        orderIndex = 3,
        wordCount = 4,
        notes = "Keep it tense",
        updatedAt = 123456789L,
        povCharacterId = "char-1",
        locationId = "loc-1",
        storyDate = "2022-04-15",
        storyTime = "dusk",
        sceneStatus = SceneStatus.POLISHED,
        goal = "Reach the boat",
        conflict = "The pier collapses",
        outcome = "She barely escapes",
        participatingCharacterIds = "char-1,char-2",
    )

    @Test
    fun `scene round trip keeps every field`() {
        val roundTripped = scene.toDomain().toEntity()
        assertEquals(scene, roundTripped)
    }

    @Test
    fun `scene domain mapping keeps metadata`() {
        val domain = scene.toDomain()
        assertEquals(SceneStatus.POLISHED, domain.sceneStatus)
        assertEquals("char-1", domain.povCharacterId)
        assertEquals("dusk", domain.storyTime)
        assertEquals("2022-04-15", domain.storyDate)
        assertEquals(listOf("char-1", "char-2"), domain.participatingCharacterIds)
    }
}
