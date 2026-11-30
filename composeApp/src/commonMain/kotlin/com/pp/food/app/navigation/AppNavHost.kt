package com.pp.food.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pp.food.app.feature.addresses.presentation.list.AddressListScreen
import com.pp.food.app.feature.addresses.presentation.picker.AddressPickerScreen
import com.pp.food.app.feature.home.presentation.HomeScreen

object Routes {
    const val HOME = "home"
    const val ADDRESS_LIST = "addressList"
    const val ADDRESS_PICKER = "addressPicker"
}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier,
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onOpenAddressList = {
                    navController.navigate(Routes.ADDRESS_LIST)
                },
            )
        }
        composable(Routes.ADDRESS_LIST) {
            AddressListScreen(
                onOpenPicker = {
                    navController.navigate(Routes.ADDRESS_PICKER)
                },
                onNavigateHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
            )
        }
        composable(Routes.ADDRESS_PICKER) {
            AddressPickerScreen(
                onNavigateHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
            )
        }
    }
}
