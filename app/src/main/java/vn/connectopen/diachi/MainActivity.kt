package vn.connectopen.diachi

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import kotlinx.coroutines.launch
import vn.connectopen.diachi.ui.DiaChiViewModel
import vn.connectopen.diachi.ui.MainTab
import vn.connectopen.diachi.ui.components.DiaChiLogoImage
import vn.connectopen.diachi.ui.components.PinAddressDialog
import vn.connectopen.diachi.ui.components.QrAddressCardDialog
import vn.connectopen.diachi.ui.components.UpdateAvailableDialog
import vn.connectopen.diachi.ui.components.WardDetailBottomSheet
import vn.connectopen.diachi.ui.screens.CatalogScreen
import vn.connectopen.diachi.ui.screens.LookupScreen
import vn.connectopen.diachi.ui.screens.PinnedScreen
import vn.connectopen.diachi.ui.screens.SettingsScreen
import vn.connectopen.diachi.ui.theme.DiaChiConnectTheme
import vn.connectopen.diachi.ui.theme.LocalBrandPalette

class MainActivity : ComponentActivity() {

    private val viewModel: DiaChiViewModel by viewModels()

    private fun extractAndHandleShare(incoming: Intent?) {
        if (incoming?.action == Intent.ACTION_SEND && incoming.type == "text/plain") {
            val sharedText = incoming.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
            if (sharedText.isNotBlank()) {
                viewModel.handleIncomingSharedText(sharedText)
            }
            incoming.action = null
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractAndHandleShare(intent)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        extractAndHandleShare(intent)

        setContent {
            val state by viewModel.uiState.collectAsState()
            val context = LocalContext.current
            val clipboard = LocalClipboardManager.current
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            var showGpsRationale by remember { mutableStateOf(false) }

            val locationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) { grants ->
                val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                if (granted) {
                    viewModel.runOfflineGpsLookup()
                } else {
                    viewModel.showGpsPermissionDeniedNotice()
                }
            }

            fun triggerGpsFlow() {
                val hasFine = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                val hasCoarse = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (hasFine || hasCoarse) {
                    viewModel.runOfflineGpsLookup()
                } else {
                    showGpsRationale = true
                }
            }

            fun copyWithFeedback(text: String) {
                clipboard.setText(AnnotatedString(text))
                scope.launch {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.copied_snackbar, text)
                    )
                }
            }

