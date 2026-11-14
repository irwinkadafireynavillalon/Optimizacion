package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AegisTab
import com.example.ui.AegisViewModel
import com.example.ui.components.translucentBimetallicBorder
import com.example.ui.screens.*
import com.example.ui.theme.*

data class NavDestination(
    val tab: AegisTab,
    val labelRes: Int,
    val icon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AegisViewModel = viewModel()
            val isPremium by viewModel.isPremium.collectAsStateWithLifecycle()
            val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()
            MyApplicationTheme(
                isPremium = isPremium,
                selectedTheme = selectedTheme
            ) {
                AegisCyberApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun AegisCyberApp(
    viewModel: AegisViewModel = viewModel()
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val activeDns by viewModel.activeDnsProvider.collectAsStateWithLifecycle()
    val isPremium by viewModel.isPremium.collectAsStateWithLifecycle()

    var showPrototypeSecurityBanner by rememberSaveable { mutableStateOf(true) }
    var showShareDialog by rememberSaveable { mutableStateOf(false) }
    var showSettingsDialog by rememberSaveable { mutableStateOf(false) }
    var showThemeStudioDialog by rememberSaveable { mutableStateOf(false) }

    val destinations = listOf(
        NavDestination(AegisTab.OSINT, R.string.nav_osint, Icons.Default.Radar, "nav_tab_osint"),
        NavDestination(AegisTab.SHIELD, R.string.nav_shield, Icons.Default.Shield, "nav_tab_shield"),
        NavDestination(AegisTab.VIDEOCALL, R.string.nav_videocall, Icons.Default.Videocam, "nav_tab_videocall"),
        NavDestination(AegisTab.STUDIO, R.string.nav_studio, Icons.Default.AutoAwesome, "nav_tab_studio")
    )

    if (showShareDialog) {
        ShareAppDialog(
            onDismiss = { showShareDialog = false },
            onChannelSelected = { channel ->
                viewModel.shareAppVia(channel)
            }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            viewModel = viewModel,
            onOpenThemeStudio = {
                showSettingsDialog = false
                showThemeStudioDialog = true
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showThemeStudioDialog) {
        ThemeStudioDialog(
            viewModel = viewModel,
            onOpenSettingsToUnlock = {
                showThemeStudioDialog = false
                showSettingsDialog = true
            },
            onDismiss = { showThemeStudioDialog = false }
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isExpandedScreen = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!isExpandedScreen) {
                    // Translucent Gold + Silver + Black + Purple Navigation Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        ObsidianBlack.copy(alpha = 0.88f),
                                        DarkPurpleSurface.copy(alpha = 0.85f),
                                        ObsidianBlack.copy(alpha = 0.88f)
                                    )
                                )
                            )
                            .border(
                                border = translucentBimetallicBorder(1.5.dp),
                                shape = RoundedCornerShape(22.dp)
                            )
                    ) {
                        NavigationBar(
                            containerColor = Color.Transparent,
                            tonalElevation = 0.dp
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = dest.icon,
                                            contentDescription = stringResource(id = dest.labelRes),
                                            tint = if (selected) GoldPure else SilverBright
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(id = dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                            color = if (selected) GoldPure else AmethystLight
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = GoldPure,
                                        selectedTextColor = GoldPure,
                                        indicatorColor = DeepViolet.copy(alpha = 0.65f),
                                        unselectedIconColor = SilverBright,
                                        unselectedTextColor = AmethystLight
                                    ),
                                    modifier = Modifier.testTag(dest.tag)
                                )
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
                if (isExpandedScreen) {
                    NavigationRail(
                        containerColor = ObsidianBlack.copy(alpha = 0.90f),
                        modifier = Modifier
                            .fillMaxHeight()
                            .border(translucentBimetallicBorder(1.dp))
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = stringResource(id = dest.labelRes),
                                        tint = if (selected) GoldPure else SilverBright
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(id = dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (selected) GoldPure else AmethystLight
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = GoldPure,
                                    selectedTextColor = GoldPure,
                                    indicatorColor = DeepViolet.copy(alpha = 0.65f),
                                    unselectedIconColor = SilverBright,
                                    unselectedTextColor = AmethystLight
                                ),
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    // Top Quick Bar with Translucent Bimetallic Border, DNS Badge, Theme Studio, Settings & Share
                    Surface(
                        color = ObsidianBlack.copy(alpha = 0.88f),
                        border = translucentBimetallicBorder(1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            ObsidianBlack.copy(alpha = 0.92f),
                                            DarkPurpleSurface.copy(alpha = 0.82f),
                                            ObsidianBlack.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.selectTab(AegisTab.SHIELD) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isPremium) "👑 TOWERS KDF • PREMIUM" else "⚜️ TOWERS KDF • LAUNCH",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = GoldPure,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = "DNS Privado: ${activeDns.name} (${activeDns.dotHostname})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmethystLight
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { showThemeStudioDialog = true },
                                    modifier = Modifier.testTag("open_theme_studio_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = "Estudio de Temas Launch KDF",
                                        tint = ElectricViolet
                                    )
                                }
                                IconButton(
                                    onClick = { showSettingsDialog = true },
                                    modifier = Modifier.testTag("open_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Centro de Ajustes y Control",
                                        tint = GoldPure
                                    )
                                }
                                IconButton(
                                    onClick = { showShareDialog = true },
                                    modifier = Modifier.testTag("open_share_dialog_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Compartir aplicación",
                                        tint = SilverBright
                                    )
                                }
                            }
                        }
                    }

                    // Prototype API Key Security Notice
                    AnimatedVisibility(visible = showPrototypeSecurityBanner) {
                        Surface(
                            color = DarkPurpleSurface.copy(alpha = 0.75f),
                            border = translucentBimetallicBorder(1.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(id = R.string.security_prototype_notice),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmethystLight,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { showPrototypeSecurityBanner = false },
                                    modifier = Modifier.testTag("dismiss_security_notice")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Cerrar aviso",
                                        tint = GoldPure
                                    )
                                }
                            }
                        }
                    }

                    // Transient Status Banner
                    AnimatedVisibility(visible = statusBanner != null) {
                        statusBanner?.let { bannerText ->
                            Surface(
                                color = DarkPurpleSurface,
                                border = translucentBimetallicBorder(1.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = bannerText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldLight,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { viewModel.dismissBanner() }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Cerrar notificación",
                                            tint = SilverBright
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Active Screen Content
                    Box(modifier = Modifier.weight(1f)) {
                        when (currentTab) {
                            AegisTab.VIDEOCALL -> LiveVideoCallScreen(viewModel = viewModel)
                            AegisTab.OSINT -> OsintCyberScreen(viewModel = viewModel)
                            AegisTab.SHIELD -> AntiTrackingShieldScreen(viewModel = viewModel)
                            AegisTab.STUDIO -> MultimodalStudioScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}
