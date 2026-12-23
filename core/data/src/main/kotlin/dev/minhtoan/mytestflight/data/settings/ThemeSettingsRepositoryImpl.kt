package dev.minhtoan.mytestflight.data.settings

import dev.minhtoan.mytestflight.domain.settings.ThemeMode
import dev.minhtoan.mytestflight.domain.settings.ThemeSettingsRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class ThemeSettingsRepositoryImpl @Inject constructor(
    private val store: ThemeModeStore,
) : ThemeSettingsRepository {

    private val _themeMode = MutableStateFlow(store.read().toThemeMode())
    override val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    override fun setThemeMode(mode: ThemeMode) {
        store.write(mode.storedValue)
        _themeMode.value = mode
    }
}

// Stored values are spelled out so that renaming or minifying the enum cannot lose the setting.
private val ThemeMode.storedValue: String
    get() = when (this) {
        ThemeMode.System -> "system"
        ThemeMode.Light -> "light"
        ThemeMode.Dark -> "dark"
    }

private fun String?.toThemeMode(): ThemeMode =
    ThemeMode.entries.firstOrNull { it.storedValue == this } ?: ThemeMode.System
