// File: app/src/main/java/com/quillora/novelwriter/ui/navigation/QuilloraNavHost.kt
// Type-safe Navigation Compose graph: Splash -> Onboarding -> Home.

package com.quillora.novelwriter.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.quillora.novelwriter.core.navigation.HomeRoute
import com.quillora.novelwriter.core.navigation.OnboardingRoute
import com.quillora.novelwriter.core.navigation.SplashRoute
import com.quillora.novelwriter.ui.home.HomeScreen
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
                    val target = if (onboardingCompleted) HomeRoute else OnboardingRoute
                    navController.navigate(target) {
                        popUpTo<SplashRoute> { inclusive = true }
                    }
                },
            )
        }
        composable<OnboardingRoute> {
            OnboardingScreen(
                onCompleted = {
                    navController.navigate(HomeRoute) {
                        popUpTo<OnboardingRoute> { inclusive = true }
                    }
                },
            )
        }
        composable<HomeRoute> {
            HomeScreen()
        }
    }
}
