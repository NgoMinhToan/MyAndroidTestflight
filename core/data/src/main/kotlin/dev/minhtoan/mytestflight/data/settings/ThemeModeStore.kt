package dev.minhtoan.mytestflight.data.settings

interface ThemeModeStore {
    fun read(): String?
    fun write(value: String)
}
