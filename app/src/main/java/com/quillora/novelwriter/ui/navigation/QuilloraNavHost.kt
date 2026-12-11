// File: app/src/main/java/com/quillora/novelwriter/ui/navigation/QuilloraNavHost.kt
// Type-safe Navigation Compose graph: Welcome -> Onboarding -> Bookshelf -> Detail/Editor/Files/Appearance.

package com.quillora.novelwriter.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.toRoute
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.quillora.novelwriter.core.navigation.AiAssistantRoute
import com.quillora.novelwriter.core.navigation.AiKeysRoute
import com.quillora.novelwriter.core.navigation.AppearanceRoute
import com.quillora.novelwriter.core.navigation.BibleRoute
import com.quillora.novelwriter.core.navigation.BookDetailRoute
import com.quillora.novelwriter.core.navigation.BookshelfRoute
import com.quillora.novelwriter.core.navigation.EditorRoute
import com.quillora.novelwriter.core.navigation.ExportRoute
import com.quillora.novelwriter.core.navigation.FilesBrowserRoute
import com.quillora.novelwriter.core.navigation.GlobalSearchRoute
import com.quillora.novelwriter.core.navigation.NameGeneratorRoute
import com.quillora.novelwriter.core.navigation.OnboardingRoute
import com.quillora.novelwriter.core.navigation.PlotGridRoute
import com.quillora.novelwriter.core.navigation.RelationshipsRoute
import com.quillora.novelwriter.core.navigation.ResearchRoute
import com.quillora.novelwriter.core.navigation.ReviewRoute
import com.quillora.novelwriter.core.navigation.SearchRoute
import com.quillora.novelwriter.core.navigation.SettingsRoute
import com.quillora.novelwriter.core.navigation.SprintRoute
import com.quillora.novelwriter.core.navigation.WelcomeRoute
import com.quillora.novelwriter.core.navigation.StatsRoute
import com.quillora.novelwriter.core.navigation.TimelineRoute
import com.quillora.novelwriter.ui.ai.AiAssistantScreen
import com.quillora.novelwriter.ui.ai.AiKeysScreen
import com.quillora.novelwriter.ui.appearance.AppearanceScreen
import com.quillora.novelwriter.ui.bible.BibleScreen
import com.quillora.novelwriter.ui.bookdetail.BookDetailScreen
import com.quillora.novelwriter.ui.bookshelf.BookshelfScreen
import com.quillora.novelwriter.ui.editor.EditorScreen
import com.quillora.novelwriter.ui.export.ExportScreen
import com.quillora.novelwriter.ui.files.FilesBrowserScreen
import com.quillora.novelwriter.ui.globalsearch.GlobalSearchScreen
import com.quillora.novelwriter.ui.onboarding.AiServiceGate
import com.quillora.novelwriter.ui.onboarding.OnboardingFlowScreen
import com.quillora.novelwriter.ui.research.ResearchScreen
import com.quillora.novelwriter.ui.review.ReviewScreen
import com.quillora.novelwriter.ui.plot.PlotGridScreen
import com.quillora.novelwriter.ui.relationships.RelationshipsScreen
import com.quillora.novelwriter.ui.search.SearchScreen
import com.quillora.novelwriter.ui.tools.NameGeneratorScreen
import com.quillora.novelwriter.ui.settings.SettingsScreen
import com.quillora.novelwriter.ui.sprint.SprintScreen
import com.quillora.novelwriter.ui.onboarding.WelcomeScreen
import com.quillora.novelwriter.ui.stats.StatsScreen
import com.quillora.novelwriter.ui.timeline.TimelineScreen

private val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
private val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

