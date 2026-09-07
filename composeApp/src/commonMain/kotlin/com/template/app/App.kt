package com.template.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.template.app.navigation.AppNavHost

@Composable
fun App() {
    MaterialTheme {
        AppNavHost()
    }
}
