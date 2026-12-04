package com.pp.food.app.data.settings

import com.pp.food.app.data.prefs.AppPreferences
import com.pp.food.app.domain.settings.ThemeMode
import com.pp.food.app.domain.settings.ThemeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ThemeRepositoryImpl(
    private val preferences: AppPreferences,
) : ThemeRepository {
    override fun observeThemeMode(): Flow<ThemeMode> =
        preferences.themeMode.map { raw -> raw.toThemeMode() }

    override suspend fun setThemeMode(mode: ThemeMode) {
        preferences.setThemeMode(mode.toStorageValue())
    }
}

internal fun String?.toThemeMode(): ThemeMode =
    when (this?.lowercase()) {
        "light" -> ThemeMode.Light
        "dark" -> ThemeMode.Dark
        "system" -> ThemeMode.System
        else -> ThemeMode.System
    }

internal fun ThemeMode.toStorageValue(): String =
    when (this) {
        ThemeMode.System -> "system"
        ThemeMode.Light -> "light"
        ThemeMode.Dark -> "dark"
    }
