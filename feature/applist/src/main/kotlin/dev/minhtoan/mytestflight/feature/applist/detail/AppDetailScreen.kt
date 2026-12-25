package dev.minhtoan.mytestflight.feature.applist.detail

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import dev.minhtoan.mytestflight.designsystem.MyTestflightTheme
import dev.minhtoan.mytestflight.designsystem.components.FriendlySnackbarHost
import dev.minhtoan.mytestflight.designsystem.components.HandleBar
import dev.minhtoan.mytestflight.designsystem.components.HoverScrollbarBox
import dev.minhtoan.mytestflight.designsystem.components.PillButton
import dev.minhtoan.mytestflight.designsystem.components.ScreenState
import dev.minhtoan.mytestflight.designsystem.components.SectionHeader
import dev.minhtoan.mytestflight.designsystem.components.SheetSurface
import dev.minhtoan.mytestflight.designsystem.components.clickCursor
import dev.minhtoan.mytestflight.designsystem.components.headerBleed
import dev.minhtoan.mytestflight.designsystem.components.sheetTopFade
import dev.minhtoan.mytestflight.designsystem.text.asString
import dev.minhtoan.mytestflight.designsystem.tokens.AppAccentPalette
import dev.minhtoan.mytestflight.designsystem.tokens.FriendlyDimens
import dev.minhtoan.mytestflight.designsystem.tokens.FriendlyType
import dev.minhtoan.mytestflight.designsystem.tokens.JakartaSans
import dev.minhtoan.mytestflight.designsystem.tokens.PillShape
import dev.minhtoan.mytestflight.domain.apk.BuildAvailability
import dev.minhtoan.mytestflight.domain.apk.ResolvedBuild
import dev.minhtoan.mytestflight.domain.installer.InstallAction
import dev.minhtoan.mytestflight.domain.model.ApkArtifact
import dev.minhtoan.mytestflight.domain.model.AppDetailModel
import dev.minhtoan.mytestflight.domain.model.AppDetails
import dev.minhtoan.mytestflight.domain.model.AppVersion
import dev.minhtoan.mytestflight.domain.model.InstalledApp
import dev.minhtoan.mytestflight.domain.model.TestApp
import dev.minhtoan.mytestflight.domain.model.VersionState
import dev.minhtoan.mytestflight.feature.applist.R
import dev.minhtoan.mytestflight.feature.applist.install.InstallStage
import dev.minhtoan.mytestflight.feature.applist.install.InstallState
import dev.minhtoan.mytestflight.feature.applist.ui.COLLAPSE_MAX_FLING_PROGRESS
import dev.minhtoan.mytestflight.feature.applist.ui.PullToRefreshScreen
import dev.minhtoan.mytestflight.feature.applist.ui.WheelCollapse
import dev.minhtoan.mytestflight.feature.applist.ui.installActionDescription
import dev.minhtoan.mytestflight.feature.applist.ui.installActionLabel
import dev.minhtoan.mytestflight.feature.applist.ui.rememberFormattedPublishedDate
import dev.minhtoan.mytestflight.feature.applist.ui.rememberShortFileSize
import dev.minhtoan.mytestflight.feature.applist.ui.settleCollapseTarget
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToInt

private const val EXPANDED_NAME_SP = 29f
private const val COMPACT_NAME_SP = 22f
private const val COLLAPSED_NAME_SP = 16f
private const val EXPANDED_ICON_LETTER_SP = 28f
private const val COLLAPSED_ICON_LETTER_SP = 14f

private val ExpandedIconSize = 76.dp
private val CompactIconSize = 56.dp
private val CollapsedIconSize = 28.dp

