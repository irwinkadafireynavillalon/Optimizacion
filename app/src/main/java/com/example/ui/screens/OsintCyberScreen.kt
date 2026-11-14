package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.OsintReportEntity
import com.example.ui.AegisViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun OsintCyberScreen(
    viewModel: AegisViewModel,
    modifier: Modifier = Modifier
) {
    val reports by viewModel.osintReports.collectAsStateWithLifecycle()
    val isScanning by viewModel.isOsintScanning.collectAsStateWithLifecycle()
    val metadataReport by viewModel.metadataScrubReport.collectAsStateWithLifecycle()
    val isScrubbing by viewModel.isScrubbingMetadata.collectAsStateWithLifecycle()
    val activeDns by viewModel.activeDnsProvider.collectAsStateWithLifecycle()

    var targetInput by rememberSaveable { mutableStateOf("cloudflare.com") }
    var useMapsGrounding by rememberSaveable { mutableStateOf(false) }

    val metadataPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.scrubAndObfuscateMetadata(uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .luxuryBackground()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Luxury Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "OSINT & CIBERINTELIGENCIA KDF",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldPure
                    )
                )
                Text(
                    text = "Sonda DoH: ${activeDns.name} (${activeDns.dotHostname}) • Auditor TLS",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElectricViolet
                )
            }
            SkeuomorphicIconContainer(icon = Icons.Default.Radar, size = 48.dp)
        }

        // Search & Configuration Card
        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = targetInput,
                onValueChange = { targetInput = it },
                label = { Text("OBJETIVO OSINT (DOMINIO, HOST O IP)", color = GoldPure) },
                placeholder = { Text(stringResource(id = R.string.osint_target_placeholder), color = SilverDark) },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.TravelExplore, contentDescription = null, tint = GoldPure)
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("osint_target_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPure,
                    unfocusedBorderColor = SilverLiquid.copy(alpha = 0.5f),
                    focusedTextColor = WhitePure,
                    unfocusedTextColor = AmethystLight
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val presets = listOf("cloudflare.com", "quad9.net", "torproject.org", "google.com", "wikipedia.org")
                presets.forEach { domain ->
                    AssistChip(
                        onClick = { targetInput = domain },
                        label = { Text(domain, color = AmethystLight, style = MaterialTheme.typography.labelSmall) },
                        border = translucentBimetallicBorder(1.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = useMapsGrounding,
                    onClick = { useMapsGrounding = !useMapsGrounding },
                    label = {
                        Text(
                            text = if (useMapsGrounding) "Geo-Intel Maps Activo" else "Incluir Google Maps Intel",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (useMapsGrounding) ObsidianBlack else AmethystLight
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = null,
                            tint = if (useMapsGrounding) ObsidianBlack else GoldPure,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPure,
                        containerColor = ObsidianBlack
                    ),
                    modifier = Modifier.testTag("osint_maps_toggle")
                )
            }

            BimetallicButton(
                text = if (isScanning) "ESCANEANDO CON ${activeDns.name.uppercase()}..." else "EJECUTAR ESCANEO OSINT FORENSE",
                onClick = {
                    viewModel.runComprehensiveOsintScan(targetInput, useMapsGrounding)
                },
                enabled = !isScanning && targetInput.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("run_osint_scan_button"),
                icon = Icons.Default.Dns
            )
        }

        // Reports and Forensic Tools Section
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("osint_reports_list"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Forensic Metadata Obfuscation Tool
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "OFUSCACIÓN Y LIMPIEZA FORENSE DE METADATOS (EXIF / GPS / pHash)",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldPure,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Elimina cabeceras EXIF, coordenadas GPS y aplica perturbación sub-píxel LSB contra rastreo por hash perceptual.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmethystLight
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BimetallicButton(
                            text = "ELEGIR FOTO",
                            onClick = {
                                metadataPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isScrubbing,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("scrub_pick_image_button"),
                            icon = Icons.Default.FilterFrames
                        )
                        BimetallicButton(
                            text = "PRUEBA RÁPIDA",
                            onClick = { viewModel.scrubAndObfuscateMetadata(null) },
                            enabled = !isScrubbing,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("scrub_sample_forensic_button"),
                            icon = Icons.Default.VerifiedUser
                        )
                    }

                    metadataReport?.let { rep ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = ObsidianBlack.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(10.dp),
                            border = translucentBimetallicBorder(1.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Archivo Procesado: ${rep.fileName} (${rep.originalSizeBytes}B → ${rep.scrubbedSizeBytes}B)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GoldPure,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "SHA-256 Original: ${rep.originalSha256.take(28)}...",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                    color = SilverLiquid
                                )
                                Text(
                                    text = "SHA-256 Ofuscado: ${rep.scrubbedSha256.take(28)}...",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                    color = CyberEmerald
                                )
                                rep.obfuscationActions.forEach { act ->
                                    Text(
                                        text = "✅ $act",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AmethystLight
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "DOSSIERS DE INTELIGENCIA FORENSE (${reports.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldPure,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            items(reports, key = { it.id }) { report ->
                OsintReportLuxuryCard(report) {
                    viewModel.deleteOsintReport(report.id)
                }
            }
        }
    }
}

@Composable
fun OsintReportLuxuryCard(
    report: OsintReportEntity,
    onDelete: () -> Unit
) {
    LuxuryCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = DarkPurpleSurface,
                    shape = RoundedCornerShape(8.dp),
                    border = translucentBimetallicBorder(1.dp)
                ) {
                    Text(
                        text = "GRADO ${report.securityGrade}",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldPure,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Column {
                    Text(
                        text = report.target.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldPure,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = report.scanCategory,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricViolet
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar reporte OSINT", tint = CyberCoral)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Raw DoH & TLS Telemetry Block
        Surface(
            color = ObsidianBlack.copy(alpha = 0.88f),
            shape = RoundedCornerShape(10.dp),
            border = translucentBimetallicBorder(1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = report.rawTelemetry,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                ),
                color = SilverBright,
                modifier = Modifier.padding(10.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Surface(
            color = DarkPurpleSurface.copy(alpha = 0.65f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
            border = translucentBimetallicBorder(1.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "ANÁLISIS FORENSE IA & POSTURA DE SEGURIDAD:",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldPure,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = report.aiAnalysis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AmethystLight
                )
            }
        }
    }
}
