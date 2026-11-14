package com.example.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.StudioMediaEntity
import com.example.data.remote.GeminiModels
import com.example.ui.AegisViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

enum class StudioTaskType {
    IMAGE_PRO,
    IMAGE_FLASH_EDIT,
    VEO_VIDEO
}

@Composable
fun MultimodalStudioScreen(
    viewModel: AegisViewModel,
    modifier: Modifier = Modifier
) {
    val studioItems by viewModel.studioMediaItems.collectAsStateWithLifecycle()
    val studioAttachment by viewModel.studioAttachment.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isStudioGenerating.collectAsStateWithLifecycle()

    var taskType by rememberSaveable { mutableStateOf(StudioTaskType.IMAGE_PRO) }
    var prompt by rememberSaveable {
        mutableStateOf("Un centro de mando cibernético holográfico en oro, plata, negro obsidiana y destellos morado real")
    }

    val imageAspectRatios = listOf("1:1", "2:3", "3:2", "3:4", "4:3", "9:16", "16:9", "21:9")
    val videoAspectRatios = listOf("16:9", "9:16")
    val imageSizes = listOf("1K", "2K", "4K")

    var selectedAspectRatio by rememberSaveable { mutableStateOf("16:9") }
    var selectedImageSize by rememberSaveable { mutableStateOf("1K") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.attachMediaToStudio(uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .luxuryBackground()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ESTUDIO MULTIMODAL KDF & VEO 3.1",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldPure
                    )
                )
                Text(
                    text = "Generación Imagen Pro 4K • Edición Flash • Video Veo",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElectricViolet
                )
            }
            SkeuomorphicIconContainer(icon = Icons.Default.AutoAwesome, size = 48.dp)
        }

        // Studio Mode Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = taskType == StudioTaskType.IMAGE_PRO,
                onClick = { taskType = StudioTaskType.IMAGE_PRO },
                label = {
                    Text(
                        "Imagen Studio Pro (1K/2K/4K)",
                        color = if (taskType == StudioTaskType.IMAGE_PRO) ObsidianBlack else AmethystLight
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldPure,
                    containerColor = ObsidianBlack
                ),
                modifier = Modifier.testTag("studio_mode_pro_image")
            )
            FilterChip(
                selected = taskType == StudioTaskType.IMAGE_FLASH_EDIT,
                onClick = { taskType = StudioTaskType.IMAGE_FLASH_EDIT },
                label = {
                    Text(
                        "Crear/Editar Flash Image",
                        color = if (taskType == StudioTaskType.IMAGE_FLASH_EDIT) ObsidianBlack else AmethystLight
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldPure,
                    containerColor = ObsidianBlack
                ),
                modifier = Modifier.testTag("studio_mode_flash_image")
            )
            FilterChip(
                selected = taskType == StudioTaskType.VEO_VIDEO,
                onClick = {
                    taskType = StudioTaskType.VEO_VIDEO
                    if (selectedAspectRatio !in videoAspectRatios) {
                        selectedAspectRatio = "16:9"
                    }
                },
                label = {
                    Text(
                        "Video Veo 3.1",
                        color = if (taskType == StudioTaskType.VEO_VIDEO) ObsidianBlack else AmethystLight
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldPure,
                    containerColor = ObsidianBlack
                ),
                modifier = Modifier.testTag("studio_mode_veo_video")
            )
        }

        // Generator Input Card
        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                label = {
                    Text(
                        text = when (taskType) {
                            StudioTaskType.IMAGE_PRO -> "PROMPT PARA ${GeminiModels.PRO_IMAGE}"
                            StudioTaskType.IMAGE_FLASH_EDIT -> "PROMPT PARA ${GeminiModels.FLASH_IMAGE}"
                            StudioTaskType.VEO_VIDEO -> "PROMPT DE VIDEO PARA ${GeminiModels.VEO_FAST}"
                        },
                        color = GoldPure
                    )
                },
                placeholder = { Text(stringResource(id = R.string.studio_prompt_placeholder), color = SilverDark) },
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_prompt_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPure,
                    unfocusedBorderColor = SilverLiquid.copy(alpha = 0.5f),
                    focusedTextColor = WhitePure,
                    unfocusedTextColor = AmethystLight
                )
            )

            Text(
                text = if (taskType == StudioTaskType.VEO_VIDEO) {
                    "Formato de Video Veo (16:9 / 9:16):"
                } else {
                    "Relación de Aspecto (8 Formatos):"
                },
                style = MaterialTheme.typography.labelSmall,
                color = GoldPure
            )

            val activeRatios = if (taskType == StudioTaskType.VEO_VIDEO) videoAspectRatios else imageAspectRatios
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                activeRatios.forEach { ratio ->
                    val selected = selectedAspectRatio == ratio
                    FilterChip(
                        selected = selected,
                        onClick = { selectedAspectRatio = ratio },
                        label = { Text(ratio, color = if (selected) ObsidianBlack else AmethystLight) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPure,
                            containerColor = ObsidianBlack
                        ),
                        modifier = Modifier.testTag("aspect_ratio_$ratio")
                    )
                }
            }

            if (taskType != StudioTaskType.VEO_VIDEO) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Resolución:",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldPure
                    )
                    imageSizes.forEach { sizeOption ->
                        val selected = selectedImageSize == sizeOption
                        FilterChip(
                            selected = selected,
                            onClick = { selectedImageSize = sizeOption },
                            label = { Text(sizeOption, color = if (selected) ObsidianBlack else AmethystLight) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPure,
                                containerColor = ObsidianBlack
                            ),
                            modifier = Modifier.testTag("image_size_$sizeOption")
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    border = translucentBimetallicBorder(1.dp),
                    modifier = Modifier.testTag("studio_upload_photo_button")
                ) {
                    Icon(imageVector = Icons.Default.AddPhotoAlternate, contentDescription = null, tint = GoldPure)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (taskType == StudioTaskType.VEO_VIDEO) {
                            "Subir Foto para Animar (Veo)"
                        } else {
                            "Subir Foto Base (Editar)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = AmethystLight
                    )
                }

                if (studioAttachment != null) {
                    IconButton(onClick = { viewModel.clearStudioAttachment() }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Quitar imagen de referencia",
                            tint = CyberCoral
                        )
                    }
                }
            }

            studioAttachment?.let { media ->
                Text(
                    text = "📎 Foto cargada: ${media.displayLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldLight
                )
            }

            BimetallicButton(
                text = if (isGenerating) {
                    "RENDERIZANDO EN ESTUDIO KDF..."
                } else {
                    when (taskType) {
                        StudioTaskType.IMAGE_PRO -> "GENERAR IMAGEN PRO ($selectedImageSize • $selectedAspectRatio)"
                        StudioTaskType.IMAGE_FLASH_EDIT -> "CREAR / EDITAR IMAGEN ($selectedAspectRatio)"
                        StudioTaskType.VEO_VIDEO -> "GENERAR VIDEO VEO 3.1 ($selectedAspectRatio)"
                    }
                },
                onClick = {
                    when (taskType) {
                        StudioTaskType.IMAGE_PRO -> viewModel.generateStudioImage(
                            prompt = prompt,
                            useProModel = true,
                            aspectRatio = selectedAspectRatio,
                            imageSize = selectedImageSize
                        )
                        StudioTaskType.IMAGE_FLASH_EDIT -> viewModel.generateStudioImage(
                            prompt = prompt,
                            useProModel = false,
                            aspectRatio = selectedAspectRatio,
                            imageSize = selectedImageSize
                        )
                        StudioTaskType.VEO_VIDEO -> viewModel.generateStudioVideoWithVeo(
                            prompt = prompt,
                            aspectRatio = selectedAspectRatio
                        )
                    }
                },
                enabled = !isGenerating && prompt.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_generate_button"),
                icon = if (taskType == StudioTaskType.VEO_VIDEO) Icons.Default.Movie else Icons.Default.Brush
            )
        }

        // Gallery
        Text(
            text = "COLECCIÓN GENERATIVA KDF (${studioItems.size})",
            style = MaterialTheme.typography.labelLarge,
            color = GoldPure,
            fontWeight = FontWeight.ExtraBold
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("studio_gallery_list"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(studioItems, key = { it.id }) { item ->
                StudioItemLuxuryCard(item) {
                    viewModel.deleteStudioItem(item.id)
                }
            }
        }
    }
}

@Composable
fun StudioItemLuxuryCard(
    item: StudioMediaEntity,
    onDelete: () -> Unit
) {
    val decodedBitmap = remember(item.base64Data) {
        item.base64Data?.let { b64 ->
            try {
                val bytes = Base64.decode(b64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            } catch (_: Exception) {
                null
            }
        }
    }

    LuxuryCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = DarkPurpleSurface,
                shape = RoundedCornerShape(8.dp),
                border = translucentBimetallicBorder(1.dp)
            ) {
                Text(
                    text = "${item.mediaType} • ${item.modelUsed} • ${item.aspectRatio} • ${item.resolution}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldPure,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar creación", tint = CyberCoral)
            }
        }

        if (decodedBitmap != null) {
            Image(
                bitmap = decodedBitmap,
                contentDescription = item.prompt,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(translucentBimetallicBorder(1.dp), RoundedCornerShape(10.dp))
            )
        }

        Text(
            text = "Prompt: ${item.prompt}",
            style = MaterialTheme.typography.bodyMedium,
            color = AmethystLight,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = item.statusNote,
            style = MaterialTheme.typography.bodySmall,
            color = SilverBright
        )
    }
}
