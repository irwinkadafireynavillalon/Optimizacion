package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.network.PrivateDnsCatalog
import com.example.ui.AegisViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.ShareChannel

@Composable
fun AntiTrackingShieldScreen(
    viewModel: AegisViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snapshot by viewModel.networkSnapshot.collectAsStateWithLifecycle()
    val cloakingEnabled by viewModel.cloakingEnabled.collectAsStateWithLifecycle()
    val activeProvider by viewModel.activeDnsProvider.collectAsStateWithLifecycle()
    val blockTrackers by viewModel.dnsBlockTrackers.collectAsStateWithLifecycle()
    val enforceDnssec by viewModel.dnsEnforceDnssec.collectAsStateWithLifecycle()
    val dnsProbeResult by viewModel.dnsProbeResult.collectAsStateWithLifecycle()
    val isDnsProbing by viewModel.isDnsProbing.collectAsStateWithLifecycle()
    val sanitizedResult by viewModel.sanitizedUrlOutput.collectAsStateWithLifecycle()

    var customDnsInput by rememberSaveable { mutableStateOf("") }
    var dnsTestDomain by rememberSaveable { mutableStateOf("cloudflare.com") }
    var rawTrackingUrl by rememberSaveable {
        mutableStateOf("https://example.com/news?id=42&utm_source=tracker&fbclid=IwAR99281&gclid=Cj0KCQ")
    }
    var copiedNotice by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .luxuryBackground()
            .padding(horizontal = 16.dp)
            .testTag("shield_screen_list"),
        contentPadding = PaddingValues(vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Luxury Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ESCUDO ANTIRASTREO & DNS PRIVADO",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = GoldPure
                        )
                    )
                    Text(
                        text = "Cloudflare • Quad9 • DoH/DoT • Ocultamiento IP/MAC",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricViolet
                    )
                }
                IconButton(
                    onClick = { viewModel.refreshNetworkAudit() },
                    modifier = Modifier.testTag("refresh_shield_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Actualizar auditoría de red",
                        tint = GoldPure
                    )
                }
                SkeuomorphicIconContainer(icon = Icons.Default.Shield, size = 48.dp)
            }
        }

        // 1. Master Cloaking & Score Card
        item {
            val score = snapshot?.privacyScore ?: 90
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ÍNDICE DE BLINDAJE KDF: $score%",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldPure,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (cloakingEnabled) {
                                "Sigilo Activo • DNS ${activeProvider.name} (${activeProvider.dotHostname})"
                            } else {
                                "Modo Diagnóstico Directo"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = AmethystLight
                        )
                    }
                    Switch(
                        checked = cloakingEnabled,
                        onCheckedChange = { viewModel.toggleCloaking(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBlack,
                            checkedTrackColor = GoldPure,
                            uncheckedThumbColor = SilverBright,
                            uncheckedTrackColor = OnyxSurfaceVariant
                        ),
                        modifier = Modifier.testTag("cloaking_switch")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { score / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = GoldPure,
                    trackColor = OnyxSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MAC Efímera: ${snapshot?.virtualSessionMac ?: "02:AA:7F:C4:19:08"}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = SilverBright
                    )
                    TextButton(
                        onClick = { viewModel.rotateEphemeralNetworkIdentity() },
                        modifier = Modifier.testTag("rotate_identity_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Autorenew,
                            contentDescription = null,
                            tint = GoldPure,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Rotar MAC/IP", color = GoldPure, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Private DNS Configuration Suite (Cloudflare, Quad9, Google, AdGuard, Mullvad + Custom)
        item {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Dns,
                        contentDescription = null,
                        tint = GoldPure
                    )
                    Column {
                        Text(
                            text = "CONFIGURACIÓN DE DNS PRIVADO (DoH / DoT)",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldPure,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Elige proveedores seguros como Cloudflare o Quad9 para cifrar consultas y bloquear rastreadores",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmethystLight
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Provider Cards Grid / Scroll
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrivateDnsCatalog.allPresets.forEach { provider ->
                        val isSelected = activeProvider.id == provider.id
                        Surface(
                            color = if (isSelected) DarkPurpleSurface.copy(alpha = 0.9f) else ObsidianBlack.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(14.dp),
                            border = translucentBimetallicBorder(if (isSelected) 2.dp else 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectDohProvider(provider.id) }
                                .testTag("dns_provider_${provider.id.lowercase()}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { viewModel.selectDohProvider(provider.id) },
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = GoldPure,
                                                unselectedColor = SilverLiquid
                                            )
                                        )
                                        Column {
                                            Text(
                                                text = provider.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (isSelected) GoldPure else SilverBright,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                text = "Host DoT: ${provider.dotHostname} • IP: ${provider.primaryIps}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                                color = ElectricViolet
                                            )
                                        }
                                    }
                                    Surface(
                                        color = if (isSelected) GoldPure.copy(alpha = 0.2f) else OnyxSurfaceVariant,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = provider.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) GoldLight else SilverLiquid,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = provider.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AmethystLight
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Custom Private DNS Endpoint Input
                OutlinedTextField(
                    value = customDnsInput,
                    onValueChange = { customDnsInput = it },
                    label = { Text("Servidor DNS Privado Personalizado (DoT o URL DoH)", color = GoldPure) },
                    placeholder = { Text("Ej: 1dot1dot1dot1.cloudflare-dns.com o dns.quad9.net", color = SilverDark) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_dns_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPure,
                        unfocusedBorderColor = SilverLiquid.copy(alpha = 0.5f),
                        focusedTextColor = WhitePure,
                        unfocusedTextColor = AmethystLight
                    ),
                    trailingIcon = {
                        if (customDnsInput.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    viewModel.updateCustomDnsEndpoint(customDnsInput)
                                },
                                modifier = Modifier.testTag("apply_custom_dns_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Aplicar DNS personalizado",
                                    tint = GoldPure
                                )
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // DNS Hardening Toggles (Tracker Blocking & DNSSEC)
                Surface(
                    color = ObsidianBlack.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    border = translucentBimetallicBorder(1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bloqueo de Rastreadores y Telemetría DNS",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GoldPure,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Filtra dominios de espionaje, trackers publicitarios y servidores C2.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AmethystLight
                                )
                            }
                            Switch(
                                checked = blockTrackers,
                                onCheckedChange = { viewModel.toggleDnsBlockTrackers(it) },
                                modifier = Modifier.testTag("dns_block_trackers_switch")
                            )
                        }

                        HorizontalDivider(color = SilverLiquid.copy(alpha = 0.15f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Validación Criptográfica DNSSEC",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GoldPure,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Verifica firmas digitales en cada respuesta DNS contra ataques Man-in-the-Middle.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AmethystLight
                                )
                            }
                            Switch(
                                checked = enforceDnssec,
                                onCheckedChange = { viewModel.toggleDnsEnforceDnssec(it) },
                                modifier = Modifier.testTag("dns_enforce_dnssec_switch")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Copy DoT Hostname & Open System Network Settings + Live DNS Benchmark
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(
                                ClipData.newPlainText("DNS Privado DoT", activeProvider.dotHostname)
                            )
                            copiedNotice = "Host DoT copiado: ${activeProvider.dotHostname}"
                        },
                        border = translucentBimetallicBorder(1.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copy_dot_hostname_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = GoldPure, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copiar Host DoT", color = AmethystLight, style = MaterialTheme.typography.labelSmall)
                    }

                    OutlinedButton(
                        onClick = {
                            try {
                                val intent = Intent(Settings.ACTION_WIRELESS_SETTINGS).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                copiedNotice = "Usa '${activeProvider.dotHostname}' en Ajustes > Red > DNS Privado"
                            }
                        },
                        border = translucentBimetallicBorder(1.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_system_dns_settings_button")
                    ) {
                        Icon(Icons.Default.SettingsEthernet, contentDescription = null, tint = GoldPure, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ajustes Android", color = AmethystLight, style = MaterialTheme.typography.labelSmall)
                    }
                }

                copiedNotice?.let { msg ->
                    Text(
                        text = "✨ $msg",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldLight
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                BimetallicButton(
                    text = if (isDnsProbing) "VERIFICANDO TÚNEL DNS..." else "PROBAR LATENCIA Y RESOLUCIÓN DNS",
                    onClick = { viewModel.runPrivateDnsProbe(dnsTestDomain) },
                    enabled = !isDnsProbing,
                    icon = Icons.Default.Speed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("probe_dns_button")
                )

                dnsProbeResult?.let { probe ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = ObsidianBlack.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(12.dp),
                        border = translucentBimetallicBorder(1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dns_probe_result_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "✅ SONDA DNS PRIVADO: ${probe.providerName.uppercase()}",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldPure,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = probe.statusSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = AmethystLight
                            )
                            Text(
                                text = "Host DoT: ${probe.dotHostname} • Latencia: ${probe.latencyMs} ms",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = SilverBright
                            )
                            Text(
                                text = "IPs Resueltas (${probe.testedDomain}): ${probe.resolvedIps.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = CyberEmerald
                            )
                        }
                    }
                }
            }
        }

        // 3. Real-Time IP / MAC / DNS / VPN Telemetry Grid
        item {
            snapshot?.let { net ->
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "TELEMETRÍA DE RED E IDENTIDAD",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldPure,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    TelemetryRow("Transporte Activo", net.transportType)
                    TelemetryRow(
                        "Túnel VPN del Sistema",
                        if (net.isVpnActive) "ACTIVO (IP Encapsulada)" else "Relay DoH (${net.activeProvider.name})"
                    )
                    TelemetryRow("IP de Sesión Visible", net.maskedSessionIp)
                    TelemetryRow("Protección Hardware MAC", net.macProtectionStatus)
                    TelemetryRow("Identificador MAC Efímero", net.virtualSessionMac)
                    TelemetryRow("Host DNS Privado (DoT)", net.activeProvider.dotHostname)
                    TelemetryRow("Servidores DNS Primarios", net.activeProvider.primaryIps)
                    TelemetryRow("Endpoint DoH Cifrado", net.dohResolverEndpoint)

                    Spacer(modifier = Modifier.height(8.dp))
                    net.recommendations.forEach { rec ->
                        Text(
                            text = "• $rec",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmethystLight
                        )
                    }
                }
            }
        }

        // 4. Anti-Tracking URL Sanitizer
        item {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LinkOff, contentDescription = null, tint = GoldPure)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DESINFECTANTE DE ENLACES ANTIRASTREO",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldPure,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(
                    text = "Elimina tokens publicitarios y huellas de seguimiento (utm_*, fbclid, gclid, msclkid, igshid, _ga).",
                    style = MaterialTheme.typography.bodySmall,
                    color = AmethystLight
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = rawTrackingUrl,
                    onValueChange = { rawTrackingUrl = it },
                    label = { Text("URL CON RASTREADORES", color = GoldPure) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sanitize_url_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPure,
                        unfocusedBorderColor = SilverLiquid.copy(alpha = 0.5f),
                        focusedTextColor = WhitePure,
                        unfocusedTextColor = AmethystLight
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                BimetallicButton(
                    text = "LIMPIAR RASTREADORES DEL ENLACE",
                    onClick = { viewModel.sanitizeUrl(rawTrackingUrl) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sanitize_url_button"),
                    icon = Icons.Default.CleaningServices
                )

                sanitizedResult?.let { (clean, removedList) ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = ObsidianBlack.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                        border = translucentBimetallicBorder(1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "URL Limpia: $clean",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = GoldLight
                            )
                            Text(
                                text = if (removedList.isEmpty()) {
                                    "Sin parámetros de rastreo detectados."
                                } else {
                                    "Rastreadores bloqueados (${removedList.size}): ${removedList.joinToString(", ")}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = AmethystLight
                            )
                        }
                    }
                }
            }
        }

        // 5. Share App & APK Channels
        item {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "COMPARTIR TOWERS KDF (APK / ENLACE DIRECTO)",
                    style = MaterialTheme.typography.titleSmall,
                    color = GoldPure,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Transfiere el instalador APK o comparte por WhatsApp, Bluetooth, Wi-Fi Direct, Correo o SMS.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AmethystLight
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = { viewModel.shareAppVia(ShareChannel.WHATSAPP) },
                        label = { Text("WhatsApp", color = AmethystLight) },
                        border = translucentBimetallicBorder(1.dp)
                    )
                    AssistChip(
                        onClick = { viewModel.shareAppVia(ShareChannel.BLUETOOTH_APK) },
                        label = { Text("Bluetooth APK", color = AmethystLight) },
                        border = translucentBimetallicBorder(1.dp)
                    )
                    AssistChip(
                        onClick = { viewModel.shareAppVia(ShareChannel.WIFI_DIRECT_APK) },
                        label = { Text("Wi-Fi Direct", color = AmethystLight) },
                        border = translucentBimetallicBorder(1.dp)
                    )
                    AssistChip(
                        onClick = { viewModel.shareAppVia(ShareChannel.EMAIL) },
                        label = { Text("Correo", color = AmethystLight) },
                        border = translucentBimetallicBorder(1.dp)
                    )
                    AssistChip(
                        onClick = { viewModel.shareAppVia(ShareChannel.SMS) },
                        label = { Text("SMS", color = AmethystLight) },
                        border = translucentBimetallicBorder(1.dp)
                    )
                }
            }
        }

        // 6. Zero-Trace Vault Purge
        item {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VpnLock, contentDescription = null, tint = CyberCoral)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PROTOCOLO ZERO-TRACE (PURGA TOTAL)",
                        style = MaterialTheme.typography.titleSmall,
                        color = CyberCoral,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(
                    text = "Elimina instantáneamente dossiers OSINT, caché multimedia y regenera tu identidad MAC efímera.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AmethystLight
                )
                Spacer(modifier = Modifier.height(10.dp))
                BimetallicButton(
                    text = "PURGAR BÓVEDA Y REGENERAR IDENTIDAD",
                    onClick = { viewModel.wipeZeroTraceVault() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wipe_zero_trace_button"),
                    icon = Icons.Default.DeleteForever
                )
            }
        }
    }
}

@Composable
private fun TelemetryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = AmethystLight,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            color = GoldLight,
            modifier = Modifier.weight(0.55f)
        )
    }
}