@Composable
fun AppDetailScreen(
    uiState: AppDetailUiState,
    installState: InstallState,
    snackbarHostState: SnackbarHostState,
    /** `null` when the catalog is visible beside this screen, so there is nothing to go back to. */
    onBack: (() -> Unit)?,
    onRetry: () -> Unit,
    onInstall: (ResolvedBuild) -> Unit,
    onLaunchApp: () -> Unit,
    onUninstall: () -> Unit,
    modifier: Modifier = Modifier,
    /** Landscape phones: put the name beside the icon so the versions keep most of the height. */
    compactHeight: Boolean = false,
) {
    val model = uiState.model
    val details = model?.details
    // The id arrives with navigation, so the accent is correct on the first frame instead of
    // sweeping from the default coral once the app payload lands.
    val accent = uiState.appId.takeIf { it.isNotBlank() }
        ?.let { MyTestflightTheme.colors.heroFor(AppAccentPalette.colorFor(it)) }
        ?: MyTestflightTheme.colors.hero
    // Saved so switching tabs and coming back restores the header without replaying motion.
    var headerProgress by rememberSaveable { mutableStateOf(0f) }
    var collapseRangePx by remember { mutableFloatStateOf(1f) }
    val headerNestedScroll = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val range = collapseRangePx
                if (range <= 0f) return Offset.Zero
                val up = -available.y
                if (up <= 0f) return Offset.Zero
                val px = headerProgress * range
                val newPx = (px + up).coerceAtMost(range)
                val consumed = newPx - px
                if (consumed <= 0f) return Offset.Zero
                headerProgress = newPx / range
                return Offset(0f, -consumed)
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val range = collapseRangePx
                val down = available.y
                if (range <= 0f || down <= 0f || headerProgress <= 0f) return Offset.Zero
                val px = headerProgress * range
                val newPx = (px - down).coerceAtLeast(0f)
                val consumedDown = px - newPx
                if (consumedDown <= 0f) return Offset.Zero
                headerProgress = newPx / range
                return Offset(0f, consumedDown)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                val range = collapseRangePx
                if (range <= 0f) return Velocity.Zero
                val p = headerProgress
                if (p <= 0f || p >= 1f) return Velocity.Zero
                // Positive when the fling would keep collapsing the header.
                val progressVelocity = -available.y / range
                // Let the fling's momentum decide where the header lands and hand that same
                // velocity to the settle spring so it continues the gesture from rest.
                val target = settleCollapseTarget(p, progressVelocity)
                animate(
                    initialValue = p,
                    targetValue = target,
                    initialVelocity = progressVelocity.coerceIn(
                        -COLLAPSE_MAX_FLING_PROGRESS,
                        COLLAPSE_MAX_FLING_PROGRESS,
                    ),
                    animationSpec = spring(
                        dampingRatio = 0.9f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ) { value, _ -> headerProgress = value.coerceIn(0f, 1f) }
                headerProgress = target
                return available
            }
        }
    }

    val contentScroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val wheelCollapse = remember(scope, contentScroll) {
        WheelCollapse(
            scope = scope,
            content = contentScroll,
            progress = { headerProgress },
            onProgress = { headerProgress = it },
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind { drawRect(accent) },
    ) {
        PullToRefreshScreen(
            isLoading = uiState.isLoading,
            hasContent = model != null,
            onRefresh = onRetry,
            headerConnection = headerNestedScroll,
            onWheel = wheelCollapse.onWheel,
        ) {
            DetailHeader(
                model = model,
                headerColor = accent,
                progress = { headerProgress },
                onCollapseRangeChanged = { range ->
                    if (range != collapseRangePx) collapseRangePx = range
                },
                onBack = onBack,
                compact = compactHeight,
                installState = installState,
                onInstall = onInstall,
                onLaunchApp = onLaunchApp,
                onUninstall = onUninstall,
            )
            SheetSurface(
                modifier = Modifier.weight(1f),
            ) {
                HandleBar(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = if (compactHeight) 8.dp else 14.dp, bottom = 4.dp),
                )
                when {
                    model != null -> DetailContent(
                        scrollState = contentScroll,
                        model = model,
                        installState = installState,
                        onInstall = onInstall,
                        onLaunchApp = onLaunchApp,
                        onUninstall = onUninstall,
                    )

                    uiState.isLoading -> Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        ScreenState(
                            kicker = stringResource(R.string.list_loading_kicker),
                            title = stringResource(R.string.detail_loading_title),
                            body = stringResource(R.string.list_loading_body),
                            actions = {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp),
                                    color = MyTestflightTheme.colors.brand,
                                    trackColor = MyTestflightTheme.colors.soft,
                                    strokeWidth = 3.dp,
                                )
                            },
                        )
                    }

                    else -> Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        ScreenState(
                            kicker = stringResource(R.string.list_error_kicker),
                            title = stringResource(R.string.detail_error_title),
                            body = uiState.error?.asString()
                                ?: stringResource(R.string.error_unexpected),
                            actions = {
                                PillButton(
                                    text = stringResource(R.string.retry),
                                    onClick = onRetry,
                                )
                            },
                        )
                    }
                }
            }
        }
        FriendlySnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
        )
    }
}