            fun openMaps(lat: Double, lon: Double, label: String) {
                val encodedLabel = Uri.encode(label)
                val geoUri = Uri.parse("geo:$lat,$lon?q=$lat,$lon($encodedLabel)")
                val intent = Intent(Intent.ACTION_VIEW, geoUri)
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                } else {
                    val webUri = Uri.parse("https://maps.google.com/?q=$lat,$lon")
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
                }
            }

            fun shareText(text: String) {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                runCatching {
                    context.startActivity(Intent.createChooser(intent, context.getString(R.string.action_share)))
                }
            }

            fun openUrl(url: String) {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            }

            LaunchedEffect(state.updateStatusMessage) {
                val msg = state.updateStatusMessage
                if (!msg.isNullOrBlank()) {
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearUpdateStatusMessage()
                }
            }

            DiaChiConnectTheme(
                themeMode = state.themeMode,
                dynamicColorEnabled = state.dynamicColorEnabled
            ) {
                val palette = LocalBrandPalette.current
                LaunchedEffect(palette.isDark) {
                    val transparent = android.graphics.Color.TRANSPARENT
                    enableEdgeToEdge(
                        statusBarStyle = if (palette.isDark) {
                            SystemBarStyle.dark(transparent)
                        } else {
                            SystemBarStyle.light(transparent, transparent)
                        },
                        navigationBarStyle = if (palette.isDark) {
                            SystemBarStyle.dark(transparent)
                        } else {
                            SystemBarStyle.light(transparent, transparent)
                        }
                    )
                }
                val config = LocalConfiguration.current
                val useRail = config.screenWidthDp >= 600

                BackHandler(enabled = state.currentTab == MainTab.CATALOG &&
                    (state.selectedNewProvince != null || state.selectedLegacyProvince != null)
                ) {
                    viewModel.navigateCatalogBack()
                }

                val navItems = listOf(
                    NavDestination(MainTab.LOOKUP, R.string.nav_lookup, Icons.Outlined.SwapVert),
                    NavDestination(MainTab.CATALOG, R.string.nav_catalog, Icons.Outlined.Explore),
                    NavDestination(MainTab.PINNED, R.string.nav_pinned, Icons.Outlined.Bookmark),
                    NavDestination(MainTab.SETTINGS, R.string.nav_settings, Icons.Outlined.Settings)
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = palette.bgPrimary,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        Column(modifier = Modifier.background(palette.navSurface)) {
                            TopAppBar(
                                modifier = Modifier.statusBarsPadding(),
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = palette.navSurface,
                                    titleContentColor = palette.textPrimary
                                ),
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        DiaChiLogoImage(size = 32.dp, cornerRadius = 9.dp)
                                        Text(
                                            text = stringResource(R.string.app_name),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = (-0.5).sp,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                    }
                                },
                                actions = {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = palette.mintContainer,
                                        modifier = Modifier.padding(end = 12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.mintAccent)
                                            )
                                            Text(
                                                text = stringResource(R.string.status_offline_100),
                                                color = palette.onMintContainer,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            )
                            HorizontalDivider(color = palette.dividerSep)
                        }
                    },
                    bottomBar = {
                        if (!useRail) {
                            // Compact 4-item Floating Pill Dock (Option A)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(palette.bgPrimary)
                                    .navigationBarsPadding()
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(28.dp),
                                    color = palette.navSurface,
                                    border = BorderStroke(1.dp, palette.surfaceStroke),
                                    shadowElevation = 6.dp
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp, vertical = 5.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        navItems.forEach { dest ->
                                            val selected = state.currentTab == dest.tab
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 46.dp)
                                                    .clip(RoundedCornerShape(22.dp))
                                                    .clickable { viewModel.selectTab(dest.tab) },
                                                shape = RoundedCornerShape(22.dp),
                                                color = if (selected) palette.accentPrimary else Color.Transparent
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(
                                                        imageVector = dest.icon,
                                                        contentDescription = stringResource(dest.labelRes),
                                                        tint = if (selected) palette.onCtaInk else palette.textSecondary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text(
                                                        text = stringResource(dest.labelRes),
                                                        color = if (selected) palette.onCtaInk else palette.textSecondary,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = palette.navSurface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(Modifier.size(8.dp))
                                navItems.forEach { dest ->
                                    val selected = state.currentTab == dest.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = dest.icon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(dest.labelRes),
                                                fontSize = 11.sp
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = palette.accentPrimary,
                                            selectedTextColor = palette.accentPrimary,
                                            indicatorColor = palette.accentContainer,
                                            unselectedIconColor = palette.textSecondary,
                                            unselectedTextColor = palette.textSecondary
                                        )
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(palette.dividerSep)
                            )
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            when (state.currentTab) {
                                MainTab.LOOKUP -> LookupScreen(
                                    state = state,
                                    formatCopy = viewModel::formatAddressForCopy,
                                    formatContextCopy = viewModel::formatContextCopy,
                                    onSelectSubMode = viewModel::selectLookupSubMode,
                                    onQueryChange = { viewModel.updateQuery(it) },
                                    onSubmitQuery = viewModel::submitCurrentQueryToHistory,
                                    onClearHistory = viewModel::clearRecentHistory,
                                    onFilterModeChange = viewModel::setSearchFilterMode,
                                    onBatchInputChange = viewModel::updateBatchInput,
                                    onRunBatchConvert = viewModel::runBatchConvert,
                                    onRequestGpsLookup = ::triggerGpsFlow,
                                    onOpenWardDetail = { code, street ->
                                        viewModel.openWardDetail(code, street)
                                    },
                                    onOpenQrCard = viewModel::openQrCard,
                                    onCopyText = ::copyWithFeedback,
                                    onPinWard = { ward, street, hint ->
                                        viewModel.startPinWard(ward, street, hint)
                                    }
                                )

                                MainTab.CATALOG -> CatalogScreen(
                                    state = state,
                                    formatCopy = viewModel::formatAddressForCopy,
                                    onCatalogModeChange = viewModel::setCatalogMode,
                                    onNewProvinceFilterChange = viewModel::setNewProvinceFilter,
                                    onFilterQueryChange = viewModel::updateCatalogFilterQuery,
                                    onOpenNewProvince = viewModel::openNewProvince,
                                    onOpenLegacyProvince = viewModel::openLegacyProvince,
                                    onOpenLegacyDistrict = viewModel::openLegacyDistrict,
                                    onNavigateBack = { viewModel.navigateCatalogBack() },
                                    onOpenWardDetail = { code -> viewModel.openWardDetail(code) },
                                    onCopyText = ::copyWithFeedback,
                                    onPinWard = { ward -> viewModel.startPinWard(ward) }
                                )

                                MainTab.PINNED -> PinnedScreen(
                                    state = state,
                                    formatCopy = viewModel::formatAddressForCopy,
                                    onFilterChange = viewModel::updatePinnedFilter,
                                    onOpenWardDetail = { pinned ->
                                        viewModel.openWardDetail(pinned.wardCode, pinned.streetNote)
                                    },
                                    onOpenQrCard = viewModel::openQrCard,
                                    onCopyAddress = ::copyWithFeedback,
                                    onOpenMaps = ::openMaps,
                                    onRemovePinned = viewModel::removePinnedAddress
                                )

                                MainTab.SETTINGS -> SettingsScreen(
                                    state = state,
                                    onThemeModeChange = viewModel::setThemeMode,
                                    onDynamicColorChange = viewModel::setDynamicColor,
                                    onCopyFormatChange = viewModel::setCopyFormatMode,
                                    onOpenUrl = ::openUrl,
                                    onSyncDataOta = viewModel::syncDatabaseOta,
                                    onCheckUpdates = {
                                        if (state.latestFoundTag != null) {
                                            viewModel.openPendingUpdateDialog()
                                        } else {
                                            viewModel.checkForUpdates(userTriggered = true)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // GPS Pre-Prompt Rationale Dialog (Google Play Location Policy Compliant)
                if (showGpsRationale) {
                    AlertDialog(
                        onDismissRequest = { showGpsRationale = false },
                        containerColor = palette.surfaceLowest,
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = palette.accentPrimary
                            )
                        },
                        title = {
                            Text(
                                text = stringResource(R.string.gps_rationale_title),
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Text(
                                text = stringResource(R.string.gps_rationale_body),
                                color = palette.textSecondary,
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    showGpsRationale = false
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accentPrimary,
                                    contentColor = palette.onCtaInk
                                )
                            ) {
                                Text(stringResource(R.string.gps_allow_cta))
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showGpsRationale = false }) {
                                Text(stringResource(R.string.action_cancel))
                            }
                        }
                    )
                }

                // Ward Detail Modal Sheet
                state.wardDetail?.let { detail ->
                    val formatted = viewModel.formatAddressForCopy(
                        streetPrefix = detail.streetContext,
                        wardName = detail.ward.name,
                        provinceName = detail.ward.provinceName,
                        postalCode = detail.ward.postalCode
                    )
                    WardDetailBottomSheet(
                        detail = detail,
                        formattedAddress = formatted,
                        onDismiss = viewModel::closeWardDetail,
                        onCopyAddress = ::copyWithFeedback,
                        onPinWard = {
                            val hint = detail.mappings
                                .filterNot { it.isRecent2026 }
                                .take(3)
                                .joinToString(", ") { it.formatOldFull() }
                                .ifBlank { detail.ward.legacySummary }
                            viewModel.startPinWard(detail.ward, detail.streetContext, hint)
                        },
                        onOpenQrCard = viewModel::openQrCard,
                        onOpenMaps = ::openMaps,
                        onShare = ::shareText,
                        onReportIssueUrl = ::openUrl
                    )
                }

                // Offline Scannable QR Card Dialog
                state.qrCardPayload?.let { qrPayload ->
                    QrAddressCardDialog(
                        payload = qrPayload,
                        onCopyText = ::copyWithFeedback,
                        onDismiss = viewModel::dismissQrCard
                    )
                }

                // Pin Address Dialog
                state.pinDraft?.let { draft ->
                    PinAddressDialog(
                        draft = draft,
                        onSave = { label, street ->
                            viewModel.savePinnedAddress(label, street)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.pin_saved_snackbar, label.ifBlank { draft.ward.shortName })
                                )
                            }
                        },
                        onDismiss = viewModel::dismissPinDialog
                    )
                }

                // GitHub Update Dialog (github flavor only)
                state.availableUpdate?.let { update ->
                    UpdateAvailableDialog(
                        update = update,
                        onUpdate = { u ->
                            viewModel.dismissUpdateDialog()
                            openUrl(u.downloadUrl)
                        },
                        onDismiss = viewModel::dismissUpdateDialog
                    )
                }
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val labelRes: Int,
    val icon: ImageVector
)
