// File: app/src/main/java/com/quillora/novelwriter/domain/model/Location.kt
// Domain model for a Story Bible location.

package com.quillora.novelwriter.domain.model

data class Location(
    val id: String,
    val bookId: String,
    val name: String,
    val type: String?,
    val description: String,
    val climate: String?,
    val imageUri: String?,
)
