package com.pp.food.app

import androidx.compose.ui.window.ComposeUIViewController
import com.pp.food.app.di.initKoin
import com.pp.food.app.di.platformModule

private val koinInitializer by lazy { initKoin(platformModule()) }

fun MainViewController() = ComposeUIViewController {
    koinInitializer
    App()
}