@Composable
fun QuilloraNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    onboardingCompleted: Boolean = false,
) {

    NavHost(
        navController = navController,
        startDestination = if (onboardingCompleted) BookshelfRoute else WelcomeRoute,
        modifier = modifier,
        enterTransition = {
            fadeIn(tween(420, easing = EmphasizedDecelerate)) +
                scaleIn(
                    initialScale = 0.9f,
                    animationSpec = tween(420, easing = EmphasizedDecelerate),
                )
        },
        exitTransition = {
            fadeOut(tween(180, easing = EmphasizedAccelerate)) +
                scaleOut(
                    targetScale = 1.06f,
                    animationSpec = tween(220, easing = EmphasizedAccelerate),
                )
        },
        popEnterTransition = {
            fadeIn(tween(380, easing = EmphasizedDecelerate)) +
                scaleIn(
                    initialScale = 0.94f,
                    animationSpec = tween(380, easing = EmphasizedDecelerate),
                )
        },
        popExitTransition = {
            fadeOut(tween(200, easing = EmphasizedAccelerate)) +
                scaleOut(
                    targetScale = 1.08f,
                    animationSpec = tween(220, easing = EmphasizedAccelerate),
                )
        },
        enterTransition = {
            fadeIn(animationSpec = tween(220)) +
                slideInHorizontally(
                    initialOffsetX = { it / 5 },
                    animationSpec = tween(300),
                )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(180))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(220)) +
                slideInHorizontally(
                    initialOffsetX = { -it / 5 },
                    animationSpec = tween(300),
                )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(180)) +
                slideOutHorizontally(
                    targetOffsetX = { it / 5 },
                    animationSpec = tween(300),
                )
        },
    ) {
        composable<WelcomeRoute> {
            WelcomeScreen(
                onNext = {
                    navController.navigate(OnboardingRoute) {
                        popUpTo<WelcomeRoute> { inclusive = true }
                    }
                },
            )
        }
        composable<OnboardingRoute> {
            OnboardingFlowScreen(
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
                onOpenSettings = { navController.navigate(SettingsRoute) },
                onOpenSearchAll = { navController.navigate(GlobalSearchRoute) },
                onResumeScene = { sceneId -> navController.navigate(EditorRoute(sceneId = sceneId)) },
                onOpenSprint = { navController.navigate(SprintRoute) },
                onOpenBible = { bookId -> navController.navigate(BibleRoute(bookId = bookId)) },
                onOpenPlotGrid = { bookId -> navController.navigate(PlotGridRoute(bookId = bookId)) },
            )
        }
        composable<SprintRoute> {
            SprintScreen(onBack = { navController.popBackStack() })
        }
        composable<GlobalSearchRoute> {
            GlobalSearchScreen(
                onBack = { navController.popBackStack() },
                onOpenScene = { sceneId -> navController.navigate(EditorRoute(sceneId = sceneId)) },
                onOpenBook = { bookId -> navController.navigate(BookDetailRoute(bookId = bookId)) },
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenAppearance = { navController.navigate(AppearanceRoute) },
                onOpenFiles = { navController.navigate(FilesBrowserRoute) },
                onOpenAiKeys = { navController.navigate(AiKeysRoute) },
            )
        }
        composable<AiKeysRoute> {
            AiKeysScreen(onBack = { navController.popBackStack() })
        }
        composable<BookDetailRoute> { backStackEntry ->
            val detailBookId = backStackEntry.toRoute<BookDetailRoute>().bookId
            BookDetailScreen(
                onBack = { navController.popBackStack() },
                onSceneClick = { sceneId -> navController.navigate(EditorRoute(sceneId = sceneId)) },
                onOpenBible = { navController.navigate(BibleRoute(bookId = detailBookId)) },
                onOpenResearch = { navController.navigate(ResearchRoute(bookId = detailBookId)) },
                onOpenTimeline = { navController.navigate(TimelineRoute(bookId = detailBookId)) },
                onOpenStats = { navController.navigate(StatsRoute(bookId = detailBookId)) },
                onOpenReview = { navController.navigate(ReviewRoute(bookId = detailBookId)) },
                onOpenExport = { navController.navigate(ExportRoute(bookId = detailBookId)) },
                onOpenSearch = { navController.navigate(SearchRoute(bookId = detailBookId)) },
                onOpenPlotGrid = { navController.navigate(PlotGridRoute(bookId = detailBookId)) },
                onOpenRelationships = {
                    navController.navigate(RelationshipsRoute(bookId = detailBookId))
                },
                onOpenNames = { navController.navigate(NameGeneratorRoute) },
            )
        }
        composable<EditorRoute> { backStackEntry ->
            val editorSceneId = backStackEntry.toRoute<EditorRoute>().sceneId
            EditorScreen(
                onBack = { navController.popBackStack() },
                onOpenAi = { navController.navigate(AiAssistantRoute(sceneId = editorSceneId)) },
                onOpenScene = { sceneId -> navController.navigate(EditorRoute(sceneId = sceneId)) },
                onOpenOutline = { bookId -> navController.navigate(BookDetailRoute(bookId = bookId)) },
                onOpenCharacters = { bookId -> navController.navigate(BibleRoute(bookId = bookId)) },
                onOpenWorld = { bookId -> navController.navigate(ResearchRoute(bookId = bookId)) },
                onOpenSprint = { navController.navigate(SprintRoute) },
            )
        }
        composable<AiAssistantRoute> {
            AiServiceGate {
                AiAssistantScreen(onBack = { navController.popBackStack() })
            }
        }
        composable<BibleRoute> {
            BibleScreen(onBack = { navController.popBackStack() })
        }
        composable<ResearchRoute> {
            ResearchScreen(onBack = { navController.popBackStack() })
        }
        composable<TimelineRoute> {
            TimelineScreen(
                onBack = { navController.popBackStack() },
                onSceneClick = { sceneId -> navController.navigate(EditorRoute(sceneId = sceneId)) },
            )
        }
        composable<StatsRoute> {
            StatsScreen(onBack = { navController.popBackStack() })
        }
        composable<ReviewRoute> {
            ReviewScreen(onBack = { navController.popBackStack() })
        }
        composable<SearchRoute> {
            SearchScreen(
                onBack = { navController.popBackStack() },
                onSceneClick = { sceneId -> navController.navigate(EditorRoute(sceneId = sceneId)) },
            )
        }
        composable<PlotGridRoute> {
            PlotGridScreen(
                onBack = { navController.popBackStack() },
                onOpenScene = { sceneId -> navController.navigate(EditorRoute(sceneId = sceneId)) },
            )
        }
        composable<NameGeneratorRoute> {
            NameGeneratorScreen(onBack = { navController.popBackStack() })
        }
        composable<RelationshipsRoute> {
            RelationshipsScreen(onBack = { navController.popBackStack() })
        }
        composable<ExportRoute> {
            ExportScreen(onBack = { navController.popBackStack() })
        }
        composable<FilesBrowserRoute> {
            FilesBrowserScreen(onBack = { navController.popBackStack() })
        }
        composable<AppearanceRoute> {
            AppearanceScreen(onBack = { navController.popBackStack() })
        }
    }
}
