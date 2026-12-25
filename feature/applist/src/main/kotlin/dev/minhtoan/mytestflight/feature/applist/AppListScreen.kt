package dev.minhtoan.mytestflight.feature.applist

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import dev.minhtoan.mytestflight.designsystem.MyTestflightTheme
import dev.minhtoan.mytestflight.designsystem.components.FriendlySnackbarHost
import dev.minhtoan.mytestflight.designsystem.components.HandleBar
import dev.minhtoan.mytestflight.designsystem.components.HoverScrollbarBox
import dev.minhtoan.mytestflight.designsystem.components.PillButton
import dev.minhtoan.mytestflight.designsystem.components.PillStyle
import dev.minhtoan.mytestflight.designsystem.components.ScreenState
import dev.minhtoan.mytestflight.designsystem.components.SectionHeader
import dev.minhtoan.mytestflight.designsystem.components.SheetSurface
import dev.minhtoan.mytestflight.designsystem.components.clickCursor
import dev.minhtoan.mytestflight.designsystem.components.headerBleed
import dev.minhtoan.mytestflight.designsystem.components.onUnconsumedWheel
import dev.minhtoan.mytestflight.designsystem.components.rememberSyncedTextFieldState
import dev.minhtoan.mytestflight.designsystem.components.sheetTopFade
import dev.minhtoan.mytestflight.designsystem.text.UiText
import dev.minhtoan.mytestflight.designsystem.text.asString
import dev.minhtoan.mytestflight.designsystem.tokens.AppAccentPalette
import dev.minhtoan.mytestflight.designsystem.tokens.FriendlyType
import dev.minhtoan.mytestflight.domain.apk.BuildAvailability
import dev.minhtoan.mytestflight.domain.apk.ResolvedBuild
import dev.minhtoan.mytestflight.domain.installer.InstallAction
import dev.minhtoan.mytestflight.domain.model.ApkArtifact
import dev.minhtoan.mytestflight.domain.model.AppCatalogEntry
import dev.minhtoan.mytestflight.domain.model.AppVersion
import dev.minhtoan.mytestflight.domain.model.TestApp
import dev.minhtoan.mytestflight.feature.applist.components.AppRow
import dev.minhtoan.mytestflight.feature.applist.components.AppRowModel
import dev.minhtoan.mytestflight.feature.applist.install.InstallStage
import dev.minhtoan.mytestflight.feature.applist.install.InstallState
import dev.minhtoan.mytestflight.feature.applist.search.filterApps
import dev.minhtoan.mytestflight.feature.applist.ui.COLLAPSE_MAX_FLING_PROGRESS
import dev.minhtoan.mytestflight.feature.applist.ui.WheelCollapse
import dev.minhtoan.mytestflight.feature.applist.ui.formatShortFileSize
import dev.minhtoan.mytestflight.feature.applist.ui.settleCollapseTarget
import kotlin.math.roundToInt

