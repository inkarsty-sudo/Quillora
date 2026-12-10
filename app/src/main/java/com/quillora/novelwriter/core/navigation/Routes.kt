// File: app/src/main/java/com/quillora/novelwriter/core/navigation/Routes.kt
// Type-safe Navigation Compose route definitions.

package com.quillora.novelwriter.core.navigation

import kotlinx.serialization.Serializable

@Serializable
data object WelcomeRoute

@Serializable
data object OnboardingRoute

@Serializable
data object BookshelfRoute

@Serializable
data object AppearanceRoute

@Serializable
data object FilesBrowserRoute

@Serializable
data class BookDetailRoute(val bookId: String)

@Serializable
data class EditorRoute(val sceneId: String)

@Serializable
data class AiAssistantRoute(val sceneId: String)

@Serializable
data class BibleRoute(val bookId: String)

@Serializable
data class ResearchRoute(val bookId: String)

@Serializable
data class TimelineRoute(val bookId: String)

@Serializable
data class SearchRoute(val bookId: String)

@Serializable
data class PlotGridRoute(val bookId: String)

@Serializable
data class RelationshipsRoute(val bookId: String)

@Serializable
data object NameGeneratorRoute

@Serializable
data class StatsRoute(val bookId: String)

@Serializable
data class ReviewRoute(val bookId: String)

@Serializable
data class ExportRoute(val bookId: String)

@Serializable
data object SprintRoute

@Serializable
data object GlobalSearchRoute

@Serializable
data object SettingsRoute

@Serializable
data object AiKeysRoute
