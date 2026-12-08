// File: app/src/main/java/com/quillora/novelwriter/data/local/db/RoomConverters.kt
// TypeConverters persisting the four enums as strings.

package com.quillora.novelwriter.data.local.db

import androidx.room.TypeConverter
import com.quillora.novelwriter.domain.model.BookStatus
import com.quillora.novelwriter.domain.model.ChapterStatus
import com.quillora.novelwriter.domain.model.ResearchType
import com.quillora.novelwriter.domain.model.SceneStatus

class RoomConverters {

    @TypeConverter
    fun fromBookStatus(value: BookStatus): String = value.name

    @TypeConverter
    fun toBookStatus(value: String): BookStatus = BookStatus.valueOf(value)

    @TypeConverter
    fun fromChapterStatus(value: ChapterStatus): String = value.name

    @TypeConverter
    fun toChapterStatus(value: String): ChapterStatus = ChapterStatus.valueOf(value)

    @TypeConverter
    fun fromSceneStatus(value: SceneStatus): String = value.name

    @TypeConverter
    fun toSceneStatus(value: String): SceneStatus = SceneStatus.valueOf(value)

    @TypeConverter
    fun fromResearchType(value: ResearchType): String = value.name

    @TypeConverter
    fun toResearchType(value: String): ResearchType = ResearchType.valueOf(value)
}
