package dev.minhtoan.mytestflight.data.settings

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedPreferencesThemeModeStore @Inject constructor(
    @ApplicationContext context: Context,
) : ThemeModeStore {

    private val preferences =
        context.getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE)

    override fun read(): String? = preferences.getString(KEY_THEME_MODE, null)

    override fun write(value: String) {
        preferences.edit { putString(KEY_THEME_MODE, value) }
    }

    private companion object {
        const val PREFERENCES_FILE = "appearance_settings"
        const val KEY_THEME_MODE = "theme_mode"
    }
}
