package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.network.PrivateDnsCatalog
import com.example.ui.AegisViewModel
import com.example.ui.components.translucentBimetallicBorder
import com.example.ui.theme.*

@Composable
fun SettingsDialog(
    viewModel: AegisViewModel,
    onOpenThemeStudio: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val isPremium by viewModel.isPremium.collectAsStateWithLifecycle()
    val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()
    val activeDns by viewModel.activeDnsProvider.collectAsStateWithLifecycle()
    val blockTrackers by viewModel.dnsBlockTrackers.collectAsStateWithLifecycle()
    val enforceDnssec by viewModel.dnsEnforceDnssec.collectAsStateWithLifecycle()
    val cloakingEnabled by viewModel.cloakingEnabled.collectAsStateWithLifecycle()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OnyxSurface,
        iconContentColor = GoldPure,
        titleContentColor = GoldPure,
        textContentColor = AmethystLight,
        icon = {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                tint = GoldPure
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "CENTRO DE AJUSTES Y CONTROL",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldPure,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Suscripción KDF • DNS Privado • Blindaje",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricViolet
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Premium Unlock Section
                Surface(
                    color = DarkPurpleSurface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(14.dp),
                    border = translucentBimetallicBorder(1.5.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = if (isPremium) GoldPure else SilverLiquid,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPremium) "MODO PREMIUM ACTIVO" else "DESBLOQUEAR MODO PREMIUM",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldPure,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (isPremium) {
                                    "Acceso total a temas exclusivos (Bimetálico Real Perla) y sondas avanzadas."
                                } else {
                                    "Activa Premium para desbloquear el tema Bimetálico Real Perla y funciones élite."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = AmethystLight
                            )
                        }
                        Switch(
                            checked = isPremium,
                            onCheckedChange = { viewModel.setPremiumStatus(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBlack,
                                checkedTrackColor = GoldPure,
                                uncheckedThumbColor = SilverBright,
                                uncheckedTrackColor = OnyxSurfaceVariant
                            ),
                            modifier = Modifier.testTag("settings_premium_switch")
                        )
                    }
                }

                // 2. Theme Studio Quick Access
                Surface(
                    color = OnyxSurfaceVariant.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(14.dp),
                    border = translucentBimetallicBorder(1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenThemeStudio() }
                        .testTag("open_theme_studio_from_settings")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ESTUDIO DE TEMAS LAUNCH KDF",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldPure,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Activo: ${selectedTheme.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmethystLight
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Abrir Estudio de Temas",
                            tint = ElectricViolet
                        )
                    }
                }

                // 3. Private DNS Configuration in Control Center
                Surface(
                    color = OnyxSurfaceVariant.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(14.dp),
                    border = translucentBimetallicBorder(1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Dns,
                                contentDescription = null,
                                tint = GoldPure,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PROVEEDOR DNS PRIVADO (DoH / DoT)",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldPure,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Host activo: ${activeDns.dotHostname} (${activeDns.primaryIps})",
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverBright
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PrivateDnsCatalog.allPresets.forEach { preset ->
                                val selected = activeDns.id == preset.id
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.selectDohProvider(preset.id) },
                                    label = {
                                        Text(
                                            text = preset.name,
                                            color = if (selected) ObsidianBlack else AmethystLight
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldPure,
                                        containerColor = ObsidianBlack
                                    )
                                )
                            }
                        }

                        HorizontalDivider(color = SilverLiquid.copy(alpha = 0.2f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Bloquear Rastreadores DNS",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmethystLight
                            )
                            Switch(
                                checked = blockTrackers,
                                onCheckedChange = { viewModel.toggleDnsBlockTrackers(it) }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Forzar Firma Criptográfica DNSSEC",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmethystLight
                            )
                            Switch(
                                checked = enforceDnssec,
                                onCheckedChange = { viewModel.toggleDnsEnforceDnssec(it) }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Ocultamiento IP / MAC Efímera",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmethystLight
                            )
                            Switch(
                                checked = cloakingEnabled,
                                onCheckedChange = { viewModel.toggleCloaking(it) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("CERRAR", color = GoldPure, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun ThemeStudioDialog(
    viewModel: AegisViewModel,
    onOpenSettingsToUnlock: () -> Unit,
    onDismiss: () -> Unit
) {
    val isPremium by viewModel.isPremium.collectAsStateWithLifecycle()
    val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OnyxSurface,
        icon = {
            Icon(
                imageVector = Icons.Default.Palette,
                contentDescription = null,
                tint = GoldPure
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "ESTUDIO DE TEMAS • LAUNCH KDF",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldPure,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Oro con Plata • Plata con Oro • Negro • Morado • Blanco",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricViolet
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KdfThemeId.entries.forEach { themeOption ->
                    val isLocked = themeOption.isPremium && !isPremium
                    val isSelected = selectedTheme == themeOption

                    Surface(
                        color = if (isSelected) DarkPurpleSurface else ObsidianBlack.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(14.dp),
                        border = translucentBimetallicBorder(if (isSelected) 2.dp else 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isLocked) {
                                    onOpenSettingsToUnlock()
                                } else {
                                    viewModel.selectKdfTheme(themeOption)
                                }
                            }
                            .testTag("theme_option_${themeOption.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Swatch Preview (Gold + Silver + Purple + Black/White)
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        brush = Brush.sweepGradient(
                                            colors = listOf(
                                                GoldPure,
                                                SilverBright,
                                                RoyalPurple,
                                                if (themeOption == KdfThemeId.BIMETALLIC_REAL_PEARL) WhitePure else ObsidianBlack,
                                                GoldPure
                                            )
                                        )
                                    )
                                    .border(1.dp, GoldPure, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLocked) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Tema Premium Bloqueado",
                                        tint = ObsidianBlack,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Tema Activo",
                                        tint = ObsidianBlack,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = themeOption.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldPure,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (themeOption.isPremium) {
                                        Surface(
                                            color = GoldPure.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = if (isLocked) "🔒 PREMIUM" else "👑 PREMIUM",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldLight,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = themeOption.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AmethystLight
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("LISTO", color = GoldPure, fontWeight = FontWeight.Bold)
            }
        }
    )
}
