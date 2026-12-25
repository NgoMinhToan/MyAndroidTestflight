package dev.minhtoan.mytestflight

import android.app.Application
import dev.minhtoan.mytestflight.update.UpdateNotifications
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class TestflightApplication : Application() {

    @Inject
    lateinit var updateNotifications: UpdateNotifications

    override fun onCreate() {
        super.onCreate()
        updateNotifications.ensureChannel()
    }
}