private enum class ListStateKey { Loading, Error, Empty, NoResults, Content }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppListScreen(
    uiState: AppListUiState,
    installState: InstallState,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onQueryChange: (String) -> Unit,
    onInstall: (TestApp, ResolvedBuild) -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenApp: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    /** The app open in the detail pane beside this list, if there is one. */
    selectedAppId: String? = null,
    /** Landscape phones: shrink the hero so the list keeps most of the height. */
    compactHeight: Boolean = false,
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val visibleEntries = remember(uiState.apps, uiState.resolutions, uiState.query) {
        filterApps(uiState.apps, uiState.query)
            .mapNotNull { app -> uiState.resolutions[app.id] }
    }
    val rowModels = remember(visibleEntries, context) {
        visibleEntries.map { entry ->
            val version = entry.version
            AppRowModel(
                app = entry.app,
                version = version,
                build = entry.build,
                action = entry.action,
                accent = AppAccentPalette.colorFor(entry.app.id),
                versionSummary = if (version == null) {
                    context.getString(R.string.no_builds)
                } else {
                    context.getString(
                        R.string.list_version_summary,
                        version.versionName,
                        formatShortFileSize(
                            context,
                            entry.build?.artifact?.sizeBytes ?: version.sizeBytes,
                        ),
                    )
                },
            )
        }
    }
    val readyCount = remember(uiState.resolutions) {
        uiState.resolutions.values.count { it.build != null }
    }
    val stateKey = when {
        uiState.isLoading && uiState.apps.isEmpty() -> ListStateKey.Loading
        uiState.error != null && uiState.apps.isEmpty() -> ListStateKey.Error
        uiState.apps.isEmpty() -> ListStateKey.Empty
        visibleEntries.isEmpty() -> ListStateKey.NoResults
        else -> ListStateKey.Content
    }
    val installBusy = installState.isActive
    var headerOffsetPx by remember { mutableFloatStateOf(0f) }
    var headerFullHeightPx by remember { mutableFloatStateOf(0f) }
    var searchFocused by remember { mutableStateOf(false) }
    LaunchedEffect(stateKey) {
        if (stateKey != ListStateKey.Content) {
            headerOffsetPx = 0f
        }
    }
    val headerNestedScroll = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val max = headerFullHeightPx
                if (max <= 0f) return Offset.Zero
                val up = -available.y
                if (up <= 0f) return Offset.Zero
                val current = headerOffsetPx
                val new = (current + up).coerceAtMost(max)
                val consumed = new - current
                if (consumed <= 0f) return Offset.Zero
                headerOffsetPx = new
                return Offset(0f, -consumed)
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val down = available.y
                if (down <= 0f) return Offset.Zero
                val current = headerOffsetPx
                if (current <= 0f) return Offset.Zero
                val new = (current - down).coerceAtLeast(0f)
                val consumedDown = current - new
                if (consumedDown <= 0f) return Offset.Zero
                headerOffsetPx = new
                return Offset(0f, consumedDown)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                val max = headerFullHeightPx
                if (max <= 0f) return Velocity.Zero
                val fraction = (headerOffsetPx / max).coerceIn(0f, 1f)
                if (fraction <= 0f || fraction >= 1f) return Velocity.Zero
                // Positive when the fling would keep collapsing the hero.
                val progressVelocity = -available.y / max
                val target = settleCollapseTarget(fraction, progressVelocity)
                animate(
                    initialValue = fraction,
                    targetValue = target,
                    initialVelocity = progressVelocity.coerceIn(
                        -COLLAPSE_MAX_FLING_PROGRESS,
                        COLLAPSE_MAX_FLING_PROGRESS,
                    ),
                    animationSpec = spring(
                        dampingRatio = 0.9f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ) { value, _ -> headerOffsetPx = value.coerceIn(0f, 1f) * max }
                headerOffsetPx = target * max
                return available
            }
        }
    }
    // Focusing the search field collapses the hero the way scrolling up would; leaving the
    // field brings it back.
    LaunchedEffect(searchFocused, headerFullHeightPx) {
        val max = headerFullHeightPx
        if (max <= 0f) return@LaunchedEffect
        val target = if (searchFocused) max else 0f
        if (headerOffsetPx == target) return@LaunchedEffect
        animate(
            initialValue = headerOffsetPx,
            targetValue = target,
            animationSpec = spring(
                dampingRatio = 0.9f,
                stiffness = Spring.StiffnessMediumLow,
            ),
        ) { value, _ -> headerOffsetPx = value.coerceIn(0f, max) }
        headerOffsetPx = target
    }

    val scope = rememberCoroutineScope()
    val wheelCollapse = remember(scope, listState) {
        WheelCollapse(
            scope = scope,
            content = listState,
            progress = {
                if (headerFullHeightPx > 0f) headerOffsetPx / headerFullHeightPx else 0f
            },
            onProgress = { headerOffsetPx = it * headerFullHeightPx },
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onUnconsumedWheel(wheelCollapse.onWheel)
            // Taps on empty space clear the search focus; child clickables consume their taps
            // first, so this only fires when nothing else handled the gesture.
            .pointerInput(focusManager) {
                detectTapGestures { focusManager.clearFocus() }
            }
            .background(MyTestflightTheme.colors.hero),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ListHero(
                apps = uiState.apps,
                readyCount = readyCount,
                isLoading = uiState.isLoading,
                compact = compactHeight,
                query = uiState.query,
                onRefresh = onRefresh,
                collapseOffsetPx = { headerOffsetPx },
                onCollapsibleHeight = { headerFullHeightPx = it.toFloat() },
                onQueryChange = onQueryChange,
                onSearchFocusChanged = { searchFocused = it },
            )
            SheetSurface(
                modifier = Modifier.weight(1f),
            ) {
                HandleBar(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = if (compactHeight) 8.dp else 14.dp, bottom = 4.dp),
                )
                AnimatedContent(
                    targetState = stateKey,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    transitionSpec = {
                        fadeIn(tween(160)) togetherWith fadeOut(tween(120))
                    },
                    contentAlignment = Alignment.TopCenter,
                    label = "listState",
                ) { key ->
                    when (key) {
                        ListStateKey.Loading -> Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            ScreenState(
                                kicker = stringResource(R.string.list_loading_kicker),
                                title = stringResource(R.string.list_loading_title),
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

                        ListStateKey.Error -> Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            ScreenState(
                                kicker = stringResource(R.string.list_error_kicker),
                                title = stringResource(R.string.error_title),
                                body = uiState.error?.asString()
                                    ?: stringResource(R.string.error_unexpected),
                                actions = {
                                    PillButton(
                                        text = stringResource(R.string.retry),
                                        onClick = onRefresh,
                                    )
                                    PillButton(
                                        text = stringResource(R.string.list_open_settings),
                                        onClick = onOpenSettings,
                                        style = PillStyle.Cream,
                                    )
                                },
                            )
                        }

                        ListStateKey.Empty -> Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            ScreenState(
                                kicker = stringResource(R.string.list_empty_kicker),
                                title = stringResource(R.string.empty_title),
                                body = stringResource(R.string.empty_body),
                                actions = {
                                    PillButton(
                                        text = stringResource(R.string.retry),
                                        onClick = onRefresh,
                                        style = PillStyle.Cream,
                                    )
                                },
                            )
                        }

                        ListStateKey.NoResults -> Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            ScreenState(
                                kicker = stringResource(R.string.list_no_results_kicker),
                                title = stringResource(R.string.search_no_results_title),
                                body = stringResource(
                                    R.string.search_no_results_body,
                                    uiState.query,
                                ),
                            )
                        }

                        ListStateKey.Content -> ContentList(
                            listState = listState,
                            selectedAppId = selectedAppId,
                            query = uiState.query,
                            itemCount = visibleEntries.size,
                            rowModels = rowModels,
                            installBusy = installBusy,
                            installState = installState,
                            isLoading = uiState.isLoading,
                            nestedScrollConnection = headerNestedScroll,
                            onRefresh = onRefresh,
                            onOpenApp = onOpenApp,
                            onInstall = onInstall,
                            onLaunchApp = onLaunchApp,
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

@Composable
private fun ListHero(
    apps: List<TestApp>,
    readyCount: Int,
    isLoading: Boolean,
    compact: Boolean,
    query: String,
    onRefresh: () -> Unit,
    /** Read in layout/draw so collapsing the hero never recomposes it. */
    collapseOffsetPx: () -> Float,
    onCollapsibleHeight: (Int) -> Unit,
    onQueryChange: (String) -> Unit,
    onSearchFocusChanged: (Boolean) -> Unit,
) {
    var fullHeightPx by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .headerBleed(MyTestflightTheme.colors.hero)
            .statusBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clipToBounds()
                .collapseVertically(collapseOffsetPx),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged {
                        fullHeightPx = it.height.toFloat()
                        onCollapsibleHeight(it.height)
                    }
                    .graphicsLayer {
                        alpha = if (fullHeightPx > 0f) {
                            1f - (collapseOffsetPx() / fullHeightPx).coerceIn(0f, 1f)
                        } else {
                            1f
                        }
                    }
                    .padding(
                        start = 20.dp,
                        end = 12.dp,
                        top = if (compact) 4.dp else 18.dp,
                        bottom = if (compact) 4.dp else 14.dp,
                    ),
                verticalAlignment = if (compact) Alignment.CenterVertically else Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (!compact) {
                        Text(
                            text = stringResource(R.string.list_kicker),
                            style = FriendlyType.Kicker,
                            color = MyTestflightTheme.colors.ink.copy(alpha = 0.82f),
                        )
                    }
                    Text(
                        text = stringResource(R.string.apps_title),
                        style = FriendlyType.Hero,
                        color = MyTestflightTheme.colors.ink,
                    )
                    if (apps.isNotEmpty() && !compact) {
                        Spacer(Modifier.height(7.dp))
                        Text(
                            text = pluralStringResource(
                                R.plurals.list_ready_count,
                                readyCount,
                                readyCount,
                            ),
                            style = FriendlyType.Subtitle,
                            color = MyTestflightTheme.colors.ink.copy(alpha = 0.9f),
                        )
                    }
                }
                // Pull to refresh needs a finger; a mouse gets a button.
                IconButton(
                    onClick = onRefresh,
                    enabled = !isLoading,
                    modifier = Modifier.clickCursor(!isLoading),
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MyTestflightTheme.colors.ink,
                        disabledContentColor = MyTestflightTheme.colors.ink.copy(alpha = 0.4f),
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(
                            R.string.refresh_content_description,
                        ),
                    )
                }
            }
        }
        SearchField(
            query = query,
            onQueryChange = onQueryChange,
            onFocusChange = onSearchFocusChanged,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(if (compact) 10.dp else 14.dp))
    }
}

