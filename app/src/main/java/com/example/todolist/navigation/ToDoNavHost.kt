package com.example.todolist.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.todolist.auth.LoginScreen
import com.example.todolist.ui.feature.addedit.addEditScreen
import com.example.todolist.ui.feature.list.listScreen
import com.google.firebase.auth.FirebaseAuth
import kotlinx.serialization.Serializable

@Serializable
object loginRoute

@Serializable
object listRoute

@Serializable
data class addEditRoute(val id: Long? = null)

@Composable
fun toDoNavHost() {
    val navController = rememberNavController()
    val startDestination = if (FirebaseAuth.getInstance().currentUser == null) {
        loginRoute
    } else {
        listRoute
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable<loginRoute> {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(listRoute) {
                        popUpTo<loginRoute> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<listRoute> {
            listScreen(
                navigationToAddEditScreen = { id ->
                    navController.navigate(addEditRoute(id = id))
                },
                onLogout = {
                    navController.navigate(loginRoute) {
                        popUpTo<listRoute> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<addEditRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<addEditRoute>()
            addEditScreen(
                id = route.id,
                navigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
