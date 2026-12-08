// File: app/src/main/java/com/quillora/novelwriter/core/di/AppModule.kt
// Hilt bindings mapping repository interfaces to their DataStore/file implementations.

package com.quillora.novelwriter.core.di

import com.quillora.novelwriter.data.repository.InboxRepositoryImpl
import com.quillora.novelwriter.data.repository.UserRepositoryImpl
import com.quillora.novelwriter.domain.repository.InboxRepository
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
}
