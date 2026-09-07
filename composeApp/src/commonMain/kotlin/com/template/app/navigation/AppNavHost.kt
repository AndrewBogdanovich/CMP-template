package com.template.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.template.app.feature.example.ExampleScreen

object Routes {
    const val EXAMPLE = "example"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.EXAMPLE) {
        composable(Routes.EXAMPLE) {
            ExampleScreen()
        }
    }
}
