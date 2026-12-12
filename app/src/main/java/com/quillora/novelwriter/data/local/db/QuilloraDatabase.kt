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
import com.quillora.novelwriter.data.local.dao.CharacterRelationshipDao
import com.quillora.novelwriter.data.local.dao.LocationDao
import com.quillora.novelwriter.data.local.dao.PartDao
import com.quillora.novelwriter.data.local.dao.ResearchItemDao
import com.quillora.novelwriter.data.local.dao.SceneDao
import com.quillora.novelwriter.data.local.dao.SceneCommentDao
import com.quillora.novelwriter.data.local.dao.SnapshotDao
import com.quillora.novelwriter.data.local.dao.WritingLogDao
import com.quillora.novelwriter.data.local.entity.BookEntity
import com.quillora.novelwriter.data.local.entity.ChapterEntity
import com.quillora.novelwriter.data.local.entity.CharacterEntity
import com.quillora.novelwriter.data.local.entity.CharacterRelationshipEntity
import com.quillora.novelwriter.data.local.entity.LocationEntity
import com.quillora.novelwriter.data.local.entity.PartEntity
import com.quillora.novelwriter.data.local.entity.ResearchItemEntity
import com.quillora.novelwriter.data.local.entity.SceneEntity
import com.quillora.novelwriter.data.local.entity.SceneCommentEntity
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
        SceneCommentEntity::class,
        CharacterRelationshipEntity::class,
    ],
    version = 7,
    exportSchema = true,
)
@TypeConverters(RoomConverters::class)
abstract class QuilloraDatabase : RoomDatabase() {

    abstract fun bookDao(): BookDao
    abstract fun partDao(): PartDao
    abstract fun chapterDao(): ChapterDao
    abstract fun sceneDao(): SceneDao
    abstract fun sceneCommentDao(): SceneCommentDao
    abstract fun characterDao(): CharacterDao
    abstract fun characterRelationshipDao(): CharacterRelationshipDao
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

        /** V4 adds inline scene comments and character relationships. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `scene_comments` (" +
                        "`id` TEXT NOT NULL, `sceneId` TEXT NOT NULL, " +
                        "`anchorText` TEXT NOT NULL, `text` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_scene_comments_sceneId` " +
                        "ON `scene_comments` (`sceneId`)",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `character_relationships` (" +
                        "`id` TEXT NOT NULL, `bookId` TEXT NOT NULL, " +
                        "`fromCharacterId` TEXT NOT NULL, `toCharacterId` TEXT NOT NULL, " +
                        "`label` TEXT NOT NULL, PRIMARY KEY(`id`))",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_character_relationships_bookId` " +
                        "ON `character_relationships` (`bookId`)",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_character_relationships_fromCharacterId` " +
                        "ON `character_relationships` (`fromCharacterId`)",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_character_relationships_toCharacterId` " +
                        "ON `character_relationships` (`toCharacterId`)",
                )
            }
        }

        /** V5 adds the book deadline column. */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE books ADD COLUMN deadlineAt INTEGER")
            }
        }

        /** V6 adds the scene character-participation list. */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE scenes ADD COLUMN participatingCharacterIds TEXT NOT NULL DEFAULT ''",
                )
            }
        }

        /** V7 adds the cover image and the chosen cover pattern. */
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE books ADD COLUMN coverImage TEXT")
                db.execSQL(
                    "ALTER TABLE books ADD COLUMN coverPattern INTEGER NOT NULL DEFAULT -1",
                )
            }
        }
    }
}
