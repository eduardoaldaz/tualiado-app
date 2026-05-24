package com.tualiado.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.tualiado.app.ui.screens.auth.OtpVerifyScreen
import com.tualiado.app.ui.screens.auth.PhoneAuthScreen
import com.tualiado.app.ui.screens.home.HomeScreen
import com.tualiado.app.ui.screens.onboarding.OnboardingScreen
import com.tualiado.app.ui.screens.professional.ProfessionalProfileScreen
import com.tualiado.app.ui.screens.chat.ChatDetailScreen
import com.tualiado.app.ui.screens.notifications.NotificationsScreen
import com.tualiado.app.ui.screens.help.HelpScreen
import com.tualiado.app.ui.screens.professional.ProfessionalHomeScreen
import com.tualiado.app.ui.screens.professional.ProRequestDetailScreen
import com.tualiado.app.ui.screens.rating.RateServiceScreen
import com.tualiado.app.ui.screens.request.CreateRequestScreen
import com.tualiado.app.ui.screens.request.RequestDetailScreen
import com.tualiado.app.ui.screens.profile.CedulaUploadScreen
import com.tualiado.app.ui.screens.profile.ProfileSetupScreen
import com.tualiado.app.ui.screens.profile.ProfessionalSetupScreen
import com.tualiado.app.ui.screens.profile.RoleSelectionScreen
import com.tualiado.app.ui.screens.search.SearchScreen
import com.tualiado.app.ui.screens.splash.SplashScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController    = navController,
        startDestination = Screen.Splash.route,
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController)
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(navController = navController)
        }

        composable(Screen.PhoneAuth.route) {
            PhoneAuthScreen(navController = navController)
        }

        composable(
            route     = Screen.OtpVerify.route,
            arguments = listOf(
                navArgument("phoneNumber")    { type = NavType.StringType },
                navArgument("verificationId") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val phone          = backStackEntry.arguments?.getString("phoneNumber")    ?: ""
            val verificationId = backStackEntry.arguments?.getString("verificationId") ?: ""
            OtpVerifyScreen(
                phone          = phone,
                verificationId = verificationId,
                navController  = navController,
            )
        }

        composable(Screen.ProfileSetup.route) {
            ProfileSetupScreen(navController = navController)
        }

        composable(Screen.CedulaUpload.route) {
            CedulaUploadScreen(navController = navController)
        }

        composable(Screen.RoleSelection.route) {
            RoleSelectionScreen(navController = navController)
        }

        composable(Screen.ProfessionalSetup.route) {
            ProfessionalSetupScreen(navController = navController)
        }

        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }

        composable(
            route     = Screen.Search.route,
            arguments = listOf(navArgument("query") { type = NavType.StringType; defaultValue = "" }),
        ) { back ->
            val query = back.arguments?.getString("query") ?: ""
            SearchScreen(initialQuery = query, navController = navController)
        }

        composable(
            route     = Screen.ProfessionalProfile.route,
            arguments = listOf(navArgument("professionalId") { type = NavType.StringType }),
        ) { back ->
            val id = back.arguments?.getString("professionalId") ?: ""
            ProfessionalProfileScreen(professionalId = id, navController = navController)
        }

        composable(
            route     = Screen.CreateRequest.route,
            arguments = listOf(navArgument("professionalId") { type = NavType.StringType; defaultValue = "" }),
        ) { back ->
            val id = back.arguments?.getString("professionalId") ?: ""
            CreateRequestScreen(professionalId = id, navController = navController)
        }

        composable(
            route     = Screen.RequestDetail.route,
            arguments = listOf(navArgument("requestId") { type = NavType.StringType }),
        ) { back ->
            val id = back.arguments?.getString("requestId") ?: ""
            RequestDetailScreen(requestId = id, navController = navController)
        }

        composable(
            route     = Screen.ChatDetail.route,
            arguments = listOf(navArgument("conversationId") { type = NavType.StringType }),
        ) { back ->
            val id = back.arguments?.getString("conversationId") ?: ""
            ChatDetailScreen(conversationId = id, navController = navController)
        }

        composable(Screen.Notifications.route) {
            NotificationsScreen(navController = navController)
        }

        composable(
            route     = Screen.RateService.route,
            arguments = listOf(navArgument("requestId") { type = NavType.StringType }),
        ) { back ->
            val id = back.arguments?.getString("requestId") ?: ""
            RateServiceScreen(requestId = id, navController = navController)
        }

        composable(Screen.ProfessionalHome.route) {
            ProfessionalHomeScreen(navController = navController)
        }

        composable(
            route     = Screen.ProRequestDetail.route,
            arguments = listOf(navArgument("requestId") { type = NavType.StringType }),
        ) { back ->
            val id = back.arguments?.getString("requestId") ?: ""
            ProRequestDetailScreen(requestId = id, navController = navController)
        }

        composable(Screen.Help.route) {
            HelpScreen(navController = navController)
        }
    }
}
