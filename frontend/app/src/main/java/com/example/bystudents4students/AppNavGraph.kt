package com.example.bystudents4students

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bystudents4students.ui.filter.FilterScreen
import com.example.bystudents4students.ui.home.HomeScreen
import com.example.bystudents4students.ui.login.LoginScreen
import com.example.bystudents4students.ui.navigation.AppNavHost
import com.example.bystudents4students.ui.profile_creation.ProfileCreationScreen
import com.example.bystudents4students.ui.register_email.EmailRegistrationScreen
import com.example.bystudents4students.ui.register_password.RegisterPasswordScreen
import com.example.bystudents4students.ui.start_page.HomeScreen as StartHomeScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "start"
    ) {


        composable("start") {
            StartHomeScreen(navController = navController)
        }

        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("app") {
                        popUpTo("start") { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onRegisterClick = {
                    navController.navigate("emailRegistration")
                }
            )
        }

        composable("emailRegistration") {
            EmailRegistrationScreen(navController = navController)
        }

        composable(
            route = "registerPassword/{email}",
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val email = backStackEntry.arguments!!.getString("email")!!
            RegisterPasswordScreen(
                email = email,
                onSuccess = { response ->
                    navController.navigate(
                        "profileCreation/${response.id}/${response.facultyId}/${response.universityId}"
                    ) {
                        popUpTo("emailRegistration") { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "profileCreation/{userId}/{facultyId}/{universityId}",
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("facultyId") { type = NavType.IntType },
                navArgument("universityId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            ProfileCreationScreen(
                userId = backStackEntry.arguments!!.getInt("userId"),
                facultyId = backStackEntry.arguments!!.getInt("facultyId"),
                universityId = backStackEntry.arguments!!.getInt("universityId")
            )
        }

        composable("app") {
            AppNavHost()
        }

        composable("filter") {
            FilterScreen(
                onApplyFilters = { filters ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("filters", filters)

                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}