private fun Modifier.collapseVertically(offsetPx: () -> Float): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val collapse = offsetPx().roundToInt().coerceIn(0, placeable.height)
    layout(placeable.width, placeable.height - collapse) {
        placeable.place(0, -collapse)
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberSyncedTextFieldState(query, onQueryChange)
    TextField(
        state = state,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .onFocusChanged { onFocusChange(it.hasFocus) },
        textStyle = FriendlyType.SearchText.copy(color = MyTestflightTheme.colors.ink),
        placeholder = {
            Text(
                text = stringResource(R.string.search_hint),
                style = FriendlyType.SearchText,
                color = MyTestflightTheme.colors.ink.copy(alpha = 0.55f),
                maxLines = 1,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        },
        trailingIcon = if (state.text.isNotEmpty()) {
            {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.clickCursor(),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(
                            R.string.search_clear_content_description,
                        ),
                    )
                }
            }
        } else {
            null
        },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        shape = RoundedCornerShape(28.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MyTestflightTheme.colors.heroOverlay(1f),
            unfocusedContainerColor = MyTestflightTheme.colors.heroOverlay(0.72f),
            disabledContainerColor = MyTestflightTheme.colors.heroOverlay(0.5f),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            cursorColor = MyTestflightTheme.colors.ink,
            focusedTextColor = MyTestflightTheme.colors.ink,
            unfocusedTextColor = MyTestflightTheme.colors.ink,
            focusedPlaceholderColor = MyTestflightTheme.colors.ink.copy(alpha = 0.55f),
            unfocusedPlaceholderColor = MyTestflightTheme.colors.ink.copy(alpha = 0.55f),
            focusedLeadingIconColor = MyTestflightTheme.colors.ink.copy(alpha = 0.8f),
            unfocusedLeadingIconColor = MyTestflightTheme.colors.ink.copy(alpha = 0.8f),
            focusedTrailingIconColor = MyTestflightTheme.colors.ink,
            unfocusedTrailingIconColor = MyTestflightTheme.colors.ink,
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContentList(
    listState: LazyListState,
    selectedAppId: String?,
    query: String,
    itemCount: Int,
    rowModels: List<AppRowModel>,
    installBusy: Boolean,
    installState: InstallState,
    isLoading: Boolean,
    nestedScrollConnection: NestedScrollConnection,
    onRefresh: () -> Unit,
    onOpenApp: (String) -> Unit,
    onInstall: (TestApp, ResolvedBuild) -> Unit,
    onLaunchApp: (String) -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = isLoading,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        HoverScrollbarBox(state = listState, modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(nestedScrollConnection)
                    .sheetTopFade(
                        scrollOffsetPx = {
                            if (listState.firstVisibleItemIndex > 0) {
                                Float.MAX_VALUE
                            } else {
                                listState.firstVisibleItemScrollOffset.toFloat()
                            }
                        },
                        color = MyTestflightTheme.colors.surface,
                    ),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                item(key = "section", contentType = "section") {
                    SectionHeader(
                        title = if (query.isBlank()) {
                            stringResource(R.string.list_all_apps)
                        } else {
                            stringResource(R.string.list_results_for, query)
                        },
                        trailing = pluralStringResource(
                            R.plurals.list_item_count,
                            itemCount,
                            itemCount,
                        ),
                        modifier = Modifier.padding(
                            start = 18.dp,
                            end = 18.dp,
                            top = 2.dp,
                            bottom = 6.dp,
                        ),
                    )
                }
                items(
                    items = rowModels,
                    key = { model -> model.app.id },
                    contentType = { "app" },
                ) { model ->
                    AppRow(
                        model = model,
                        installBusy = installBusy,
                        rowInstall = installState.takeIf { it.appId == model.app.id },
                        onOpenDetail = onOpenApp,
                        onInstall = onInstall,
                        onLaunchApp = onLaunchApp,
                        selected = model.app.id == selectedAppId,
                    )
                }
                // Next to the navigation rail nothing else keeps the last row off the system bar;
                // above the bottom bar this inset is already consumed and takes no space.
                item(key = "bottom_inset", contentType = "inset") {
                    Spacer(Modifier.navigationBarsPadding())
                }
            }
        }
    }
}

