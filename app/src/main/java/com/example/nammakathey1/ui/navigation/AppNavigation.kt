package com.example.nammakathey1.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nammakathey1.ui.screens.AuthScreen
import com.example.nammakathey1.ui.screens.BadgesScreen
import com.example.nammakathey1.ui.screens.ChatScreen
import com.example.nammakathey1.ui.screens.HeroListScreen
import com.example.nammakathey1.ui.screens.HomeScreen
import com.example.nammakathey1.ui.screens.QuizScreen
import com.example.nammakathey1.ui.screens.StoryScreen
import com.example.nammakathey1.ui.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Home : Screen("home")
    object Chat : Screen("chat")
    object HeroList : Screen("herolist/{districtId}") {
        fun go(districtId: String) = "herolist/$districtId"
    }
    object Story : Screen("story/{heroId}") {
        fun go(heroId: String) = "story/$heroId"
    }
    object Quiz : Screen("quiz/{heroId}/{isKannada}") {
        fun go(heroId: String, isKannada: Boolean) = "quiz/$heroId/$isKannada"
    }
    object Badges : Screen("badges")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authVm: AuthViewModel = viewModel()

    val startDestination = if (FirebaseAuth.getInstance().currentUser != null)
        Screen.Home.route else Screen.Auth.route

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Screen.Auth.route) {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                vm = authVm
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onDistrictClick = { districtId ->
                    navController.navigate(Screen.HeroList.go(districtId))
                },
                onBadgesClick = { navController.navigate(Screen.Badges.route) },
                onChatClick = { navController.navigate(Screen.Chat.route) },
                onSignOut = {
                    authVm.signOut()
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Chat.route) {
            ChatScreen(onBack = { navController.popBackStack() })
        }

        composable(
            Screen.HeroList.route,
            arguments = listOf(navArgument("districtId") { type = NavType.StringType })
        ) { backStack ->
            val districtId = backStack.arguments?.getString("districtId") ?: ""
            HeroListScreen(
                districtId = districtId,
                onHeroClick = { heroId -> navController.navigate(Screen.Story.go(heroId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Screen.Story.route,
            arguments = listOf(navArgument("heroId") { type = NavType.StringType })
        ) { backStack ->
            val heroId = backStack.arguments?.getString("heroId") ?: ""
            StoryScreen(
                heroId = heroId,
                onStartQuiz = { id, isKn -> navController.navigate(Screen.Quiz.go(id, isKn)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Screen.Quiz.route,
            arguments = listOf(
                navArgument("heroId") { type = NavType.StringType },
                navArgument("isKannada") { type = NavType.BoolType }
            )
        ) { backStack ->
            val heroId = backStack.arguments?.getString("heroId") ?: ""
            val isKannada = backStack.arguments?.getBoolean("isKannada") ?: false
            QuizScreen(
                heroId = heroId,
                isKannada = isKannada,
                onDone = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Badges.route) {
            BadgesScreen(onBack = { navController.popBackStack() })
        }
    }
}
