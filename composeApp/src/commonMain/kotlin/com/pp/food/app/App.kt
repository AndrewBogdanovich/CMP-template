package com.pp.food.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pp.food.app.navigation.AppNavHost
import com.pp.food.app.ui.theme.AppTheme

@Composable
fun App() {
    AppTheme {
        AppNavHost(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        )
    }
}
