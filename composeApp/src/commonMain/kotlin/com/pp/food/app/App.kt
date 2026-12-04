package com.pp.food.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pp.food.app.domain.settings.ThemeMode
import com.pp.food.app.domain.settings.ThemeRepository
import com.pp.food.app.navigation.AppNavHost
import com.pp.food.app.ui.theme.AppTheme
import org.koin.compose.koinInject

@Composable
fun App() {
    val themeRepository = koinInject<ThemeRepository>()
    val themeMode by themeRepository.observeThemeMode()
        .collectAsStateWithLifecycle(initialValue = ThemeMode.System)

    AppTheme(themeMode = themeMode) {
        AppNavHost(modifier = Modifier.fillMaxSize())
    }
}
