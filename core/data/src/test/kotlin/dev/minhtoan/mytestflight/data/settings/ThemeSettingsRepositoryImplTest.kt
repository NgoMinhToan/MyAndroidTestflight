package dev.minhtoan.mytestflight.data.settings

import dev.minhtoan.mytestflight.domain.settings.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeSettingsRepositoryImplTest {

    @Test
    fun `follows the system when nothing is stored`() {
        assertEquals(ThemeMode.System, ThemeSettingsRepositoryImpl(FakeStore()).themeMode.value)
    }

    @Test
    fun `follows the system when the stored value is unknown`() {
        val repository = ThemeSettingsRepositoryImpl(FakeStore("sepia"))

        assertEquals(ThemeMode.System, repository.themeMode.value)
    }

    @Test
    fun `publishes every mode and restores it on the next start`() {
        ThemeMode.entries.forEach { mode ->
            val store = FakeStore()
            val repository = ThemeSettingsRepositoryImpl(store)

            repository.setThemeMode(mode)

            assertEquals(mode, repository.themeMode.value)
            assertEquals(mode, ThemeSettingsRepositoryImpl(store).themeMode.value)
        }
    }

    private class FakeStore(var value: String? = null) : ThemeModeStore {
        override fun read(): String? = value
        override fun write(value: String) {
            this.value = value
        }
    }
}
