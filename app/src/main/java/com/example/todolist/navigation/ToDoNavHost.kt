package com.example.todolist.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.todolist.ui.feature.addedit.addEditScreen
import com.example.todolist.ui.feature.list.listScreen
import kotlinx.serialization.Serializable

@Serializable
object listRoute

@Serializable
data class addEditRoute(val id: Long? = null)

@Composable
fun toDoNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = listRoute) {

        composable<listRoute> {
            listScreen(
                navigationToAddEditScreen = { id ->
                    navController.navigate(addEditRoute(id = id))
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