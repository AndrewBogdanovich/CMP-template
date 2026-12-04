package com.pp.food.app.data.settings

import com.pp.food.app.domain.settings.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeModeMappingTest {
    @Test
    fun nullOrBlankDefaultsToSystem() {
        assertEquals(ThemeMode.System, null.toThemeMode())
        assertEquals(ThemeMode.System, "".toThemeMode())
        assertEquals(ThemeMode.System, "unknown".toThemeMode())
    }

    @Test
    fun knownValuesMap() {
        assertEquals(ThemeMode.System, "system".toThemeMode())
        assertEquals(ThemeMode.Light, "light".toThemeMode())
        assertEquals(ThemeMode.Dark, "dark".toThemeMode())
        assertEquals(ThemeMode.Light, "LIGHT".toThemeMode())
    }

    @Test
    fun storageValuesRoundTrip() {
        ThemeMode.entries.forEach { mode ->
            assertEquals(mode, mode.toStorageValue().toThemeMode())
        }
    }
}
