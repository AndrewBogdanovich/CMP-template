package com.pp.food.app

import android.app.Application
import com.pp.food.app.di.initKoin
import com.pp.food.app.di.platformModule
import org.koin.android.ext.koin.androidContext

class FoodApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(platformModule()) {
            androidContext(this@FoodApplication)
        }
    }
}
