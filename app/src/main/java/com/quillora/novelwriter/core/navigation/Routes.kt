// File: app/src/main/java/com/quillora/novelwriter/core/navigation/Routes.kt
// Type-safe Navigation Compose route definitions.

package com.quillora.novelwriter.core.navigation

import kotlinx.serialization.Serializable

@Serializable
data object SplashRoute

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
