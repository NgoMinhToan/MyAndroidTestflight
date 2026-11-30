package dev.minhtoan.mytestflight.domain.installer

/**
 * Opens the system uninstall confirmation for an installed package. Returns false when the
 * request could not be launched; the user still confirms the removal in the system dialog.
 */
interface AppUninstaller {
    fun uninstall(packageName: String): Boolean
}
