package com.example

import android.Manifest
import android.app.PictureInPictureParams
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.AppAccessMode
import com.example.data.model.AppConfigDoc
import com.example.data.model.CloudPhoneEntity
import com.example.data.model.DeviceKeyDoc
import com.example.data.model.KeyApprovalStatus
import com.example.data.model.VirtualAppId
import com.example.data.repository.SecurityControlRepository
import com.example.service.FloatingMiniPhoneService
import com.example.ui.CloudPhoneViewModel
import com.example.ui.MainTab
import com.example.ui.SecurityControlViewModel
import com.example.ui.SecurityUiState
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOutWithCleanup
import com.example.ui.components.CopyCloudPhoneDialog
import com.example.ui.screens.AdminControlScreen
import com.example.ui.screens.AppLockedScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CloudAppsHubScreen
import com.example.ui.screens.CreateCloudPhonesSheet
import com.example.ui.screens.FleetDashboardScreen
import com.example.ui.screens.FullVirtualPhoneScreen
import com.example.ui.screens.KeyApprovalLockScreen
import com.example.ui.screens.MiniDesktopScreen
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CloudPhoneTheme
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.InfinixGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextSecondary
import com.example.util.DeviceKeyManager
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: CloudPhoneViewModel by viewModels()
    private val isInPipMode = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.handleShortcutIntent(intent)

        setContent {
            CloudPhoneTheme {
                SecurityGatedEntry(
                    cloudPhoneViewModel = viewModel,
                    isInPipMode = isInPipMode.value,
                    onEnterPipMode = { enterMobilePipMode() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleShortcutIntent(intent)
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: android.content.res.Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode.value = isInPictureInPictureMode
    }

    private fun enterMobilePipMode(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
        ) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(9, 16))
                .build()
            return enterPictureInPictureMode(params)
        }
        return false
    }
}

