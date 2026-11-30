package dev.minhtoan.mytestflight.feature.applist

import androidx.lifecycle.SavedStateHandle
import dev.minhtoan.mytestflight.designsystem.text.UiText
import dev.minhtoan.mytestflight.domain.apk.ResolvedBuild
import dev.minhtoan.mytestflight.domain.device.DeviceProfile
import dev.minhtoan.mytestflight.domain.device.DeviceProfileProvider
import dev.minhtoan.mytestflight.domain.error.AppError
import dev.minhtoan.mytestflight.domain.installer.ApkInstaller
import dev.minhtoan.mytestflight.domain.installer.AppLauncher
import dev.minhtoan.mytestflight.domain.installer.AppUninstaller
import dev.minhtoan.mytestflight.domain.installer.InstallAction
import dev.minhtoan.mytestflight.domain.installer.InstallStatus
import dev.minhtoan.mytestflight.domain.model.ApkArtifact
import dev.minhtoan.mytestflight.domain.model.AppDetails
import dev.minhtoan.mytestflight.domain.model.AppVersion
import dev.minhtoan.mytestflight.domain.model.InstalledApp
import dev.minhtoan.mytestflight.domain.model.TestApp
import dev.minhtoan.mytestflight.domain.repository.AppRepository
import dev.minhtoan.mytestflight.domain.repository.InstalledAppRepository
import dev.minhtoan.mytestflight.domain.settings.ServerSettingsRepository
import dev.minhtoan.mytestflight.domain.settings.ServerUrlValidation
import dev.minhtoan.mytestflight.domain.usecase.GetAppDetailUseCase
import dev.minhtoan.mytestflight.domain.usecase.InstallAppUseCase
import dev.minhtoan.mytestflight.domain.usecase.OpenAppUseCase
import dev.minhtoan.mytestflight.domain.usecase.UninstallAppUseCase
import dev.minhtoan.mytestflight.feature.applist.detail.AppDetailViewModel
import dev.minhtoan.mytestflight.feature.applist.install.InstallCoordinator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val version = AppVersion(
        versionName = "1.0.0",
        versionCode = 1,
        minSdk = 26,
        releaseNotes = "First build",
        publishedAt = "2026-11-19T08:00:00.000Z",
        sizeBytes = 1_024L,
        sha256 = null,
        downloadPath = "/api/v1/apps/demo/versions/1.0.0/download",
    )

    private val artifact = ApkArtifact(
        abi = "universal",
        sizeBytes = version.sizeBytes,
        sha256 = null,
        downloadPath = version.downloadPath,
    )

    private val build = ResolvedBuild(version, artifact)

    private val app = TestApp(
        id = "demo",
        name = "Demo App",
        packageName = "com.demo",
        iconUrl = null,
        latestVersion = version,
        description = "Internal build",
        developer = "Platform Team",
        versionCount = 1,
    )

    private val details = AppDetails(app = app, versions = listOf(version))

    @Test
    fun `loads details for the navigation argument`() = runTest {
        val repository = FakeAppRepository(Result.success(details))

        val viewModel = createViewModel(repository)
        runCurrent()

        assertEquals(details, viewModel.uiState.value.details)
        assertEquals(InstallAction.Install, viewModel.uiState.value.model?.action)
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(null, viewModel.uiState.value.error)
    }

    @Test
    fun `maps a 404 to a localized not found error`() = runTest {
        val repository = FakeAppRepository(Result.failure(AppError.Server(404)))

        val viewModel = createViewModel(repository)
        runCurrent()

        assertEquals(
            UiText.Res(R.string.error_app_not_found),
            viewModel.uiState.value.error,
        )
    }

    @Test
    fun `an installed app behind the server offers update and open`() = runTest {
        val installedRepository = FakeInstalledAppRepository(
            mapOf("com.demo" to InstalledApp("com.demo", versionCode = 0)),
        )

        val viewModel = createViewModel(
            repository = FakeAppRepository(Result.success(details)),
            installedRepository = installedRepository,
        )
        runCurrent()

        assertEquals(InstallAction.Update, viewModel.uiState.value.model?.action)
        assertEquals("com.demo", viewModel.uiState.value.model?.installed?.packageName)
    }

    @Test
    fun `install delegates the selected build to the coordinator`() = runTest {
        val installer = FakeInstaller(Channel<InstallStatus>(Channel.UNLIMITED).receiveAsFlow())
        val viewModel = createViewModel(
            repository = FakeAppRepository(Result.success(details)),
            installer = installer,
        )
        runCurrent()

        viewModel.install(build)
        runCurrent()

        assertEquals(1, installer.calls)
        assertEquals("demo", viewModel.installState.value.appId)
        assertEquals("1.0.0", viewModel.installState.value.versionName)
    }

    @Test
    fun `changing the server url reloads the details`() = runTest {
        val repository = FakeAppRepository(Result.success(details))
        val settings = FakeServerSettings("http://127.0.0.1:8080")
        val viewModel = createViewModel(repository, settings)
        runCurrent()
        assertEquals(1, repository.calls)

        settings.serverUrl.value = "https://example.com:9443"
        runCurrent()

        assertEquals(2, repository.calls)
        assertEquals(details, viewModel.uiState.value.details)
    }

    @Test
    fun `refreshing installed packages updates the action`() = runTest {
        val installedRepository = FakeInstalledAppRepository(emptyMap())
        val viewModel = createViewModel(
            repository = FakeAppRepository(Result.success(details)),
            installedRepository = installedRepository,
        )
        runCurrent()
        assertEquals(InstallAction.Install, viewModel.uiState.value.model?.action)

        installedRepository.setInstalled(
            mapOf("com.demo" to InstalledApp("com.demo", versionCode = 1)),
        )
        viewModel.refreshInstalled()
        runCurrent()

        assertEquals(InstallAction.Open, viewModel.uiState.value.model?.action)
    }

    @Test
    fun `uninstall requests the system uninstaller for the package`() = runTest {
        val uninstaller = FakeAppUninstaller()
        val viewModel = createViewModel(
            repository = FakeAppRepository(Result.success(details)),
            uninstaller = uninstaller,
        )
        runCurrent()

        viewModel.uninstall()

        assertEquals(listOf("com.demo"), uninstaller.calls)
    }

    private fun TestScope.createViewModel(
        repository: AppRepository,
        settings: ServerSettingsRepository = FakeServerSettings(),
        installer: ApkInstaller = FakeInstaller(
            Channel<InstallStatus>(Channel.UNLIMITED).receiveAsFlow(),
        ),
        installedRepository: FakeInstalledAppRepository = FakeInstalledAppRepository(emptyMap()),
        launcher: AppLauncher = FakeAppLauncher(),
        uninstaller: AppUninstaller = FakeAppUninstaller(),
    ): AppDetailViewModel {
        val coordinator = InstallCoordinator(InstallAppUseCase(installer), backgroundScope)
        return AppDetailViewModel(
            savedStateHandle = SavedStateHandle(mapOf("appId" to "demo")),
            getAppDetail = GetAppDetailUseCase(
                repository = repository,
                installedRepository = installedRepository,
                deviceProfileProvider = FakeDeviceProfileProvider(),
            ),
            installCoordinator = coordinator,
            installedRepository = installedRepository,
            openApp = OpenAppUseCase(launcher),
            uninstallApp = UninstallAppUseCase(uninstaller),
            serverSettings = settings,
        )
    }

    private class FakeAppRepository(
        private val result: Result<AppDetails>,
    ) : AppRepository {
        var calls = 0

        override suspend fun getApps(): Result<List<TestApp>> =
            Result.failure(AppError.Unexpected())

        override suspend fun getApp(id: String): Result<AppDetails> {
            calls++
            return result
        }
    }

    private class FakeInstalledAppRepository(
        private var installed: Map<String, InstalledApp>,
    ) : InstalledAppRepository {
        override suspend fun installedApps(
            packageNames: Collection<String>,
        ): Map<String, InstalledApp> = installed.filterKeys { it in packageNames }

        fun setInstalled(value: Map<String, InstalledApp>) {
            installed = value
        }
    }

    private class FakeDeviceProfileProvider : DeviceProfileProvider {
        override fun current(): DeviceProfile = DeviceProfile(
            supportedAbis = listOf("arm64-v8a", "armeabi-v7a"),
            sdkInt = 34,
        )
    }

    private class FakeAppLauncher : AppLauncher {
        override fun open(packageName: String): Boolean = true
    }

    private class FakeAppUninstaller : AppUninstaller {
        val calls = mutableListOf<String>()

        override fun uninstall(packageName: String): Boolean {
            calls += packageName
            return true
        }
    }

    private class FakeInstaller(
        private val statuses: Flow<InstallStatus>,
    ) : ApkInstaller {
        var calls = 0

        override fun install(app: TestApp, build: ResolvedBuild): Flow<InstallStatus> {
            calls++
            return statuses
        }
    }

    private class FakeServerSettings(
        initial: String = "http://127.0.0.1:8080",
    ) : ServerSettingsRepository {
        override val serverUrl = MutableStateFlow(initial)
        override val defaultServerUrl: String = initial

        override suspend fun updateServerUrl(raw: String): ServerUrlValidation =
            ServerUrlValidation.Valid(raw)

        override suspend fun resetToDefault() = Unit
    }
}
