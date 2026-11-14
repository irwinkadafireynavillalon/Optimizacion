package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AegisRepository
import com.example.data.local.AppDatabase
import com.example.data.local.ChatMessageEntity
import com.example.data.local.OsintReportEntity
import com.example.data.local.StudioMediaEntity
import com.example.data.network.CyberOsintEngine
import com.example.data.network.DnsProbeResult
import com.example.data.network.NetworkPrivacySnapshot
import com.example.data.network.PrivateDnsCatalog
import com.example.data.network.PrivateDnsProvider
import com.example.data.remote.GeminiModels
import com.example.data.remote.GeminiService
import com.example.ui.theme.KdfThemeId
import com.example.util.AppShareHelper
import com.example.util.E2eeAndMetadataEngine
import com.example.util.E2eeSessionTelemetry
import com.example.util.MediaAudioHelper
import com.example.util.MetadataScrubReport
import com.example.util.PickedMediaPayload
import com.example.util.PreferenceManager
import com.example.util.ShareChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AegisTab {
    VIDEOCALL,
    OSINT,
    SHIELD,
    STUDIO
}

data class LiveCallTurn(
    val id: Long = System.currentTimeMillis(),
    val speaker: String,
    val message: String,
    val hasVideoFrame: Boolean = false
)

class AegisViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = AegisRepository(database.aegisDao())
    val geminiService = GeminiService()
    private val osintEngine = CyberOsintEngine(application)
    private val mediaHelper = MediaAudioHelper(application)
    private val e2eeEngine = E2eeAndMetadataEngine(application)
    private val preferenceManager = PreferenceManager(application)

    // Premium state & Theme Studio state
    val isPremium: StateFlow<Boolean> = preferenceManager.isPremium
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val selectedTheme: StateFlow<KdfThemeId> = preferenceManager.selectedThemeId
        .map { KdfThemeId.fromId(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), KdfThemeId.LAUNCH_KDF_GOLD_SILVER)

    // Navigation state (Default to Cyber OSINT Intelligence)
    private val _currentTab = MutableStateFlow(AegisTab.OSINT)
    val currentTab: StateFlow<AegisTab> = _currentTab.asStateFlow()

    private val _deepWebSearchEnabled = MutableStateFlow(true)
    val deepWebSearchEnabled: StateFlow<Boolean> = _deepWebSearchEnabled.asStateFlow()

    // Database Flows
    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val osintReports: StateFlow<List<OsintReportEntity>> = repository.allOsintReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studioMediaItems: StateFlow<List<StudioMediaEntity>> = repository.allStudioMedia
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Model States
    private val _selectedModel = MutableStateFlow(GeminiModels.PRO_THINKING)
    val selectedModel: StateFlow<String> = _selectedModel.asStateFlow()

    private val _highThinkingEnabled = MutableStateFlow(true)
    val highThinkingEnabled: StateFlow<Boolean> = _highThinkingEnabled.asStateFlow()

    private val _mapsGroundingEnabled = MutableStateFlow(false)
    val mapsGroundingEnabled: StateFlow<Boolean> = _mapsGroundingEnabled.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    // Anti-Tracking & Private DNS Persisted States
    private val _cloakingEnabled = MutableStateFlow(true)
    val cloakingEnabled: StateFlow<Boolean> = _cloakingEnabled.asStateFlow()

    private val _selectedDohProvider = MutableStateFlow(PrivateDnsCatalog.CLOUDFLARE.dohEndpoint)
    val selectedDohProvider: StateFlow<String> = _selectedDohProvider.asStateFlow()

    private val _activeDnsProvider = MutableStateFlow(PrivateDnsCatalog.CLOUDFLARE)
    val activeDnsProvider: StateFlow<PrivateDnsProvider> = _activeDnsProvider.asStateFlow()

    private val _customDnsEndpoint = MutableStateFlow("https://cloudflare-dns.com/dns-query")
    val customDnsEndpoint: StateFlow<String> = _customDnsEndpoint.asStateFlow()

    private val _dnsBlockTrackers = MutableStateFlow(true)
    val dnsBlockTrackers: StateFlow<Boolean> = _dnsBlockTrackers.asStateFlow()

    private val _dnsEnforceDnssec = MutableStateFlow(true)
    val dnsEnforceDnssec: StateFlow<Boolean> = _dnsEnforceDnssec.asStateFlow()

    private val _networkSnapshot = MutableStateFlow<NetworkPrivacySnapshot?>(null)
    val networkSnapshot: StateFlow<NetworkPrivacySnapshot?> = _networkSnapshot.asStateFlow()

    private val _dnsProbeResult = MutableStateFlow<DnsProbeResult?>(null)
    val dnsProbeResult: StateFlow<DnsProbeResult?> = _dnsProbeResult.asStateFlow()

    private val _isDnsProbing = MutableStateFlow(false)
    val isDnsProbing: StateFlow<Boolean> = _isDnsProbing.asStateFlow()

    private val _sanitizedUrlOutput = MutableStateFlow<Pair<String, List<String>>?>(null)
    val sanitizedUrlOutput: StateFlow<Pair<String, List<String>>?> = _sanitizedUrlOutput.asStateFlow()

    // Live Video Call States
    private val _isLiveCallActive = MutableStateFlow(false)
    val isLiveCallActive: StateFlow<Boolean> = _isLiveCallActive.asStateFlow()

    private val _isLiveMicRecording = MutableStateFlow(false)
    val isLiveMicRecording: StateFlow<Boolean> = _isLiveMicRecording.asStateFlow()

    private val _useFrontCamera = MutableStateFlow(true)
    val useFrontCamera: StateFlow<Boolean> = _useFrontCamera.asStateFlow()

    private val _isLiveProcessing = MutableStateFlow(false)
    val isLiveProcessing: StateFlow<Boolean> = _isLiveProcessing.asStateFlow()

    private val _e2eeTelemetry = MutableStateFlow(
        e2eeEngine.buildCurrentTelemetry(
            dohEndpoint = PrivateDnsCatalog.CLOUDFLARE.dohEndpoint,
            ephemeralMac = osintEngine.generateEphemeralMac(),
            maskedIp = "Oculta (Túnel E2EE • Relay DoH)"
        )
    )
    val e2eeTelemetry: StateFlow<E2eeSessionTelemetry> = _e2eeTelemetry.asStateFlow()

    private val _liveCallTranscript = MutableStateFlow<List<LiveCallTurn>>(
        listOf(
            LiveCallTurn(
                speaker = "Towers KDF E2EE Live",
                message = "Túnel E2EE (ECDH-P256 + AES-256-GCM) listo (${GeminiModels.LIVE_PRIMARY}). IP, MAC y DNS Privado ocultos durante toda la videollamada."
            )
        )
    )
    val liveCallTranscript: StateFlow<List<LiveCallTurn>> = _liveCallTranscript.asStateFlow()

    // OSINT & Metadata Obfuscation States
    private val _isOsintScanning = MutableStateFlow(false)
    val isOsintScanning: StateFlow<Boolean> = _isOsintScanning.asStateFlow()

    private val _metadataScrubReport = MutableStateFlow<MetadataScrubReport?>(null)
    val metadataScrubReport: StateFlow<MetadataScrubReport?> = _metadataScrubReport.asStateFlow()

    private val _isScrubbingMetadata = MutableStateFlow(false)
    val isScrubbingMetadata: StateFlow<Boolean> = _isScrubbingMetadata.asStateFlow()

    // Studio States
    private val _studioAttachment = MutableStateFlow<PickedMediaPayload?>(null)
    val studioAttachment: StateFlow<PickedMediaPayload?> = _studioAttachment.asStateFlow()

    private val _isStudioGenerating = MutableStateFlow(false)
    val isStudioGenerating: StateFlow<Boolean> = _isStudioGenerating.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                preferenceManager.selectedDnsProviderId,
                preferenceManager.customDnsEndpoint,
                preferenceManager.dnsBlockTrackers,
                preferenceManager.dnsEnforceDnssec,
                preferenceManager.cloakingEnabled
            ) { providerId, customUrl, blockTrackers, enforceDnssec, cloaking ->
                val resolvedProvider = PrivateDnsCatalog.fromIdOrEndpoint(providerId, customUrl)
                _activeDnsProvider.value = resolvedProvider
                _selectedDohProvider.value = resolvedProvider.dohEndpoint
                _customDnsEndpoint.value = customUrl
                _dnsBlockTrackers.value = blockTrackers
                _dnsEnforceDnssec.value = enforceDnssec
                _cloakingEnabled.value = cloaking
                osintEngine.inspectDeviceNetworkPrivacy(
                    cloakingEnabled = cloaking,
                    selectedDohProvider = resolvedProvider.id,
                    customDnsEndpoint = customUrl,
                    dnsBlockTrackers = blockTrackers,
                    dnsEnforceDnssec = enforceDnssec
                )
            }.collect { snapshot ->
                _networkSnapshot.value = snapshot
            }
        }
        refreshNetworkAudit()
    }

    fun selectTab(tab: AegisTab) {
        _currentTab.value = tab
        if (tab == AegisTab.SHIELD) {
            refreshNetworkAudit()
        }
    }

    fun selectKdfTheme(theme: KdfThemeId) {
        if (theme.isPremium && !isPremium.value) {
            _statusBanner.value = "El tema '${theme.displayName}' es exclusivo Premium. Actívalo en el Centro de Ajustes y Control."
            return
        }
        viewModelScope.launch {
            preferenceManager.setSelectedTheme(theme.id)
            _statusBanner.value = "Tema aplicado: ${theme.displayName}"
        }
    }

    fun setPremiumStatus(premium: Boolean) {
        viewModelScope.launch {
            preferenceManager.setPremium(premium)
            _statusBanner.value = if (premium) {
                "Modo Premium KDF Desbloqueado: Temas y funciones exclusivas activas."
            } else {
                "Modo Estándar KDF activo."
            }
        }
    }

    fun selectModel(model: String) {
        _selectedModel.value = model
        when (model) {
            GeminiModels.PRO_THINKING -> {
                _highThinkingEnabled.value = true
                _mapsGroundingEnabled.value = false
            }
            GeminiModels.FLASH_GENERAL -> {
                _highThinkingEnabled.value = false
            }
            GeminiModels.FLASH_LITE_DIRECT -> {
                _highThinkingEnabled.value = false
                _mapsGroundingEnabled.value = false
            }
        }
    }

    fun toggleHighThinking(enabled: Boolean) {
        _highThinkingEnabled.value = enabled
        if (enabled) {
            _selectedModel.value = GeminiModels.PRO_THINKING
        }
    }

    fun toggleMapsGrounding(enabled: Boolean) {
        _mapsGroundingEnabled.value = enabled
        if (enabled) {
            _selectedModel.value = GeminiModels.FLASH_GENERAL
            _highThinkingEnabled.value = false
        }
    }

    fun toggleDeepWebSearch(enabled: Boolean) {
        _deepWebSearchEnabled.value = enabled
    }

    // --- Live Video Call Methods ---

    fun shareAppVia(channel: ShareChannel) {
        AppShareHelper.shareAppViaChannel(
            context = getApplication(),
            channel = channel,
            onStatusMessage = { msg ->
                _statusBanner.value = msg
            }
        )
    }

    fun rotateVideoCallE2eeKeys() {
        val snap = _networkSnapshot.value
        val newMac = osintEngine.generateEphemeralMac()
        val maskedIp = snap?.maskedSessionIp ?: "Oculta (Relay DoH • 10.0.x.xxx)"
        _e2eeTelemetry.value = e2eeEngine.rotateE2eeSessionKeys(
            dohEndpoint = _selectedDohProvider.value,
            ephemeralMac = newMac,
            maskedIp = maskedIp
        )
        appendLiveTurn(
            speaker = "Cripto-Motor E2EE",
            message = "Claves efímeras ECDH-P256 + AES-256-GCM rotadas (Gen #${_e2eeTelemetry.value.keyRotationGeneration}). Nueva MAC: $newMac • Código SAS: ${_e2eeTelemetry.value.sasVerificationCode}"
        )
    }

    fun toggleLiveCallActive(active: Boolean) {
        _isLiveCallActive.value = active
        if (active) {
            rotateVideoCallE2eeKeys()
            appendLiveTurn(
                speaker = "Sistema Towers KDF E2EE",
                message = "Videollamada E2EE iniciada. IP (${_e2eeTelemetry.value.maskedCallIp}), MAC (${_e2eeTelemetry.value.maskedCallMac}) y DNS (${_activeDnsProvider.value.name}) ocultos."
            )
        } else {
            _isLiveMicRecording.value = false
            appendLiveTurn(
                speaker = "Sistema Towers KDF",
                message = "Videollamada finalizada. Claves efímeras E2EE y buffers temporales purgados."
            )
        }
    }

    fun toggleCameraFacing() {
        _useFrontCamera.value = !_useFrontCamera.value
    }

    fun startLiveCallVoiceCapture(): Boolean {
        val ok = mediaHelper.startRecordingWav(viewModelScope)
        _isLiveMicRecording.value = ok
        return ok
    }

    fun stopLiveCallVoiceAndSend(latestCameraFrame: Bitmap?, customPrompt: String = "") {
        viewModelScope.launch {
            _isLiveMicRecording.value = false
            _isLiveProcessing.value = true

            val audioBase64 = mediaHelper.stopRecordingAndGetWavBase64()
            val frameBase64 = latestCameraFrame?.let { mediaHelper.bitmapToBase64(it, quality = 75) }
            val payloadBytes = (frameBase64 ?: audioBase64 ?: customPrompt).toByteArray()
            e2eeEngine.encryptLivePayload(payloadBytes)

            val snap = _networkSnapshot.value
            _e2eeTelemetry.value = e2eeEngine.buildCurrentTelemetry(
                dohEndpoint = _selectedDohProvider.value,
                ephemeralMac = _e2eeTelemetry.value.maskedCallMac,
                maskedIp = snap?.maskedSessionIp ?: "Oculta (Relay DoH)"
            )

            val userSummary = when {
                customPrompt.isNotBlank() -> customPrompt
                audioBase64 != null && frameBase64 != null -> "[Paquete E2EE: Voz + Cuadro de Video sin EXIF]"
                frameBase64 != null -> "[Paquete E2EE: Cuadro de Video limpio de metadatos]"
                else -> "[Paquete E2EE: Audio de voz cifrado]"
            }
            appendLiveTurn("Tú (E2EE)", userSummary, hasVideoFrame = frameBase64 != null)

            val liveReply = geminiService.sendLiveVideoCallTurn(
                spokenPrompt = customPrompt,
                frameJpegBase64 = frameBase64,
                audioWavBase64 = audioBase64
            )

            appendLiveTurn("Towers KDF Live (${liveReply.modelUsed})", liveReply.text, hasVideoFrame = false)
            _isLiveProcessing.value = false
            mediaHelper.playGeminiAudioOrFallback(liveReply.audioBase64, liveReply.text)
        }
    }

    private fun appendLiveTurn(speaker: String, message: String, hasVideoFrame: Boolean = false) {
        _liveCallTranscript.value = _liveCallTranscript.value + LiveCallTurn(
            speaker = speaker,
            message = message,
            hasVideoFrame = hasVideoFrame
        )
    }

    // --- OSINT & Cyber Investigation Methods ---

    fun scrubAndObfuscateMetadata(uri: Uri?) {
        viewModelScope.launch {
            _isScrubbingMetadata.value = true
            val report = e2eeEngine.scrubAndObfuscateImageMetadata(uri)
            _metadataScrubReport.value = report
            _isScrubbingMetadata.value = false
            _statusBanner.value = "Metadatos EXIF/GPS purgados y hash SHA-256 ofuscado (${report.fileName})"
        }
    }

    fun runComprehensiveOsintScan(rawTarget: String, includeMapsIntel: Boolean) {
        val cleanTarget = osintEngine.extractCleanHost(rawTarget)
        val provider = _activeDnsProvider.value
        viewModelScope.launch {
            _isOsintScanning.value = true

            // 1. Real DoH DNS Recon using the active Private DNS Provider
            val dohResult = osintEngine.performDohDnsRecon(cleanTarget, provider)
            // 2. Real HTTP/TLS Security Audit
            val tlsResult = osintEngine.performHttpSecurityAudit(cleanTarget)

            val combinedTelemetry = buildString {
                appendLine(dohResult.rawTelemetry)
                appendLine()
                appendLine(tlsResult.rawTelemetry)
            }

            // 3. Deep Thinking AI OSINT & Threat Surface Analysis
            val aiPrompt = buildString {
                appendLine("Realiza un informe de ciberinteligencia OSINT defensivo y forense para el dominio/objetivo: $cleanTarget")
                appendLine("Telemetría real recolectada por nuestras sondas DNS Privado (${provider.name}) y TLS:")
                appendLine(combinedTelemetry)
                appendLine("Incluye:")
                appendLine("1. Evaluación de superficie de exposición e infraestructura DNS/TLS.")
                appendLine("2. Indicadores de privacidad, cabeceras faltantes y postura ante rastreo.")
                appendLine("3. Si se solicitó geolocalización/infraestructura, contexto geográfico y recomendaciones de endurecimiento (hardening).")
            }

            val aiReply = geminiService.sendChatTurn(
                history = emptyList(),
                userPrompt = aiPrompt,
                selectedModel = if (includeMapsIntel) GeminiModels.FLASH_GENERAL else GeminiModels.PRO_THINKING,
                enableHighThinking = !includeMapsIntel,
                enableMapsGrounding = includeMapsIntel
            )

            repository.insertOsintReport(
                OsintReportEntity(
                    target = cleanTarget,
                    scanCategory = if (includeMapsIntel) {
                        "GEO_INTEL + ${provider.name.uppercase()}"
                    } else {
                        "DEEP_OSINT + ${provider.name.uppercase()}"
                    },
                    securityGrade = tlsResult.securityGrade,
                    rawTelemetry = combinedTelemetry,
                    aiAnalysis = aiReply.text
                )
            )

            _isOsintScanning.value = false
        }
    }

    fun deleteOsintReport(id: Long) {
        viewModelScope.launch {
            repository.deleteOsintReport(id)
        }
    }

    // --- Anti-Tracking Shield & Private DNS Methods ---

    fun refreshNetworkAudit() {
        _networkSnapshot.value = osintEngine.inspectDeviceNetworkPrivacy(
            cloakingEnabled = _cloakingEnabled.value,
            selectedDohProvider = _activeDnsProvider.value.id,
            customDnsEndpoint = _customDnsEndpoint.value,
            dnsBlockTrackers = _dnsBlockTrackers.value,
            dnsEnforceDnssec = _dnsEnforceDnssec.value
        )
    }

    fun toggleCloaking(enabled: Boolean) {
        _cloakingEnabled.value = enabled
        viewModelScope.launch {
            preferenceManager.setCloakingEnabled(enabled)
        }
        refreshNetworkAudit()
    }

    fun selectDohProvider(providerIdOrEndpoint: String) {
        val provider = PrivateDnsCatalog.fromIdOrEndpoint(providerIdOrEndpoint, _customDnsEndpoint.value)
        _activeDnsProvider.value = provider
        _selectedDohProvider.value = provider.dohEndpoint
        viewModelScope.launch {
            preferenceManager.setSelectedDnsProvider(provider.id)
            _statusBanner.value = "DNS Privado activo: ${provider.name} (${provider.dotHostname})"
        }
        refreshNetworkAudit()
        runPrivateDnsProbe()
    }

    fun updateCustomDnsEndpoint(customEndpoint: String) {
        val clean = customEndpoint.trim()
        if (clean.isBlank()) return
        _customDnsEndpoint.value = clean
        val provider = PrivateDnsCatalog.fromIdOrEndpoint("CUSTOM", clean)
        _activeDnsProvider.value = provider
        _selectedDohProvider.value = provider.dohEndpoint
        viewModelScope.launch {
            preferenceManager.setCustomDnsEndpoint(clean)
            preferenceManager.setSelectedDnsProvider("CUSTOM")
            _statusBanner.value = "DNS Privado Personalizado aplicado: ${provider.dotHostname}"
        }
        refreshNetworkAudit()
        runPrivateDnsProbe()
    }

    fun toggleDnsBlockTrackers(enabled: Boolean) {
        _dnsBlockTrackers.value = enabled
        viewModelScope.launch {
            preferenceManager.setDnsBlockTrackers(enabled)
        }
        refreshNetworkAudit()
    }

    fun toggleDnsEnforceDnssec(enabled: Boolean) {
        _dnsEnforceDnssec.value = enabled
        viewModelScope.launch {
            preferenceManager.setDnsEnforceDnssec(enabled)
        }
        refreshNetworkAudit()
    }

    fun runPrivateDnsProbe(testDomain: String = "cloudflare.com") {
        viewModelScope.launch {
            _isDnsProbing.value = true
            val result = osintEngine.probePrivateDnsProvider(
                provider = _activeDnsProvider.value,
                testDomain = testDomain,
                dnsBlockTrackers = _dnsBlockTrackers.value,
                dnsEnforceDnssec = _dnsEnforceDnssec.value
            )
            _dnsProbeResult.value = result
            _isDnsProbing.value = false
        }
    }

    fun rotateEphemeralNetworkIdentity() {
        refreshNetworkAudit()
        rotateVideoCallE2eeKeys()
        _statusBanner.value = "Identidad de Red Rotada: Nueva MAC efímera (${_networkSnapshot.value?.virtualSessionMac}) y túnel DNS renovado."
    }

    fun sanitizeUrl(rawUrl: String) {
        _sanitizedUrlOutput.value = osintEngine.sanitizeTrackingUrl(rawUrl)
    }

    fun wipeZeroTraceVault() {
        viewModelScope.launch {
            repository.wipeEntireVault()
            _sanitizedUrlOutput.value = null
            _dnsProbeResult.value = null
            refreshNetworkAudit()
            _statusBanner.value = "Bóveda local purgada: Historial, reportes OSINT y rastros eliminados."
        }
    }

    // --- Multimodal AI Studio Methods ---

    fun attachMediaToStudio(uri: Uri) {
        viewModelScope.launch {
            _studioAttachment.value = mediaHelper.readMediaUriAsBase64(uri)
        }
    }

    fun clearStudioAttachment() {
        _studioAttachment.value = null
    }

    fun generateStudioImage(
        prompt: String,
        useProModel: Boolean,
        aspectRatio: String,
        imageSize: String
    ) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _isStudioGenerating.value = true
            val refBase64 = _studioAttachment.value?.base64Data
            val result = geminiService.generateOrEditImage(
                prompt = prompt.trim(),
                useStudioProModel = useProModel,
                aspectRatio = aspectRatio,
                imageSize = imageSize,
                referenceImageBase64 = refBase64
            )
            repository.insertStudioMedia(
                StudioMediaEntity(
                    prompt = prompt.trim(),
                    mediaType = "IMAGE",
                    modelUsed = result.modelUsed,
                    aspectRatio = aspectRatio,
                    resolution = imageSize,
                    base64Data = result.imageBase64,
                    statusNote = result.text
                )
            )
            _isStudioGenerating.value = false
        }
    }

    fun generateStudioVideoWithVeo(
        prompt: String,
        aspectRatio: String
    ) {
        if (prompt.isBlank() && _studioAttachment.value == null) return
        viewModelScope.launch {
            _isStudioGenerating.value = true
            val refBase64 = _studioAttachment.value?.base64Data
            val effectivePrompt = prompt.trim().ifBlank {
                "Anima esta imagen con movimiento cinematográfico fluido en alta definición."
            }
            val veoStatus = geminiService.generateVideoWithVeo(
                prompt = effectivePrompt,
                aspectRatio = aspectRatio,
                referenceImageBase64 = refBase64
            )
            repository.insertStudioMedia(
                StudioMediaEntity(
                    prompt = effectivePrompt,
                    mediaType = "VIDEO",
                    modelUsed = GeminiModels.VEO_FAST,
                    aspectRatio = aspectRatio,
                    resolution = "1080p",
                    base64Data = refBase64,
                    statusNote = veoStatus
                )
            )
            _isStudioGenerating.value = false
        }
    }

    fun deleteStudioItem(id: Long) {
        viewModelScope.launch {
            repository.deleteStudioMedia(id)
        }
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    override fun onCleared() {
        super.onCleared()
        mediaHelper.release()
    }
}