@Composable
fun SecurityGatedEntry(
    cloudPhoneViewModel: CloudPhoneViewModel,
    isInPipMode: Boolean,
    onEnterPipMode: () -> Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    var showDeveloperBanner by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        showDeveloperBanner = true
        delay(5000L)
        showDeveloperBanner = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val user = currentUser
        if (user == null) {
            LaunchedEffect(Unit) {
                FloatingMiniPhoneService.stop(context)
            }
            AuthScreen(onAuthSuccess = {})
        } else {
            key(user.uid) {
                val deviceKey = remember(context) { DeviceKeyManager.getOrCreateDeviceKey(context) }
                val deviceModel = remember { DeviceKeyManager.getDeviceModelLabel() }
                val displayName = remember(user) {
                    user.displayName?.takeIf { it.isNotBlank() }
                        ?: user.email?.substringBefore("@")
                        ?: "Cloud User"
                }

                val securityViewModel: SecurityControlViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(
                                this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                            )
                            SecurityControlViewModel(
                                repository = SecurityControlRepository(app),
                                currentUserId = user.uid,
                                userEmail = user.email.orEmpty(),
                                userEmailVerified = user.isEmailVerified,
                                userName = displayName,
                                deviceKey = deviceKey,
                                deviceModel = deviceModel
                            )
                        }
                    }
                )

                val isAdmin by securityViewModel.isAdmin.collectAsStateWithLifecycle()
                val appConfigState by securityViewModel.appConfigState.collectAsStateWithLifecycle()
                val myDeviceKeyState by securityViewModel.myDeviceKeyState.collectAsStateWithLifecycle()
                val allDeviceKeysState by securityViewModel.allDeviceKeysState.collectAsStateWithLifecycle()

                val appConfig = (appConfigState as? SecurityUiState.Success)?.data
                val myKeyDoc = (myDeviceKeyState as? SecurityUiState.Success)?.data
                val allKeys = (allDeviceKeysState as? SecurityUiState.Success)?.data ?: emptyList()

                val performSignOut: () -> Unit = {
                    FloatingMiniPhoneService.stop(context)
                    signOutWithCleanup(credentialManager, scope)
                }

                when {
                    !isAdmin && (appConfigState is SecurityUiState.Loading || myDeviceKeyState is SecurityUiState.Loading) -> {
                        LaunchedEffect(Unit) { FloatingMiniPhoneService.stop(context) }
                        SecurityVerificationLoadingScreen()
                    }

                    !isAdmin && (appConfigState is SecurityUiState.Error || myDeviceKeyState is SecurityUiState.Error) -> {
                        LaunchedEffect(Unit) { FloatingMiniPhoneService.stop(context) }
                        KeyApprovalLockScreen(
                            deviceKey = deviceKey,
                            keyStatus = KeyApprovalStatus.PENDING,
                            userName = displayName,
                            userEmail = user.email.orEmpty(),
                            deviceModel = deviceModel,
                            telegramUsername = appConfig?.resolvedTelegram() ?: "shakib_Ahmed_007",
                            onRefreshStatus = { securityViewModel.refreshMyKeyRegistration() },
                            onSignOut = performSignOut
                        )
                    }

                    !isAdmin && appConfig != null && appConfig.resolvedMode() != AppAccessMode.ACTIVE -> {
                        LaunchedEffect(appConfig.mode) { FloatingMiniPhoneService.stop(context) }
                        AppLockedScreen(
                            appConfig = appConfig,
                            userEmail = user.email.orEmpty(),
                            onSignOut = performSignOut
                        )
                    }

                    !isAdmin && myKeyDoc?.resolvedStatus() != KeyApprovalStatus.APPROVED -> {
                        LaunchedEffect(myKeyDoc?.status) { FloatingMiniPhoneService.stop(context) }
                        KeyApprovalLockScreen(
                            deviceKey = deviceKey,
                            keyStatus = myKeyDoc?.resolvedStatus() ?: KeyApprovalStatus.PENDING,
                            userName = displayName,
                            userEmail = user.email.orEmpty(),
                            deviceModel = deviceModel,
                            telegramUsername = appConfig?.resolvedTelegram() ?: "shakib_Ahmed_007",
                            onRefreshStatus = { securityViewModel.refreshMyKeyRegistration() },
                            onSignOut = performSignOut
                        )
                    }

                    else -> {
                        CloudPhoneAppRoot(
                            viewModel = cloudPhoneViewModel,
                            securityViewModel = securityViewModel,
                            isAdmin = isAdmin,
                            adminEmail = user.email.orEmpty(),
                            deviceKey = deviceKey,
                            appConfig = appConfig ?: AppConfigDoc(),
                            allDeviceKeys = allKeys,
                            isInPipMode = isInPipMode,
                            onEnterPipMode = onEnterPipMode,
                            onSignOut = performSignOut
                        )
                    }
                }
            }
        }

        // 5-second Dynamic Developer Banner at Bottom on Launch
        if (!isInPipMode) {
            AnimatedVisibility(
                visible = showDeveloperBanner,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(),
                exit = slideOutVertically(
                    targetOffsetY = { it }
                ) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                DeveloperDynamicBanner(
                    onTelegramClick = {
                        DeviceKeyManager.openTelegramInbox(
                            context = context,
                            telegramUsername = "shakib_Ahmed_007"
                        )
                    },
                    onDismiss = { showDeveloperBanner = false }
                )
            }
        }
    }
}

