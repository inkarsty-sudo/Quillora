// File: app/src/main/java/com/quillora/novelwriter/ui/navigation/QuilloraNavHost.kt
// Type-safe Navigation Compose graph: Splash -> Onboarding -> Bookshelf -> Detail/Editor/Files/Appearance.

package com.quillora.novelwriter.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.quillora.novelwriter.core.navigation.AppearanceRoute
import com.quillora.novelwriter.core.navigation.BookDetailRoute
import com.quillora.novelwriter.core.navigation.BookshelfRoute
import com.quillora.novelwriter.core.navigation.EditorRoute
import com.quillora.novelwriter.core.navigation.FilesBrowserRoute
import com.quillora.novelwriter.core.navigation.OnboardingRoute
import com.quillora.novelwriter.core.navigation.SplashRoute
import com.quillora.novelwriter.ui.appearance.AppearanceScreen
import com.quillora.novelwriter.ui.bookdetail.BookDetailScreen
import com.quillora.novelwriter.ui.bookshelf.BookshelfScreen
import com.quillora.novelwriter.ui.editor.EditorScreen
import com.quillora.novelwriter.ui.files.FilesBrowserScreen
import com.quillora.novelwriter.ui.onboarding.OnboardingScreen
import com.quillora.novelwriter.ui.splash.SplashScreen

@Composable
fun QuilloraNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = SplashRoute,
        modifier = modifier,
    ) {
        composable<SplashRoute> {
            SplashScreen(
                onFinished = { onboardingCompleted ->
                    val target = if (onboardingCompleted) BookshelfRoute else OnboardingRoute
                    navController.navigate(target) {
                        popUpTo<SplashRoute> { inclusive = true }
                    }
                },
            )
        }
        composable<OnboardingRoute> {
            OnboardingScreen(
                onCompleted = {
                    navController.navigate(BookshelfRoute) {
                        popUpTo<OnboardingRoute> { inclusive = true }
                    }
                },
            )
        }
        composable<BookshelfRoute> {
            BookshelfScreen(
                onBookClick = { bookId -> navController.navigate(BookDetailRoute(bookId = bookId)) },
                onOpenFiles = { navController.navigate(FilesBrowserRoute) },
                onOpenAppearance = { navController.navigate(AppearanceRoute) },
            )
        }
        composable<BookDetailRoute> {
            BookDetailScreen(
                onBack = { navController.popBackStack() },
                onSceneClick = { sceneId -> navController.navigate(EditorRoute(sceneId = sceneId)) },
            )
        }
        composable<EditorRoute> {
            EditorScreen(onBack = { navController.popBackStack() })
        }
        composable<FilesBrowserRoute> {
            FilesBrowserScreen(onBack = { navController.popBackStack() })
        }
        composable<AppearanceRoute> {
            AppearanceScreen(onBack = { navController.popBackStack() })
        }
    }
}
