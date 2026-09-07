package com.template.app

import androidx.compose.ui.window.ComposeUIViewController
import com.template.app.di.initKoin
import com.template.app.di.platformModule

private val koinInitializer by lazy { initKoin(platformModule()) }

fun MainViewController() = ComposeUIViewController {
    koinInitializer
    App()
}