private fun nameScaleAt(progress: Float, compact: Boolean): Float {
    val expandedSp = if (compact) COMPACT_NAME_SP else EXPANDED_NAME_SP
    return (expandedSp + (COLLAPSED_NAME_SP - expandedSp) * progress) / EXPANDED_NAME_SP
}

private fun iconLetterScaleAt(progress: Float): Float =
    1f + (COLLAPSED_ICON_LETTER_SP / EXPANDED_ICON_LETTER_SP - 1f) * progress

@Composable
private fun DetailHeader(
    model: AppDetailModel?,
    headerColor: Color,
    /** Read in layout/draw so the drag never recomposes this header. */
    progress: () -> Float,
    onCollapseRangeChanged: (Float) -> Unit,
    onBack: (() -> Unit)?,
    compact: Boolean,
    installState: InstallState,
    onInstall: (ResolvedBuild) -> Unit,
    onLaunchApp: () -> Unit,
    onUninstall: () -> Unit,
) {
    val app = model?.details?.app
    val appName = app?.name ?: ""
    val developerLabel = when {
        app == null -> ""
        app.developer.isNotBlank() ->
            stringResource(R.string.detail_dev_internal, app.developer)

        else -> stringResource(R.string.detail_dev_internal_fallback)
    }
    val latest = app?.latestVersion
    val action = model?.action
    val actionVersionName = model?.actionVersion?.versionName
    val actionState = installState.takeIf {
        model != null &&
            it.appId == model.details.app.id &&
            (actionVersionName == null || it.versionName == actionVersionName)
    }
    val primaryLabel = model?.let { current ->
        installActionLabel(current.action, noBuild = current.actionVersion == null)
    } ?: " "
    val primaryDescription = model?.let { current ->
        installActionDescription(current.action, current.details.app.name)
    }
    val showSecondaryOpen = model != null &&
        model.installed != null &&
        model.action != InstallAction.Open
    val showUninstall = model?.installed != null
    val onPrimaryClick: () -> Unit = {
        val current = model
        if (current != null) {
            when (current.action) {
                InstallAction.Install, InstallAction.Update ->
                    current.headerBuild?.let(onInstall)

                InstallAction.Open -> onLaunchApp()
                InstallAction.Unsupported -> Unit
            }
        }
    }
    // The header keeps its expanded footprint while the payload loads, so the screen does not
    // jump from a short header to the full one. Content fades in over the placeholders.
    val headerContentAlpha by animateFloatAsState(
        targetValue = if (model == null) 0f else 1f,
        animationSpec = tween(180),
        label = "detailHeaderContent",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .headerBleed(color = headerColor)
            .statusBarsPadding()
            .padding(start = 18.dp, end = 18.dp, top = 14.dp),
    ) {
        Layout(
            content = {
                if (onBack != null) BackButton(onBack) else Spacer(Modifier)
                Text(
                    text = developerLabel.uppercase(Locale.getDefault()),
                    style = FriendlyType.DetailOverline,
                    color = MyTestflightTheme.colors.ink.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.graphicsLayer {
                        alpha = headerContentAlpha * (1f - progress())
                    },
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            shape = RoundedCornerShape(
                                (24f + (8f - 24f) * progress()).dp,
                            )
                            clip = true
                        }
                        .background(MyTestflightTheme.colors.heroOverlay(0.65f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = appName.take(1).uppercase(),
                        style = TextStyle(
                            fontFamily = JakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = EXPANDED_ICON_LETTER_SP.sp,
                        ),
                        color = MyTestflightTheme.colors.ink.copy(alpha = 0.85f),
                        modifier = Modifier.graphicsLayer {
                            val scale = iconLetterScaleAt(progress())
                            scaleX = scale
                            scaleY = scale
                            alpha = headerContentAlpha
                        },
                    )
                    val iconUrl = app?.iconUrl
                    if (iconUrl != null) {
                        AsyncImage(
                            model = iconUrl,
                            contentDescription = stringResource(
                                R.string.app_icon_content_description,
                                appName,
                            ),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
                Text(
                    text = appName.ifEmpty { " " },
                    style = FriendlyType.DetailTitle,
                    color = MyTestflightTheme.colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    // Scale one fixed text layout instead of animating fontSize: the glyphs
                    // then move with the rest of the header instead of re-laying out (and
                    // snapping) every frame.
                    modifier = Modifier.graphicsLayer {
                        val scale = nameScaleAt(progress(), compact)
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin(0f, 0f)
                        alpha = headerContentAlpha
                    },
                )
                Text(
                    text = app?.packageName?.ifEmpty { " " } ?: " ",
                    style = TextStyle(
                        fontFamily = JakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                    ),
                    color = MyTestflightTheme.colors.ink.copy(alpha = 0.62f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.graphicsLayer {
                        alpha = headerContentAlpha * (1f - progress())
                    },
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.graphicsLayer {
                        alpha = headerContentAlpha * (1f - progress())
                    },
                ) {
                    if (latest != null) {
                        HeaderTag(
                            text = stringResource(
                                R.string.detail_latest_tag,
                                latest.versionName,
                            ),
                            solid = true,
                        )
                        HeaderTag(
                            text = rememberShortFileSize(latest.sizeBytes),
                            solid = false,
                        )
                        rememberFormattedPublishedDate(
                            latest.publishedAt,
                            FormatStyle.SHORT,
                        )?.let { date ->
                            HeaderTag(text = date, solid = false)
                        }
                    } else {
                        // Reserve the chip row height while loading and for build-less apps.
                        Box(Modifier.graphicsLayer { alpha = 0f }) {
                            HeaderTag(text = " ", solid = true)
                        }
                    }
                }
                HeaderActionChip(
                    label = primaryLabel,
                    state = actionState,
                    solid = true,
                    enabled = model != null && action != InstallAction.Unsupported,
                    onClick = onPrimaryClick,
                    contentDescription = primaryDescription,
                    modifier = Modifier.graphicsLayer { alpha = headerContentAlpha },
                )
                if (showSecondaryOpen) {
                    HeaderActionChip(
                        label = stringResource(R.string.open),
                        state = null,
                        solid = false,
                        enabled = true,
                        onClick = onLaunchApp,
                        contentDescription = stringResource(
                            R.string.open_content_description,
                            appName,
                        ),
                        modifier = Modifier.graphicsLayer {
                            alpha = headerContentAlpha * (1f - progress())
                        },
                    )
                } else {
                    Spacer(Modifier)
                }
                if (showUninstall) {
                    HeaderActionChip(
                        label = stringResource(R.string.uninstall),
                        state = null,
                        solid = false,
                        enabled = true,
                        onClick = onUninstall,
                        contentDescription = stringResource(
                            R.string.uninstall_content_description,
                            appName,
                        ),
                        modifier = Modifier.graphicsLayer {
                            alpha = headerContentAlpha * (1f - progress())
                        },
                    )
                } else {
                    Spacer(Modifier)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .clipToBounds(),
        ) { measurables, constraints ->
            val collapse = progress()
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            val back = measurables[0].measure(loose)
            val hasBack = back.width > 0
            // Without a back button a compact header has nothing to put above the icon.
            val hasTopRow = hasBack || !compact
            val expandedIconSize = if (compact) CompactIconSize else ExpandedIconSize
            val iconSize = expandedIconSize + (CollapsedIconSize - expandedIconSize) * collapse
            val icon = measurables[2].measure(
                Constraints.fixed(iconSize.roundToPx(), iconSize.roundToPx()),
            )
            val primaryAction = measurables[6].measure(loose)
            val secondaryAction = measurables[7].measure(loose)
            val tertiaryAction = measurables[8].measure(loose)

            val rowHeight = 44.dp.roundToPx()
            val bottomPadding = 6.dp.roundToPx()
            val gapAfterRow = (if (compact) 6.dp else 18.dp).roundToPx()
            val gapIconName = 14.dp.roundToPx()
            val gapNamePackage = 5.dp.roundToPx()
            val gapPackageTags = 12.dp.roundToPx()
            val gapTagsActions = 6.dp.roundToPx()
            val gapActions = 8.dp.roundToPx()

            // Collapsed, the primary action sits at the right edge of the top row, so reserve
            // its width and the gap from the developer label and the scaled title.
            val reservedActionWidth = ((primaryAction.width + gapActions) * collapse).roundToInt()
            val developerMaxWidth = (
                constraints.maxWidth - back.width - 8.dp.roundToPx() - reservedActionWidth
                ).coerceAtLeast(0)
            val developer = measurables[1].measure(
                constraints.copy(
                    minWidth = 0,
                    maxWidth = developerMaxWidth,
                    minHeight = 0,
                ),
            )

            val expandedIconY = if (hasTopRow) rowHeight + gapAfterRow else 0
            val collapsedIconX = if (hasBack) back.width + 10.dp.roundToPx() else 0
            val iconX = collapsedIconX * collapse
            val collapsedNameX = iconX + icon.width + 8.dp.roundToPx()
            // Compact headers keep the name beside the icon at every stage of the collapse.
            val expandedNameX = if (compact) expandedIconSize.roundToPx() + gapIconName else 0
            val nameX = expandedNameX + (collapsedNameX - expandedNameX) * collapse
            // The title is measured once at its expanded size and drawn scaled down. Measure
            // it un-scaled wide enough that the scaled glyphs can still fill the collapsed
            // slot and ellipsize before the action chip.
            val nameScale = nameScaleAt(collapse, compact)
            val nameMaxWidth = (
                (constraints.maxWidth - nameX - reservedActionWidth) / nameScale
                )
                .roundToInt()
                .coerceAtLeast(1)
            val name = measurables[3].measure(loose.copy(maxWidth = nameMaxWidth))
            val packageText = measurables[4].measure(
                loose.copy(maxWidth = (constraints.maxWidth - expandedNameX).coerceAtLeast(0)),
            )
            val tags = measurables[5].measure(loose)

            val expandedIconBottom = expandedIconY + expandedIconSize.roundToPx()
            val expandedNameHeight = (name.height * nameScaleAt(0f, compact)).roundToInt()
            val expandedNameY = if (compact) {
                val textHeight = expandedNameHeight + gapNamePackage + packageText.height
                expandedIconY + (expandedIconSize.roundToPx() - textHeight) / 2
            } else {
                expandedIconBottom + gapIconName
            }
            val expandedPackageY = expandedNameY + expandedNameHeight + gapNamePackage
            val expandedTagsY =
                maxOf(expandedIconBottom, expandedPackageY + packageText.height) + gapPackageTags
            val expandedActionsY = expandedTagsY + tags.height + gapTagsActions
            val actionRowHeight = maxOf(
                primaryAction.height,
                secondaryAction.height,
                tertiaryAction.height,
            )
            val expandedHeight = expandedActionsY + actionRowHeight + bottomPadding
            val collapsedHeight = rowHeight + bottomPadding
            val height = (
                expandedHeight + (collapsedHeight - expandedHeight) * collapse
                ).roundToInt()
            // Report on every measure: a restored (non-zero) progress must still get the
            // real range before the next drag.
            onCollapseRangeChanged((expandedHeight - collapsedHeight).toFloat())

            val collapsedIconY = (rowHeight - icon.height) / 2f
            val iconY = expandedIconY + (collapsedIconY - expandedIconY) * collapse
            val collapsedNameY = (rowHeight - name.height * nameScale) / 2f
            val nameY = expandedNameY + (collapsedNameY - expandedNameY) * collapse

            // The primary action travels from the expanded chip row to the right edge of the
            // collapsed top row. The secondary Open chip stays behind and is clipped away.
            val actionCollapsedX = (constraints.maxWidth - primaryAction.width).toFloat()
            val actionX = actionCollapsedX * collapse
            val actionCollapsedY = (rowHeight - primaryAction.height) / 2f
            val actionY = expandedActionsY +
                (actionCollapsedY - expandedActionsY) * collapse
            val secondaryX = primaryAction.width + gapActions
            val secondaryY = expandedActionsY +
                (actionRowHeight - secondaryAction.height) / 2f
            // When Open is hidden its slot collapses to zero width, so Uninstall still sits
            // directly beside the primary chip.
            val tertiaryX = secondaryX + secondaryAction.width +
                if (secondaryAction.width > 0) gapActions else 0
            val tertiaryY = expandedActionsY +
                (actionRowHeight - tertiaryAction.height) / 2f

            layout(constraints.maxWidth, height) {
                back.place(0, (rowHeight - back.height) / 2)
                if (hasTopRow) {
                    developer.place(
                        if (hasBack) constraints.maxWidth - developer.width else 0,
                        (rowHeight - developer.height) / 2,
                    )
                }
                icon.place(iconX.roundToInt(), iconY.roundToInt())
                name.place(nameX.roundToInt(), nameY.roundToInt())
                packageText.place(expandedNameX, expandedPackageY)
                tags.place(0, expandedTagsY)
                primaryAction.place(actionX.roundToInt(), actionY.roundToInt())
                secondaryAction.place(secondaryX, secondaryY.roundToInt())
                tertiaryAction.place(tertiaryX, tertiaryY.roundToInt())
            }
        }
    }
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(MyTestflightTheme.colors.heroOverlay(0.6f))
            .clickCursor()
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(
                    bounded = true,
                    color = MyTestflightTheme.colors.ink,
                ),
                role = Role.Button,
                onClick = onBack,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.detail_back_content_description),
            tint = MyTestflightTheme.colors.ink,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun HeaderTag(text: String, solid: Boolean) {
    Text(
        text = text,
        style = FriendlyType.DetailTag,
        color = if (solid) MyTestflightTheme.colors.onSolid else MyTestflightTheme.colors.ink.copy(alpha = 0.8f),
        maxLines = 1,
        modifier = Modifier
            .clip(PillShape)
            .background(
                if (solid) MyTestflightTheme.colors.solid
                else MyTestflightTheme.colors.heroOverlay(0.55f),
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

/**
 * The header action uses the same pill language as the version/size/date chips: solid for the
 * primary action and translucent for the secondary Open action.
 */
@Composable
private fun HeaderActionChip(
    label: String,
    state: InstallState?,
    solid: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val text = when (state?.stage) {
        InstallStage.Downloading -> state.progress?.let { progress ->
            stringResource(R.string.installing_percent, (progress * 100).roundToInt())
        } ?: stringResource(R.string.installing)

        InstallStage.Verifying -> stringResource(R.string.verifying)
        InstallStage.Launching -> stringResource(R.string.opening_installer)
        else -> label
    }
    val container = when {
        !enabled -> MyTestflightTheme.colors.heroDisabledFill
        solid -> MyTestflightTheme.colors.solid
        else -> MyTestflightTheme.colors.heroOverlay(0.55f)
    }
    val content = when {
        !enabled -> MyTestflightTheme.colors.heroDisabledText
        solid -> MyTestflightTheme.colors.onSolid
        else -> MyTestflightTheme.colors.ink.copy(alpha = 0.8f)
    }
    Text(
        text = text,
        style = FriendlyType.PillLabel,
        color = content,
        maxLines = 1,
        modifier = modifier
            .clip(PillShape)
            .background(container)
            .clickCursor(enabled && state == null)
            .clickable(
                enabled = enabled && state == null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 9.dp)
            .semantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                }
            },
    )
}

@Composable
private fun DetailContent(
    scrollState: ScrollState,
    model: AppDetailModel,
    installState: InstallState,
    onInstall: (ResolvedBuild) -> Unit,
    onLaunchApp: () -> Unit,
    onUninstall: () -> Unit,
) {
    val details = model.details
    val latestName = details.app.latestVersion?.versionName
        ?: details.versions.firstOrNull()?.versionName
    val versionsByName = remember(model.versions) {
        model.versions.associateBy { state -> state.version.versionName }
    }
    HoverScrollbarBox(state = scrollState, modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                // Content sliding under the handle dissolves into the sheet instead of being
                // sliced by the gap above it.
                .sheetTopFade(
                    scrollOffsetPx = { scrollState.value.toFloat() },
                    color = MyTestflightTheme.colors.surface,
                ),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(scrollState)
                    // Keep a 1dp scroll range even when the content is shorter than the sheet so a
                    // drag always reaches the nested-scroll connection and collapses the header.
                    .heightIn(min = maxHeight + 1.dp)
                    .padding(start = 18.dp, end = 18.dp),
            ) {
            Text(
                text = stringResource(R.string.detail_about_title).uppercase(Locale.getDefault()),
                style = FriendlyType.Overline,
                color = MyTestflightTheme.colors.muted,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = details.app.description.ifBlank {
                    stringResource(R.string.detail_no_description)
                },
                style = FriendlyType.Body,
                color = MyTestflightTheme.colors.body,
            )
            Spacer(Modifier.height(16.dp))
            SectionHeader(
                title = stringResource(R.string.detail_versions_section),
                trailing = pluralStringResource(
                    R.plurals.detail_versions_count,
                    details.versions.size,
                    details.versions.size,
                ),
            )
            Spacer(Modifier.height(10.dp))
            if (details.versions.isEmpty()) {
                Text(
                    text = stringResource(R.string.detail_no_versions),
                    style = FriendlyType.Body,
                    color = MyTestflightTheme.colors.rowMeta,
                )
            } else {
                details.versions.forEach { version ->
                    VersionCard(
                        appName = details.app.name,
                        version = version,
                        build = versionsByName[version.versionName]?.build,
                        isLatest = version.versionName == latestName,
                        isInstalled = model.isInstalledVersion(version),
                        rowInstall = installState.takeIf {
                            it.appId == details.app.id && it.versionName == version.versionName
                        },
                        installBusy = installState.isActive,
                        onInstall = onInstall,
                        onLaunch = onLaunchApp,
                        onUninstall = onUninstall,
                    )
                }
            }
            Spacer(Modifier.height(9.dp))
            Spacer(Modifier.navigationBarsPadding())
            }
        }
    }
}

private val previewVersion = AppVersion(
    versionName = "1.4.2",
    versionCode = 142,
    minSdk = 26,
    releaseNotes = "Fixes login timeout and makes the opportunity table 40% faster.",
    publishedAt = "2026-11-19T08:00:00.000Z",
    sizeBytes = 7_340_032L,
    sha256 = null,
    downloadPath = "/api/v1/apps/crm/versions/1.4.2/download",
)

private val previewInstalledVersion = previewVersion.copy(
    versionName = "1.4.1",
    versionCode = 141,
    releaseNotes = "Adds the opportunity table.",
    publishedAt = "2026-11-05T08:00:00.000Z",
    sizeBytes = 7_100_416L,
    downloadPath = "/api/v1/apps/crm/versions/1.4.1/download",
)

private val previewApp = TestApp(
    id = "crm",
    name = "Internal CRM",
    packageName = "com.company.crm",
    iconUrl = null,
    latestVersion = previewVersion,
    description = "Manage customers, deals and the sales team's daily activity.",
    developer = "Platform Team",
    versionCount = 2,
)

private val previewArtifact = ApkArtifact(
    abi = "arm64-v8a",
    sizeBytes = previewVersion.sizeBytes,
    sha256 = null,
    downloadPath = "${previewVersion.downloadPath}?abi=arm64-v8a",
)

private val previewInstalledArtifact = previewArtifact.copy(
    sizeBytes = previewInstalledVersion.sizeBytes,
    downloadPath = "${previewInstalledVersion.downloadPath}?abi=arm64-v8a",
)

private val previewModel = AppDetailModel(
    details = AppDetails(
        app = previewApp,
        versions = listOf(previewVersion, previewInstalledVersion),
    ),
    installed = InstalledApp(packageName = "com.company.crm", versionCode = 141),
    headerBuild = ResolvedBuild(previewVersion, previewArtifact),
    actionVersion = previewVersion,
    actionAvailability = BuildAvailability.Available(previewArtifact),
    action = InstallAction.Update,
    versions = listOf(
        VersionState(previewVersion, BuildAvailability.Available(previewArtifact)),
        VersionState(
            previewInstalledVersion,
            BuildAvailability.Available(previewInstalledArtifact),
        ),
    ),
)

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun AppDetailPreview() {
    MyTestflightTheme {
        AppDetailScreen(
            uiState = AppDetailUiState(
                appId = "crm",
                isLoading = false,
                model = previewModel,
            ),
            installState = InstallState(
                appId = "crm",
                appName = "Internal CRM",
                versionName = "1.4.2",
                stage = InstallStage.Downloading,
                progress = 0.42f,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onRetry = {},
            onInstall = { _ -> },
            onLaunchApp = {},
            onUninstall = {},
        )
    }
}
