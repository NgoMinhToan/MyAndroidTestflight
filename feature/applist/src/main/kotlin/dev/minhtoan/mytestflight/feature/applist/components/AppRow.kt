package dev.minhtoan.mytestflight.feature.applist.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.minhtoan.mytestflight.designsystem.MyTestflightTheme
import dev.minhtoan.mytestflight.designsystem.components.ProgressTrack
import dev.minhtoan.mytestflight.designsystem.components.clickCursor
import dev.minhtoan.mytestflight.designsystem.tokens.FriendlyType
import dev.minhtoan.mytestflight.domain.apk.ResolvedBuild
import dev.minhtoan.mytestflight.domain.installer.InstallAction
import dev.minhtoan.mytestflight.domain.model.AppVersion
import dev.minhtoan.mytestflight.domain.model.TestApp
import dev.minhtoan.mytestflight.feature.applist.R
import dev.minhtoan.mytestflight.feature.applist.install.InstallState
import dev.minhtoan.mytestflight.feature.applist.ui.installActionDescription
import dev.minhtoan.mytestflight.feature.applist.ui.installActionLabel

internal data class AppRowModel(
    val app: TestApp,
    val version: AppVersion?,
    val build: ResolvedBuild?,
    val action: InstallAction,
    val accent: Color,
    val versionSummary: String,
)

@Composable
internal fun AppRow(
    model: AppRowModel,
    installBusy: Boolean,
    rowInstall: InstallState?,
    onOpenDetail: (String) -> Unit,
    onInstall: (TestApp, ResolvedBuild) -> Unit,
    onLaunchApp: (String) -> Unit,
    modifier: Modifier = Modifier,
    /** Whether this app is the one open in the detail pane next to the list. */
    selected: Boolean = false,
) {
    val app = model.app
    val action = model.action
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (selected) Modifier.background(MyTestflightTheme.colors.soft) else Modifier,
            )
            .clickCursor()
            .clickable(role = Role.Button) { onOpenDetail(app.id) }
            .semantics { if (selected) this.selected = true },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(
                app = app,
                accent = model.accent,
                size = 46.dp,
                cornerRadius = 16.dp,
                letterSize = 17.sp,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.name,
                    style = FriendlyType.RowName,
                    color = MyTestflightTheme.colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = app.packageName,
                    style = FriendlyType.RowPackage,
                    color = MyTestflightTheme.colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = model.versionSummary,
                    style = FriendlyType.RowVersion,
                    color = MyTestflightTheme.colors.rowMeta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(12.dp))
            InstallPill(
                label = installActionLabel(action, noBuild = model.version == null),
                state = rowInstall,
                installBusy = installBusy,
                enabled = action != InstallAction.Unsupported,
                onClick = {
                    when (action) {
                        InstallAction.Install, InstallAction.Update ->
                            model.build?.let { onInstall(app, it) }

                        InstallAction.Open -> onLaunchApp(app.packageName)
                        InstallAction.Unsupported -> Unit
                    }
                },
                idleContainerColor = when (action) {
                    InstallAction.Update -> MyTestflightTheme.colors.solid
                    InstallAction.Open -> MyTestflightTheme.colors.soft
                    else -> MyTestflightTheme.colors.brand
                },
                idleContentColor = when (action) {
                    InstallAction.Open -> MyTestflightTheme.colors.ink
                    InstallAction.Update -> MyTestflightTheme.colors.onSolid
                    else -> MyTestflightTheme.colors.onBrand
                },
                contentDescription = if (model.version == null &&
                    action == InstallAction.Unsupported
                ) {
                    stringResource(R.string.no_builds)
                } else {
                    installActionDescription(action, app.name)
                },
            )
        }
        // The divider is always the progress track at 0%; it starts after the icon so the
        // separator and the animated progress line share exactly the same bounds.
        ProgressTrack(
            progress = rowInstall?.progress ?: 0f,
            modifier = Modifier.padding(start = 76.dp, end = 18.dp),
        )
    }
}
