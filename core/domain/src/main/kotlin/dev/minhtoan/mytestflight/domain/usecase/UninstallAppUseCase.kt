package dev.minhtoan.mytestflight.domain.usecase

import dev.minhtoan.mytestflight.domain.installer.AppUninstaller
import javax.inject.Inject

class UninstallAppUseCase @Inject constructor(private val uninstaller: AppUninstaller) {
    operator fun invoke(packageName: String): Boolean = uninstaller.uninstall(packageName)
}
