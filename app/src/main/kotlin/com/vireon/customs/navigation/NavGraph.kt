package com.vireon.customs.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.vireon.customs.feature.auth.login.LoginScreen
import com.vireon.customs.feature.auth.onboarding.OnboardingScreen
import com.vireon.customs.feature.calculator.CalcScreen
import com.vireon.customs.feature.home.HomeScreen
import com.vireon.customs.feature.hs.search.HsSearchScreen

@Composable
fun CustomsNavGraph(
    navController: NavHostController,
    startDestination: String = NavigationDestinations.HOME
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Onboarding & Auth
        composable(NavigationDestinations.ONBOARDING) {
            OnboardingScreen(
                onGetStarted = {
                    navController.navigate(NavigationDestinations.LOGIN) {
                        popUpTo(NavigationDestinations.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(NavigationDestinations.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(NavigationDestinations.HOME) {
                        popUpTo(NavigationDestinations.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // Main Screens
        composable(NavigationDestinations.HOME) {
            HomeScreen(
                onQuickCalcClick = {
                    navController.navigate(NavigationDestinations.CALCULATOR)
                },
                onCreateDeclaration = {
                    navController.navigate(NavigationDestinations.DECLARATION_WIZARD)
                },
                onDeclarationClick = { id ->
                    navController.navigate("${NavigationDestinations.DECLARATION_DETAIL}/$id")
                },
                onHsSearchClick = {
                    navController.navigate(NavigationDestinations.HS_SEARCH)
                }
            )
        }

        composable(NavigationDestinations.HS_SEARCH) {
            HsSearchScreen(
                onBack = { navController.popBackStack() },
                onPick = { commodity ->
                    // TODO: Pass selected HS back to previous screen
                    navController.popBackStack()
                }
            )
        }

        composable(NavigationDestinations.CALCULATOR) {
            CalcScreen(
                onBack = { navController.popBackStack() },
                onUseInDeclaration = {
                    navController.navigate(NavigationDestinations.DECLARATION_WIZARD)
                },
                onSearchHs = {
                    navController.navigate(NavigationDestinations.HS_SEARCH)
                }
            )
        }

        composable(NavigationDestinations.DECLARATION_WIZARD) {
            // TODO: Implement DeclarationWizardScreen
        }

        composable("${NavigationDestinations.DECLARATION_DETAIL}/{id}") {
            // TODO: Implement DeclarationDetailScreen
        }

        composable(NavigationDestinations.PAYMENTS) {
            // TODO: Implement PaymentsScreen
        }

        composable(NavigationDestinations.DOCUMENTS) {
            // TODO: Implement DocumentsScreen
        }

        composable(NavigationDestinations.PROFILE) {
            // TODO: Implement ProfileScreen
        }
    }
}