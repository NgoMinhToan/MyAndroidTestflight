package dev.minhtoan.mytestflight.domain.model

import dev.minhtoan.mytestflight.domain.apk.BuildAvailability
import dev.minhtoan.mytestflight.domain.installer.InstallAction
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppDetailModelTest {

    private val installedVersion = AppVersion(
        versionName = "1.2.0",
        versionCode = 12,
        minSdk = 26,
        releaseNotes = null,
        publishedAt = "2026-11-19T08:00:00.000Z",
        sizeBytes = 1_024L,
        sha256 = null,
        downloadPath = "/api/v1/apps/demo/versions/1.2.0/download",
    )

    private val newerVersion = installedVersion.copy(
        versionName = "1.3.0",
        versionCode = 13,
    )

    private fun model(installed: InstalledApp?) = AppDetailModel(
        details = AppDetails(
            app = TestApp(
                id = "demo",
                name = "Demo App",
                packageName = "com.demo",
                iconUrl = null,
                latestVersion = newerVersion,
            ),
            versions = listOf(newerVersion, installedVersion),
        ),
        installed = installed,
        headerBuild = null,
        actionVersion = newerVersion,
        actionAvailability = BuildAvailability.NoCompatibleAbi,
        action = InstallAction.Install,
        versions = emptyList(),
    )

    @Test
    fun `matches the installed version by version code`() {
        val model = model(InstalledApp("com.demo", versionCode = 12, versionName = null))

        assertTrue(model.isInstalledVersion(installedVersion))
        assertFalse(model.isInstalledVersion(newerVersion))
    }

    @Test
    fun `falls back to the version name when the code is absent`() {
        val model = model(InstalledApp("com.demo", versionCode = 0, versionName = "1.2.0"))

        assertTrue(model.isInstalledVersion(installedVersion))
        assertFalse(model.isInstalledVersion(newerVersion))
    }

    @Test
    fun `no installed copy matches nothing`() {
        assertFalse(model(null).isInstalledVersion(installedVersion))
    }
}
