// File: app/src/main/java/com/quillora/novelwriter/data/local/db/QuilloraDatabase.kt
// Room database (schema V3, exportSchema=true) exposing all nine DAOs.

package com.quillora.novelwriter.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.quillora.novelwriter.data.local.dao.BookDao
import com.quillora.novelwriter.data.local.dao.ChapterDao
import com.quillora.novelwriter.data.local.dao.CharacterDao
import com.quillora.novelwriter.data.local.dao.LocationDao
import com.quillora.novelwriter.data.local.dao.PartDao
import com.quillora.novelwriter.data.local.dao.ResearchItemDao
import com.quillora.novelwriter.data.local.dao.SceneDao
import com.quillora.novelwriter.data.local.dao.SnapshotDao
import com.quillora.novelwriter.data.local.dao.WritingLogDao
import com.quillora.novelwriter.data.local.entity.BookEntity
import com.quillora.novelwriter.data.local.entity.ChapterEntity
import com.quillora.novelwriter.data.local.entity.CharacterEntity
import com.quillora.novelwriter.data.local.entity.LocationEntity
import com.quillora.novelwriter.data.local.entity.PartEntity
import com.quillora.novelwriter.data.local.entity.ResearchItemEntity
import com.quillora.novelwriter.data.local.entity.SceneEntity
import com.quillora.novelwriter.data.local.entity.SnapshotEntity
import com.quillora.novelwriter.data.local.entity.WritingLogEntity

@Database(
    entities = [
        BookEntity::class,
        PartEntity::class,
        ChapterEntity::class,
        SceneEntity::class,
        CharacterEntity::class,
        LocationEntity::class,
        ResearchItemEntity::class,
        SnapshotEntity::class,
        WritingLogEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
@TypeConverters(RoomConverters::class)
abstract class QuilloraDatabase : RoomDatabase() {

    abstract fun bookDao(): BookDao
    abstract fun partDao(): PartDao
    abstract fun chapterDao(): ChapterDao
    abstract fun sceneDao(): SceneDao
    abstract fun characterDao(): CharacterDao
    abstract fun locationDao(): LocationDao
    abstract fun researchItemDao(): ResearchItemDao
    abstract fun snapshotDao(): SnapshotDao
    abstract fun writingLogDao(): WritingLogDao

    companion object {
        const val DATABASE_NAME = "quillora.db"

        /** V3 adds the scene boneyard flag. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE scenes ADD COLUMN boneyard INTEGER NOT NULL DEFAULT 0",
                )
            }
        }
    }
}