@Composable
private fun SecurityVerificationLoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = CyberCyan)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Verifying Security & Access Key...",
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CloudPhoneAppRoot(
    viewModel: CloudPhoneViewModel,
    securityViewModel: SecurityControlViewModel,
    isAdmin: Boolean,
    adminEmail: String,
    deviceKey: String,
    appConfig: AppConfigDoc,
    allDeviceKeys: List<DeviceKeyDoc>,
    isInPipMode: Boolean,
    onEnterPipMode: () -> Boolean,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val phones by viewModel.phones.collectAsStateWithLifecycle()
    val miniPhones by viewModel.miniDesktopPhones.collectAsStateWithLifecycle()
    val customApps by viewModel.customCloudApps.collectAsStateWithLifecycle()
    val hostApps by viewModel.hostApps.collectAsStateWithLifecycle()
    val memoryTelemetry by viewModel.memoryTelemetry.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val brandFilter by viewModel.brandFilter.collectAsStateWithLifecycle()
    val fullScreenPhoneId by viewModel.fullScreenPhoneId.collectAsStateWithLifecycle()
    val focusedMiniPhoneId by viewModel.focusedMiniPhoneId.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showCreateSheet by remember { mutableStateOf(false) }
    var copyTargetPhone by remember { mutableStateOf<CloudPhoneEntity?>(null) }
    var pendingOverlayPhoneId by remember { mutableStateOf<Long?>(null) }
    var showOverlayPermissionDialog by remember { mutableStateOf(false) }

    LaunchedEffect(isAdmin, selectedTab) {
        if (!isAdmin && selectedTab == MainTab.ADMIN) {
            viewModel.selectTab(MainTab.FLEET)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        pendingOverlayPhoneId?.let { targetId ->
            FloatingMiniPhoneService.start(context, targetId)
            scope.launch {
                snackbarHostState.showSnackbar("Mini Phone floating outside app!")
            }
            pendingOverlayPhoneId = null
        }
    }

    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val targetId = pendingOverlayPhoneId
        if (targetId != null && Settings.canDrawOverlays(context)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                FloatingMiniPhoneService.start(context, targetId)
                scope.launch {
                    snackbarHostState.showSnackbar("Mini Phone floating outside app!")
                }
                pendingOverlayPhoneId = null
            }
        }
    }

    fun triggerFloatOutsideApp(phoneId: Long) {
        if (Settings.canDrawOverlays(context)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                pendingOverlayPhoneId = phoneId
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                FloatingMiniPhoneService.start(context, phoneId)
                scope.launch {
                    snackbarHostState.showSnackbar("Mini Phone is now floating outside the app! Minimize app to use it anywhere.")
                }
            }
        } else {
            pendingOverlayPhoneId = phoneId
            showOverlayPermissionDialog = true
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(Unit) {
        securityViewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (selectedTab != MainTab.FLEET && fullScreenPhoneId == null) {
        BackHandler {
            viewModel.selectTab(MainTab.FLEET)
        }
    }

    val fullScreenPhone = remember(phones, fullScreenPhoneId) {
        fullScreenPhoneId?.let { id -> phones.firstOrNull { it.id == id } }
    }

    // If Android PiP is active, render only the live phone viewport cleanly
    if (isInPipMode) {
        val pipPhone = fullScreenPhone
            ?: phones.firstOrNull { it.id == focusedMiniPhoneId }
            ?: phones.firstOrNull()
        if (pipPhone != null) {
            com.example.ui.components.VirtualPhoneViewport(
                phone = pipPhone,
                customCloudApps = customApps,
                installedAppsFlow = viewModel.observeInstalledApps(pipPhone.id),
                hostApps = hostApps,
                memoryTelemetry = memoryTelemetry,
                notesFlow = viewModel.observeNotes(pipPhone.id),
                otpMessagesFlow = viewModel.observeOtpMessages(pipPhone.id),
                isCompactMini = true,
                onSelectApp = { app -> viewModel.launchVirtualApp(pipPhone.id, app) },
                onLaunchUrl = { url -> viewModel.launchUrlInPhone(pipPhone.id, url) },
                onBrowserUrlChanged = { url -> viewModel.updateBrowserUrlOnly(pipPhone.id, url) },
                onInstallPlayApp = { item -> viewModel.installPlayApp(pipPhone.id, item) },
                onUninstallPlayApp = { key -> viewModel.uninstallPlayApp(pipPhone.id, key) },
                onChangePerf = { perf -> viewModel.updatePerformanceMode(pipPhone.id, perf) },
                onTurboBoost = { viewModel.runTurboBoost(pipPhone.name) },
                onUpdateWallpaper = { key, uri -> viewModel.updateWallpaper(pipPhone.id, key, uri) },
                onAddNote = { title, body -> viewModel.addNote(pipPhone.id, title, body) },
                onDeleteNote = viewModel::deleteNote,
                onPinAppToHome = { _, _, _ -> },
                onChangeCountryAndRange = { c, r -> viewModel.updateCountryAndRange(pipPhone.id, c, r) },
                onRegenerateNumber = { viewModel.regenerateNumber(pipPhone.id) },
                onSendAccountOtp = { acct, svc -> viewModel.sendAccountOtp(pipPhone.id, acct, svc) },
                onVerifyAccountOtp = { otp -> viewModel.verifyAccountOtp(pipPhone.id, otp) }
            )
            return
        }
    }

    val visibleTabs = remember(isAdmin) {
        if (isAdmin) MainTab.entries else MainTab.entries.filter { it != MainTab.ADMIN }
    }
    val pendingKeysCount = remember(allDeviceKeys) {
        allDeviceKeys.count { it.resolvedStatus() == KeyApprovalStatus.PENDING }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        visibleTabs.forEach { tab ->
                            val selected = selectedTab == tab
                            val tabAccent = tabAccentColor(tab)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    TabIcon(
                                        tab = tab,
                                        selected = selected,
                                        miniCount = miniPhones.size,
                                        pendingKeysCount = pendingKeysCount
                                    )
                                },
                                label = { Text(tabLabel(tab), fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = tabAccent,
                                    selectedTextColor = tabAccent,
                                    indicatorColor = tabAccent.copy(alpha = 0.18f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = ObsidianBg,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    floatingActionButton = {
                        if (selectedTab == MainTab.FLEET) {
                            ExtendedFloatingActionButton(
                                onClick = { showCreateSheet = true },
                                containerColor = AuroraPurple,
                                contentColor = Color.White,
                                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                                text = { Text("Create 1–5", fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("fab_create_phones")
                            )
                        }
                    },
                    bottomBar = {
                        if (!useNavigationRail) {
                            NavigationBar(
                                containerColor = ObsidianSurface
                            ) {
                                visibleTabs.forEach { tab ->
                                    val selected = selectedTab == tab
                                    val tabAccent = tabAccentColor(tab)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(tab) },
                                        icon = {
                                            TabIcon(
                                                tab = tab,
                                                selected = selected,
                                                miniCount = miniPhones.size,
                                                pendingKeysCount = pendingKeysCount
                                            )
                                        },
                                        label = { Text(tabLabel(tab), fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = tabAccent,
                                            selectedTextColor = tabAccent,
                                            indicatorColor = tabAccent.copy(alpha = 0.18f),
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            MainTab.FLEET -> FleetDashboardScreen(
                                phones = phones,
                                miniDesktopCount = miniPhones.size,
                                brandFilter = brandFilter,
                                memoryTelemetry = memoryTelemetry,
                                onSelectBrandFilter = viewModel::setBrandFilter,
                                onOpenCreateSheet = { showCreateSheet = true },
                                onBootFullScreen = viewModel::bootFullScreen,
                                onOpenMiniDesktop = { id -> viewModel.openInMiniDesktop(id, switchTab = true) },
                                onFloatOutsideApp = ::triggerFloatOutsideApp,
                                onCopyPhone = { phone -> copyTargetPhone = phone },
                                onToggleMirrorSync = viewModel::toggleMirrorSync,
                                onPinToHomeScreen = { phone ->
                                    viewModel.pinToHomeScreen(
                                        context = context,
                                        phone = phone,
                                        openAsMiniDesktop = true
                                    )
                                },
                                onDeletePhone = viewModel::deletePhone,
                                isAdmin = isAdmin,
                                deviceKey = deviceKey,
                                onOpenAdminPanel = { viewModel.selectTab(MainTab.ADMIN) },
                                onSignOut = onSignOut
                            )

                            MainTab.MINI_DESKTOP -> MiniDesktopScreen(
                                allPhones = phones,
                                activeMiniPhones = miniPhones,
                                focusedPhoneId = focusedMiniPhoneId,
                                customCloudApps = customApps,
                                hostApps = hostApps,
                                memoryTelemetry = memoryTelemetry,
                                observeNotes = viewModel::observeNotes,
                                observeInstalledApps = viewModel::observeInstalledApps,
                                observeOtpMessages = viewModel::observeOtpMessages,
                                onFocusWindow = viewModel::focusMiniWindow,
                                onOpenMiniWindow = { id -> viewModel.openInMiniDesktop(id, switchTab = false) },
                                onCloseMiniWindow = viewModel::closeMiniDesktop,
                                onExpandFullScreen = viewModel::bootFullScreen,
                                onFloatOutsideApp = ::triggerFloatOutsideApp,
                                onCopyPhone = { phone -> copyTargetPhone = phone },
                                onToggleMirrorSync = viewModel::toggleMirrorSync,
                                onUpdateMiniPosition = viewModel::updateMiniPosition,
                                onArrangeGrid = viewModel::arrangeMiniDesktopGrid,
                                onCascade = viewModel::cascadeMiniDesktop,
                                onSelectApp = viewModel::launchVirtualApp,
                                onLaunchUrl = viewModel::launchUrlInPhone,
                                onBrowserUrlChanged = viewModel::updateBrowserUrlOnly,
                                onInstallPlayApp = viewModel::installPlayApp,
                                onUninstallPlayApp = viewModel::uninstallPlayApp,
                                onChangePerf = viewModel::updatePerformanceMode,
                                onTurboBoost = viewModel::runTurboBoost,
                                onUpdateWallpaper = viewModel::updateWallpaper,
                                onAddNote = viewModel::addNote,
                                onDeleteNote = viewModel::deleteNote,
                                onChangeCountryAndRange = viewModel::updateCountryAndRange,
                                onRegenerateNumber = viewModel::regenerateNumber,
                                onSendAccountOtp = viewModel::sendAccountOtp,
                                onVerifyAccountOtp = viewModel::verifyAccountOtp,
                                onPinToHomeScreen = { phone, appId, label, url ->
                                    viewModel.pinToHomeScreen(
                                        context = context,
                                        phone = phone,
                                        openAsMiniDesktop = true,
                                        appId = appId,
                                        appLabel = label,
                                        appUrl = url
                                    )
                                },
                                onOpenCreateSheet = { showCreateSheet = true }
                            )

                            MainTab.CLOUD_APPS -> CloudAppsHubScreen(
                                phones = phones,
                                customCloudApps = customApps,
                                hostApps = hostApps,
                                onAddCustomApp = viewModel::addCustomCloudApp,
                                onDeleteCustomApp = viewModel::deleteCustomCloudApp,
                                onLaunchInMiniDesktop = viewModel::launchCustomAppInMiniDesktop,
                                onPinAppToHomeScreen = { phone, app ->
                                    viewModel.pinToHomeScreen(
                                        context = context,
                                        phone = phone,
                                        openAsMiniDesktop = true,
                                        appId = VirtualAppId.BROWSER.id,
                                        appLabel = app.name,
                                        appUrl = app.url
                                    )
                                }
                            )

                            MainTab.ADMIN -> if (isAdmin) {
                                AdminControlScreen(
                                    adminEmail = adminEmail,
                                    appConfig = appConfig,
                                    deviceKeys = allDeviceKeys,
                                    onUpdateAppConfig = securityViewModel::updateAppConfig,
                                    onApproveKey = securityViewModel::approveKey,
                                    onRevokeKey = securityViewModel::revokeKey,
                                    onDeleteKey = securityViewModel::deleteKey,
                                    onSignOut = onSignOut
                                )
                            }
                        }
                    }
                }
            }
        }

        // Full-screen Virtual Phone Overlay
        AnimatedVisibility(
            visible = fullScreenPhone != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            fullScreenPhone?.let { phone ->
                FullVirtualPhoneScreen(
                    phone = phone,
                    customCloudApps = customApps,
                    installedAppsFlow = viewModel.observeInstalledApps(phone.id),
                    hostApps = hostApps,
                    memoryTelemetry = memoryTelemetry,
                    notesFlow = viewModel.observeNotes(phone.id),
                    otpMessagesFlow = viewModel.observeOtpMessages(phone.id),
                    onBackToFleet = viewModel::exitFullScreen,
                    onMinimizeToMiniDesktop = { viewModel.minimizeToMiniDesktop(phone.id) },
                    onFloatOutsideApp = { triggerFloatOutsideApp(phone.id) },
                    onCopyPhone = { copyTargetPhone = phone },
                    onToggleMirrorSync = { viewModel.toggleMirrorSync(phone) },
                    onPinToHomeScreen = { appId, label, url ->
                        viewModel.pinToHomeScreen(
                            context = context,
                            phone = phone,
                            openAsMiniDesktop = false,
                            appId = appId,
                            appLabel = label,
                            appUrl = url
                        )
                    },
                    onSelectApp = { app -> viewModel.launchVirtualApp(phone.id, app) },
                    onLaunchUrl = { url -> viewModel.launchUrlInPhone(phone.id, url) },
                    onBrowserUrlChanged = { url -> viewModel.updateBrowserUrlOnly(phone.id, url) },
                    onInstallPlayApp = { item -> viewModel.installPlayApp(phone.id, item) },
                    onUninstallPlayApp = { key -> viewModel.uninstallPlayApp(phone.id, key) },
                    onChangePerf = { perf -> viewModel.updatePerformanceMode(phone.id, perf) },
                    onTurboBoost = { viewModel.runTurboBoost(phone.name) },
                    onUpdateWallpaper = { key, uri -> viewModel.updateWallpaper(phone.id, key, uri) },
                    onAddNote = { title, body -> viewModel.addNote(phone.id, title, body) },
                    onDeleteNote = viewModel::deleteNote,
                    onChangeCountryAndRange = { c, r -> viewModel.updateCountryAndRange(phone.id, c, r) },
                    onRegenerateNumber = { viewModel.regenerateNumber(phone.id) },
                    onSendAccountOtp = { acct, svc -> viewModel.sendAccountOtp(phone.id, acct, svc) },
                    onVerifyAccountOtp = { otp -> viewModel.verifyAccountOtp(phone.id, otp) }
                )
            }
        }

        if (showCreateSheet) {
            CreateCloudPhonesSheet(
                totalFleetCount = phones.size,
                onDismiss = { showCreateSheet = false },
                onCreateBatch = viewModel::createBatch
            )
        }

        copyTargetPhone?.let { source ->
            CopyCloudPhoneDialog(
                sourcePhone = source,
                onDismiss = { copyTargetPhone = null },
                onConfirmCopy = { count, sync, openMini ->
                    viewModel.cloneCloudPhone(
                        sourcePhoneId = source.id,
                        copyCount = count,
                        enableMirrorSync = sync,
                        openInMiniDesktop = openMini
                    )
                }
            )
        }

        if (showOverlayPermissionDialog) {
            AlertDialog(
                onDismissRequest = {
                    showOverlayPermissionDialog = false
                    pendingOverlayPhoneId = null
                },
                containerColor = ObsidianSurface,
                title = { Text("Float Mini Phone Outside App") },
                text = {
                    Text(
                        "To use your Mini Desktop phone on top of your Home Screen and other apps, allow \"Display over other apps\", or use Picture-in-Picture mode.",
                        color = TextSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showOverlayPermissionDialog = false
                            val permIntent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                            overlayPermissionLauncher.launch(permIntent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = InfinixGreen)
                    ) {
                        Text("Allow Overlay", color = ObsidianBg)
                    }
                },
                dismissButton = {
                    Row {
                        OutlinedButton(
                            onClick = {
                                showOverlayPermissionDialog = false
                                pendingOverlayPhoneId = null
                                onEnterPipMode()
                            }
                        ) {
                            Text("Use PiP", color = CyberCyan)
                        }
                        TextButton(
                            onClick = {
                                showOverlayPermissionDialog = false
                                pendingOverlayPhoneId = null
                            }
                        ) {
                            Text("Cancel")
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun DeveloperDynamicBanner(
    onTelegramClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val progress = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 5000, easing = LinearEasing)
        )
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ObsidianSurface.copy(alpha = 0.96f),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.horizontalGradient(listOf(CyberCyan, InfinixGreen))
        ),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(20.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onTelegramClick)
            .testTag("developer_dynamic_banner")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        CyberCyan.copy(alpha = 0.25f),
                                        InfinixGreen.copy(alpha = 0.25f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Verified Developer",
                            tint = CyberCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "App Developed by Shakib",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Telegram",
                                tint = InfinixGreen,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Telegram: @shakib_Ahmed_007",
                                style = MaterialTheme.typography.labelMedium,
                                color = InfinixGreen
                            )
                        }
                    }
                }

                Surface(
                    color = ObsidianSurfaceVariant,
                    shape = CircleShape,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "${(progress.value * 5).toInt() + 1}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = CyberCyan,
                trackColor = ObsidianBg
            )
        }
    }
}

@Composable
private fun TabIcon(
    tab: MainTab,
    selected: Boolean,
    miniCount: Int,
    pendingKeysCount: Int = 0
) {
    when (tab) {
        MainTab.FLEET -> Icon(
            imageVector = if (selected) Icons.Filled.PhoneAndroid else Icons.Outlined.PhoneAndroid,
            contentDescription = stringResource(R.string.nav_fleet)
        )
        MainTab.MINI_DESKTOP -> BadgedBox(
            badge = {
                if (miniCount > 0) {
                    Badge(containerColor = EmeraldMint, contentColor = ObsidianBg) {
                        Text("$miniCount")
                    }
                }
            }
        ) {
            Icon(
                imageVector = if (selected) Icons.Filled.DesktopWindows else Icons.Outlined.DesktopWindows,
                contentDescription = stringResource(R.string.nav_mini_desktop)
            )
        }
        MainTab.CLOUD_APPS -> Icon(
            imageVector = if (selected) Icons.Filled.Apps else Icons.Outlined.Apps,
            contentDescription = stringResource(R.string.nav_apps)
        )
        MainTab.ADMIN -> BadgedBox(
            badge = {
                if (pendingKeysCount > 0) {
                    Badge(containerColor = SolarGold, contentColor = ObsidianBg) {
                        Text("$pendingKeysCount")
                    }
                }
            }
        ) {
            Icon(
                imageVector = if (selected) Icons.Filled.AdminPanelSettings else Icons.Outlined.AdminPanelSettings,
                contentDescription = stringResource(R.string.nav_admin)
            )
        }
    }
}

private fun tabAccentColor(tab: MainTab): Color = when (tab) {
    MainTab.FLEET -> SkyAzure
    MainTab.MINI_DESKTOP -> EmeraldMint
    MainTab.CLOUD_APPS -> NeonPink
    MainTab.ADMIN -> SolarGold
}

@Composable
private fun tabLabel(tab: MainTab): String = when (tab) {
    MainTab.FLEET -> stringResource(R.string.nav_fleet)
    MainTab.MINI_DESKTOP -> stringResource(R.string.nav_mini_desktop)
    MainTab.CLOUD_APPS -> stringResource(R.string.nav_apps)
    MainTab.ADMIN -> stringResource(R.string.nav_admin)
}
