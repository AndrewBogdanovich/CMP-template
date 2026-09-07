package com.template.app

import android.app.Application
import com.template.app.di.initKoin
import com.template.app.di.platformModule
import org.koin.android.ext.koin.androidContext

class TemplateApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(platformModule()) {
            androidContext(this@TemplateApplication)
        }
    }
}
