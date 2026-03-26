package sn.dev.listesn.ui


import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

import kotlinx.serialization.Serializable
import sn.dev.listesn.ui.detail.DetailScreen
import sn.dev.listesn.ui.liste.ListeScreen

@Serializable object ListeRoute
@Serializable data class DetailRoute(val userId: Int)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = ListeRoute) {
        composable<ListeRoute> {
            ListeScreen(
                onUserClick = { navController.navigate(DetailRoute(it)) }
            )
        }
        composable<DetailRoute> { backStack ->
            val route = backStack.toRoute<DetailRoute>()
            DetailScreen(userId = route.userId)
        }
    }
}