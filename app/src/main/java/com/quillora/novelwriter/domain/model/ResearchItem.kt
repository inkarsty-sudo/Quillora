// File: app/src/main/java/com/quillora/novelwriter/domain/model/ResearchItem.kt
// Domain model for a research vault item (note, link, image, pdf, video or file).

package com.quillora.novelwriter.domain.model

enum class ResearchType {
    NOTE,
    LINK,
    IMAGE,
    PDF,
    VIDEO,
    FILE,
    GLOSSARY,
}

data class ResearchItem(
    val id: String,
    val bookId: String,
    val sceneId: String?,
    val type: ResearchType,
    val title: String,
    val content: String?,
    val uri: String?,
    val createdAt: Long,
)
