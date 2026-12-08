// File: app/src/main/java/com/quillora/novelwriter/core/di/AppModule.kt
// Hilt bindings mapping repository interfaces to their DataStore/file implementations.

package com.quillora.novelwriter.core.di

import com.quillora.novelwriter.data.ai.AiRepositoryImpl
import com.quillora.novelwriter.data.backup.BackupRepositoryImpl
import com.quillora.novelwriter.data.export.ExportRepositoryImpl
import com.quillora.novelwriter.data.files.FilesRepositoryImpl
import com.quillora.novelwriter.data.repository.BibleRepositoryImpl
import com.quillora.novelwriter.data.repository.BookRepositoryImpl
import com.quillora.novelwriter.data.repository.InboxRepositoryImpl
import com.quillora.novelwriter.data.repository.OutlineRepositoryImpl
import com.quillora.novelwriter.data.repository.CommentRepositoryImpl
import com.quillora.novelwriter.data.repository.RelationshipRepositoryImpl
import com.quillora.novelwriter.data.repository.ResearchRepositoryImpl
import com.quillora.novelwriter.data.repository.SnapshotRepositoryImpl
import com.quillora.novelwriter.data.repository.StatsRepositoryImpl
import com.quillora.novelwriter.data.repository.UserRepositoryImpl
import com.quillora.novelwriter.domain.repository.AiRepository
import com.quillora.novelwriter.domain.repository.BibleRepository
import com.quillora.novelwriter.domain.repository.BackupRepository
import com.quillora.novelwriter.domain.repository.BookRepository
import com.quillora.novelwriter.domain.repository.ExportRepository
import com.quillora.novelwriter.domain.repository.FilesRepository
import com.quillora.novelwriter.domain.repository.InboxRepository
import com.quillora.novelwriter.domain.repository.OutlineRepository
import com.quillora.novelwriter.domain.repository.CommentRepository
import com.quillora.novelwriter.domain.repository.RelationshipRepository
import com.quillora.novelwriter.domain.repository.ResearchRepository
import com.quillora.novelwriter.domain.repository.SnapshotRepository
import com.quillora.novelwriter.domain.repository.StatsRepository
import com.quillora.novelwriter.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    abstract fun bindInboxRepository(impl: InboxRepositoryImpl): InboxRepository

    @Binds
    abstract fun bindFilesRepository(impl: FilesRepositoryImpl): FilesRepository

    @Binds
    abstract fun bindBookRepository(impl: BookRepositoryImpl): BookRepository

    @Binds
    abstract fun bindOutlineRepository(impl: OutlineRepositoryImpl): OutlineRepository

    @Binds
    abstract fun bindCommentRepository(impl: CommentRepositoryImpl): CommentRepository

    @Binds
    abstract fun bindRelationshipRepository(impl: RelationshipRepositoryImpl): RelationshipRepository

    @Binds
    abstract fun bindBibleRepository(impl: BibleRepositoryImpl): BibleRepository

    @Binds
    abstract fun bindResearchRepository(impl: ResearchRepositoryImpl): ResearchRepository

    @Binds
    abstract fun bindSnapshotRepository(impl: SnapshotRepositoryImpl): SnapshotRepository

    @Binds
    abstract fun bindStatsRepository(impl: StatsRepositoryImpl): StatsRepository

    @Binds
    abstract fun bindExportRepository(impl: ExportRepositoryImpl): ExportRepository

    @Binds
    abstract fun bindBackupRepository(impl: BackupRepositoryImpl): BackupRepository

    @Binds
    abstract fun bindAiRepository(impl: AiRepositoryImpl): AiRepository
}
