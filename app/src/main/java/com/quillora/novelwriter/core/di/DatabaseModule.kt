// File: app/src/main/java/com/quillora/novelwriter/core/di/DatabaseModule.kt
// Hilt providers for the Room database and all nine DAOs.

package com.quillora.novelwriter.core.di

import android.content.Context
import androidx.room.Room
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
import com.quillora.novelwriter.data.local.db.QuilloraDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): QuilloraDatabase =
        Room.databaseBuilder(context, QuilloraDatabase::class.java, QuilloraDatabase.DATABASE_NAME)
            .addMigrations(
                QuilloraDatabase.MIGRATION_2_3,
                QuilloraDatabase.MIGRATION_3_4,
                QuilloraDatabase.MIGRATION_4_5,
                QuilloraDatabase.MIGRATION_5_6,
                QuilloraDatabase.MIGRATION_6_7,
            )
            .build()

    @Provides
    fun provideBookDao(database: QuilloraDatabase): BookDao = database.bookDao()

    @Provides
    fun providePartDao(database: QuilloraDatabase): PartDao = database.partDao()

    @Provides
    fun provideChapterDao(database: QuilloraDatabase): ChapterDao = database.chapterDao()

    @Provides
    fun provideSceneDao(database: QuilloraDatabase): SceneDao = database.sceneDao()

    @Provides
    fun provideCharacterDao(database: QuilloraDatabase): CharacterDao = database.characterDao()

    @Provides
    fun provideCharacterRelationshipDao(
        database: QuilloraDatabase,
    ): CharacterRelationshipDao = database.characterRelationshipDao()

    @Provides
    fun provideSceneCommentDao(database: QuilloraDatabase): SceneCommentDao = database.sceneCommentDao()

    @Provides
    fun provideLocationDao(database: QuilloraDatabase): LocationDao = database.locationDao()

    @Provides
    fun provideResearchItemDao(database: QuilloraDatabase): ResearchItemDao = database.researchItemDao()

    @Provides
    fun provideSnapshotDao(database: QuilloraDatabase): SnapshotDao = database.snapshotDao()

    @Provides
    fun provideWritingLogDao(database: QuilloraDatabase): WritingLogDao = database.writingLogDao()
}
