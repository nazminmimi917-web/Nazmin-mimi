package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DownloadState
import com.example.ui.components.InstallPermissionDialog
import com.example.ui.components.UpdateDialog
import com.example.ui.screens.AboutSecurityScreen
import com.example.ui.screens.DownloadScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.ElectricGold
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AMPowerViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: AMPowerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AMPowerApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun AMPowerApp(viewModel: AMPowerViewModel) {
    val releaseInfo by viewModel.releaseInfo.collectAsStateWithLifecycle()
    val downloadState by viewModel.downloadState.collectAsStateWithLifecycle()
    val showUpdateDialog by viewModel.showUpdateDialog.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedAsset by viewModel.selectedAsset.collectAsStateWithLifecycle()
    val assetsList by viewModel.assetsList.collectAsStateWithLifecycle()
    val candleList by viewModel.candleList.collectAsStateWithLifecycle()
    val scanResult by viewModel.scanResult.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val installPermissionPrompt by viewModel.installPermissionPrompt.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.statusSnackbar.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val chartConfig by viewModel.chartConfig.collectAsStateWithLifecycle()
    val paperBalance by viewModel.paperBalance.collectAsStateWithLifecycle()
    val paperPositions by viewModel.paperPositions.collectAsStateWithLifecycle()
    val isLiveTicking by viewModel.isLiveTicking.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .border(1.dp, DarkCardBorder, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                containerColor = DarkSurface,
                tonalElevation = 8.dp
            ) {
                // Tab 0: Home
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 0) Icons.Filled.ShowChart else Icons.Outlined.ShowChart,
                            contentDescription = "Home"
                        )
                    },
                    label = { Text("Home", fontSize = 11.sp, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF00363D),
                        selectedTextColor = NeonCyan,
                        indicatorColor = NeonCyan,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_home")
                )

                // Tab 1: Install & Download
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (downloadState is DownloadState.DownloadComplete) {
                                    Badge(containerColor = ElectricGold) {
                                        Text("✓", fontSize = 9.sp, color = Color(0xFF432C00), fontWeight = FontWeight.Bold)
                                    }
                                } else if (releaseInfo.isUpdateAvailable) {
                                    Badge(containerColor = NeonCyan) {
                                        Text("NEW", fontSize = 8.sp, color = Color(0xFF00363D), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (selectedTab == 1) Icons.Filled.InstallMobile else Icons.Outlined.Download,
                                contentDescription = "Install App"
                            )
                        }
                    },
                    label = { Text("Install APK", fontSize = 11.sp, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF00363D),
                        selectedTextColor = NeonCyan,
                        indicatorColor = NeonCyan,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_install")
                )

                // Tab 2: AI Scanner
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 2) Icons.Filled.ViewAgenda else Icons.Outlined.ViewAgenda,
                            contentDescription = "AI Scanner"
                        )
                    },
                    label = { Text("Signals", fontSize = 11.sp, fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF00363D),
                        selectedTextColor = NeonCyan,
                        indicatorColor = NeonCyan,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_scanner")
                )

                // Tab 3: Security & About
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { viewModel.selectTab(3) },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 3) Icons.Filled.Security else Icons.Outlined.Security,
                            contentDescription = "Security"
                        )
                    },
                    label = { Text("Security", fontSize = 11.sp, fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF00363D),
                        selectedTextColor = NeonCyan,
                        indicatorColor = NeonCyan,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_security")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(
                    releaseInfo = releaseInfo,
                    downloadState = downloadState,
                    selectedAsset = selectedAsset,
                    assetsList = assetsList,
                    candles = candleList,
                    scanResult = scanResult,
                    isScanning = isScanning,
                    selectedCategory = selectedCategory,
                    chartConfig = chartConfig,
                    paperBalance = paperBalance,
                    paperPositions = paperPositions,
                    isLiveTicking = isLiveTicking,
                    onCategorySelected = { viewModel.selectCategory(it) },
                    onTimeframeSelected = { viewModel.setTimeframe(it) },
                    onToggleIndicator = { viewModel.toggleIndicator(it) },
                    onToggleLiveTicks = { viewModel.toggleLiveTicks() },
                    onAssetSelected = { viewModel.selectAsset(it) },
                    onBuyOrder = { viewModel.executePaperOrder(isLong = true) },
                    onSellOrder = { viewModel.executePaperOrder(isLong = false) },
                    onClosePosition = { viewModel.closePaperPosition(it) },
                    onRunScan = { viewModel.runAiScanner() },
                    onNavigateToDownload = { viewModel.selectTab(1) }
                )

                1 -> DownloadScreen(
                    releaseInfo = releaseInfo,
                    downloadState = downloadState,
                    onStartDownload = { viewModel.startDownload() },
                    onInstallNow = { viewModel.installDownloadedApk() },
                    onCancelDownload = { viewModel.cancelDownload() },
                    onShareApk = { viewModel.shareApk() },
                    onOpenBrowserSource = { viewModel.openBrowserSource() }
                )

                2 -> ScannerScreen(
                    assets = assetsList,
                    selectedAsset = selectedAsset,
                    scanResult = scanResult,
                    isScanning = isScanning,
                    onSelectAsset = {
                        viewModel.selectAsset(it)
                        viewModel.selectTab(0)
                    },
                    onRunScan = { viewModel.runAiScanner() },
                    onInstallAppClick = { viewModel.selectTab(1) }
                )

                3 -> AboutSecurityScreen(
                    releaseInfo = releaseInfo,
                    onCheckUpdate = { viewModel.triggerCheckUpdateManually() },
                    onNavigateToDownload = { viewModel.selectTab(1) }
                )
            }

            // Update Dialog: "New Version Available" with "Update Now" and "Later"
            if (showUpdateDialog) {
                UpdateDialog(
                    releaseInfo = releaseInfo,
                    onUpdateNow = {
                        viewModel.startDownload()
                    },
                    onLater = {
                        viewModel.dismissUpdateDialog()
                    }
                )
            }

            // Android Security Install Permission Dialog
            if (installPermissionPrompt) {
                InstallPermissionDialog(
                    onOpenSettings = {
                        viewModel.grantInstallPermission()
                    },
                    onDismiss = {
                        viewModel.dismissInstallPermissionDialog()
                    }
                )
            }
        }
    }
}