private val previewVersion = AppVersion(
    versionName = "1.4.2",
    versionCode = 142,
    minSdk = 26,
    releaseNotes = "Fixes login timeout",
    publishedAt = "2026-11-19T08:00:00.000Z",
    sizeBytes = 7_340_032L,
    sha256 = null,
    downloadPath = "/api/v1/apps/crm/versions/1.4.2/download",
)

private val previewApps = listOf(
    TestApp(
        id = "crm",
        name = "Internal CRM",
        packageName = "com.company.crm",
        iconUrl = null,
        latestVersion = previewVersion,
        description = "CRM for the internal sales team",
        developer = "Platform Team",
        versionCount = 3,
    ),
    TestApp(
        id = "ops",
        name = "Ops Console",
        packageName = "com.company.ops",
        iconUrl = null,
        latestVersion = null,
    ),
)

private val previewArtifact = ApkArtifact(
    abi = "arm64-v8a",
    sizeBytes = previewVersion.sizeBytes,
    sha256 = null,
    downloadPath = "${previewVersion.downloadPath}?abi=arm64-v8a",
)

private val previewEntries = listOf(
    AppCatalogEntry(
        app = previewApps[0],
        version = previewVersion,
        availability = BuildAvailability.Available(previewArtifact),
        installed = null,
        action = InstallAction.Install,
    ),
    AppCatalogEntry(
        app = previewApps[1],
        version = null,
        availability = null,
        installed = null,
        action = InstallAction.Unsupported,
    ),
).associateBy { it.app.id }

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun AppListLoadedPreview() {
    MyTestflightTheme {
        AppListScreen(
            uiState = AppListUiState(
                isLoading = false,
                apps = previewApps,
                resolutions = previewEntries,
            ),
            installState = InstallState(),
            snackbarHostState = remember { SnackbarHostState() },
            onRefresh = {},
            onQueryChange = {},
            onInstall = { _, _ -> },
            onLaunchApp = {},
            onOpenApp = {},
            onOpenSettings = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun AppListEmptyPreview() {
    MyTestflightTheme {
        AppListScreen(
            uiState = AppListUiState(isLoading = false),
            installState = InstallState(),
            snackbarHostState = remember { SnackbarHostState() },
            onRefresh = {},
            onQueryChange = {},
            onInstall = { _, _ -> },
            onLaunchApp = {},
            onOpenApp = {},
            onOpenSettings = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun AppListErrorPreview() {
    MyTestflightTheme {
        AppListScreen(
            uiState = AppListUiState(
                isLoading = false,
                error = UiText.Res(R.string.error_network),
            ),
            installState = InstallState(),
            snackbarHostState = remember { SnackbarHostState() },
            onRefresh = {},
            onQueryChange = {},
            onInstall = { _, _ -> },
            onLaunchApp = {},
            onOpenApp = {},
            onOpenSettings = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun AppListInstallingPreview() {
    MyTestflightTheme {
        AppListScreen(
            uiState = AppListUiState(
                isLoading = false,
                apps = previewApps,
                resolutions = previewEntries,
            ),
            installState = InstallState(
                appId = "crm",
                appName = "Internal CRM",
                versionName = "1.4.2",
                stage = InstallStage.Downloading,
                progress = 0.42f,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onRefresh = {},
            onQueryChange = {},
            onInstall = { _, _ -> },
            onLaunchApp = {},
            onOpenApp = {},
            onOpenSettings = {},
        )
    }
}
