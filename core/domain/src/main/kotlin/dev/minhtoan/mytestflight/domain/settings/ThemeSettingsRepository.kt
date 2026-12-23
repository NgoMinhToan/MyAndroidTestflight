package dev.minhtoan.mytestflight.domain.settings

import kotlinx.coroutines.flow.StateFlow

enum class ThemeMode { System, Light, Dark }

interface ThemeSettingsRepository {
    val themeMode: StateFlow<ThemeMode>

    fun setThemeMode(mode: ThemeMode)
}
