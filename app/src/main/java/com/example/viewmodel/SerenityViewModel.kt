package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientAudioEngine
import com.example.data.SerenityCatalog
import com.example.data.SerenityRepository
import com.example.engine.ArtworkRenderer
import com.example.engine.ColoringEngine
import com.example.model.AppLang
import com.example.model.AppTab
import com.example.model.ArtworkItem
import com.example.model.BreathPhase
import com.example.model.BrushType
import com.example.model.ColoringMode
import com.example.model.SavedArtworkItem
import com.example.model.SoundMixLevels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SerenityUiState(
    val lang: AppLang = AppLang.AR,
    val activeTab: AppTab = AppTab.COLOR,
    val focusMode: Boolean = false,
    val toolPanelOpen: Boolean = false,

    // Coloring state
    val artworks: List<ArtworkItem> = SerenityCatalog.builtInArtworks,
    val activeArtworkId: String = "morning_meadow",
    val activePaletteId: String = "pastel",
    val activeColor: Long = 0xFFB8AEDBL,
    val activeMode: ColoringMode = ColoringMode.STAY_IN_LINES,
    val activeBrush: BrushType = BrushType.PENCIL,
    val brushSize: Float = 22f,
    val brushFlow: Int = 85,
    val paperTexture: Boolean = true,
    val panZoomMode: Boolean = false,
    val eyedropperActive: Boolean = false,
    val zoomScale: Float = 1f,
    val panX: Float = 0f,
    val panY: Float = 0f,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val canvasVersion: Long = 0L,

    // Quotes
    val quoteIndex: Int = 0,
    val favQuoteIds: Set<String> = emptySet(),

    // Audio
    val activeTrackIndex: Int = 0,
    val isPlayingAudio: Boolean = false,
    val isMuted: Boolean = false,
    val volume: Float = 0.65f,
    val trackElapsedSec: Int = 0,
    val mixerLevels: SoundMixLevels = SerenityCatalog.soundTracks.first().mix,

    // Breathing
    val breathPatternId: String = "relax",
    val breathDurationMin: Int = 3,
    val breathRunning: Boolean = false,
    val breathPhase: BreathPhase = BreathPhase.READY,
    val breathCount: Int = 0,
    val breathRemainingSec: Int = 180,
    val breathTargetScale: Float = 0.78f,
    val breathAnimDurationMs: Int = 1000,

    // Profile
    val savedArtworks: List<SavedArtworkItem> = emptyList(),

    // Toast feedback
    val toastMessage: String? = null
) {
    val activeArtwork: ArtworkItem
        get() = artworks.find { it.id == activeArtworkId } ?: artworks.first()
}

class SerenityViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SerenityRepository(application)
    private val coloringEngine = ColoringEngine()
    private val audioEngine = AmbientAudioEngine(viewModelScope)

    private val _uiState = MutableStateFlow(SerenityUiState())
    val uiState: StateFlow<SerenityUiState> = _uiState.asStateFlow()

    private val _canvasBitmap = MutableStateFlow<Bitmap?>(null)
    val canvasBitmap: StateFlow<Bitmap?> = _canvasBitmap.asStateFlow()

    private var toastJob: Job? = null
    private var trackTimerJob: Job? = null
    private var breathJob: Job? = null
    private var lastLiveRefreshMs = 0L

    init {
        viewModelScope.launch {
            val persisted = repository.loadPersistedData()
            val allArtworks = SerenityCatalog.builtInArtworks + persisted.customArtworks
            _uiState.update {
                it.copy(
                    lang = persisted.lang,
                    favQuoteIds = persisted.favQuoteIds,
                    savedArtworks = persisted.savedArtworks,
                    artworks = allArtworks
                )
            }
            loadArtworkInternal(allArtworks.first(), restorePaint = null)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.stop()
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.lang == AppLang.AR) AppLang.EN else AppLang.AR
        _uiState.update { it.copy(lang = next) }
        viewModelScope.launch { repository.saveLanguage(next) }
    }

    fun toggleFocusMode() {
        _uiState.update { it.copy(focusMode = !it.focusMode) }
    }

    fun toggleToolPanel() {
        _uiState.update { it.copy(toolPanelOpen = !it.toolPanelOpen) }
    }

    fun selectPalette(paletteId: String) {
        val palette = SerenityCatalog.palettes.find { it.id == paletteId } ?: return
        _uiState.update {
            it.copy(
                activePaletteId = paletteId,
                activeColor = palette.colors.firstOrNull() ?: it.activeColor,
                activeBrush = if (it.activeBrush == BrushType.ERASER) BrushType.PENCIL else it.activeBrush
            )
        }
    }

    fun selectColor(color: Long) {
        _uiState.update {
            it.copy(
                activeColor = color,
                eyedropperActive = false,
                activeBrush = if (it.activeBrush == BrushType.ERASER) BrushType.PENCIL else it.activeBrush
            )
        }
    }

    fun selectMode(mode: ColoringMode) {
        _uiState.update {
            it.copy(
                activeMode = mode,
                panZoomMode = false,
                eyedropperActive = false
            )
        }
    }

    fun selectBrush(brush: BrushType) {
        _uiState.update {
            it.copy(
                activeBrush = brush,
                panZoomMode = false,
                eyedropperActive = false
            )
        }
    }

    fun setBrushSize(size: Float) {
        _uiState.update { it.copy(brushSize = size.coerceIn(4f, 64f)) }
    }

    fun setBrushFlow(flow: Int) {
        _uiState.update { it.copy(brushFlow = flow.coerceIn(15, 100)) }
    }

    fun togglePaperTexture() {
        val next = !_uiState.value.paperTexture
        _uiState.update { it.copy(paperTexture = next) }
        viewModelScope.launch(Dispatchers.Default) {
            coloringEngine.rebuildDisplay(next, _uiState.value.activeBrush)
            publishCanvasSnapshot()
        }
    }

    fun togglePanZoomMode() {
        _uiState.update {
            val next = !it.panZoomMode
            it.copy(panZoomMode = next, eyedropperActive = if (next) false else it.eyedropperActive)
        }
    }

    fun toggleEyedropper() {
        _uiState.update {
            val next = !it.eyedropperActive
            it.copy(eyedropperActive = next, panZoomMode = if (next) false else it.panZoomMode)
        }
    }

    fun adjustZoom(delta: Float) {
        _uiState.update {
            val prev = it.zoomScale
            val next = (prev + delta).coerceIn(1f, 4f)
            if (next <= 1.01f) {
                it.copy(zoomScale = 1f, panX = 0f, panY = 0f)
            } else {
                val ratio = if (next < prev) (next - 1f) / (prev - 1f).coerceAtLeast(0.01f) else 1f
                it.copy(
                    zoomScale = next,
                    panX = it.panX * ratio,
                    panY = it.panY * ratio
                )
            }
        }
    }

    fun setZoomAndPan(zoom: Float, panX: Float, panY: Float, viewportSizePx: Float) {
        val clampedZoom = zoom.coerceIn(1f, 4f)
        val maxPan = ((clampedZoom - 1f) * viewportSizePx) / 2f
        val cx = if (clampedZoom <= 1.01f) 0f else panX.coerceIn(-maxPan, maxPan)
        val cy = if (clampedZoom <= 1.01f) 0f else panY.coerceIn(-maxPan, maxPan)
        _uiState.update { it.copy(zoomScale = clampedZoom, panX = cx, panY = cy) }
    }

    fun resetZoom() {
        _uiState.update { it.copy(zoomScale = 1f, panX = 0f, panY = 0f) }
    }

    fun selectArtwork(artworkId: String, navigateToColor: Boolean = false) {
        val artwork = _uiState.value.artworks.find { it.id == artworkId } ?: return
        _uiState.update {
            it.copy(
                activeArtworkId = artworkId,
                activeTab = if (navigateToColor) AppTab.COLOR else it.activeTab,
                zoomScale = 1f,
                panX = 0f,
                panY = 0f
            )
        }
        viewModelScope.launch {
            loadArtworkInternal(artwork, restorePaint = null)
        }
    }

    private suspend fun loadArtworkInternal(artwork: ArtworkItem, restorePaint: Bitmap?) {
        val paper = _uiState.value.paperTexture
        withContext(Dispatchers.Default) {
            coloringEngine.loadArtwork(artwork, restorePaint, paper)
        }
        publishCanvasSnapshot()
    }

    fun onCanvasTapOrStart(canvasX: Float, canvasY: Float) {
        val state = _uiState.value
        if (state.panZoomMode) return

        if (state.eyedropperActive) {
            val picked = coloringEngine.sampleColorAt(canvasX, canvasY)
            if (picked != null) {
                _uiState.update {
                    it.copy(
                        activeColor = picked,
                        eyedropperActive = false,
                        activeBrush = if (it.activeBrush == BrushType.ERASER) BrushType.PENCIL else it.activeBrush
                    )
                }
                showToast(SerenityCatalog.strings(state.lang).toastEyedropper)
            }
            return
        }

        val argb = state.activeColor.toInt()
        if (state.activeMode == ColoringMode.TAP_TO_FILL) {
            viewModelScope.launch(Dispatchers.Default) {
                val filled = coloringEngine.applyTapToFill(
                    x = canvasX,
                    y = canvasY,
                    colorArgb = argb,
                    brush = state.activeBrush,
                    flowPercent = state.brushFlow,
                    paperTexture = state.paperTexture
                )
                if (filled) publishCanvasSnapshot()
            }
            return
        }

        val started = coloringEngine.startStroke(
            x = canvasX,
            y = canvasY,
            mode = state.activeMode,
            brush = state.activeBrush,
            colorArgb = argb,
            brushSize = state.brushSize,
            flowPercent = state.brushFlow,
            paperTexture = state.paperTexture
        )
        if (started) {
            lastLiveRefreshMs = System.currentTimeMillis()
            publishCanvasSnapshot()
        }
    }

    fun onCanvasMove(canvasX: Float, canvasY: Float) {
        val state = _uiState.value
        if (state.panZoomMode || state.eyedropperActive || state.activeMode == ColoringMode.TAP_TO_FILL) return

        coloringEngine.moveStroke(
            x = canvasX,
            y = canvasY,
            brush = state.activeBrush,
            colorArgb = state.activeColor.toInt(),
            brushSize = state.brushSize,
            flowPercent = state.brushFlow,
            paperTexture = state.paperTexture
        )
        val now = System.currentTimeMillis()
        if (now - lastLiveRefreshMs >= 20L) {
            lastLiveRefreshMs = now
            publishCanvasSnapshot()
        }
    }

    fun onCanvasEnd() {
        val state = _uiState.value
        if (state.panZoomMode || state.eyedropperActive || state.activeMode == ColoringMode.TAP_TO_FILL) return

        if (coloringEngine.endStroke(state.activeBrush, state.paperTexture)) {
            publishCanvasSnapshot()
        }
    }

    fun onCanvasCancel() {
        coloringEngine.cancelStroke(_uiState.value.paperTexture)
        publishCanvasSnapshot()
    }

    fun undo() {
        val paper = _uiState.value.paperTexture
        if (coloringEngine.undo(paper)) {
            publishCanvasSnapshot()
        }
    }

    fun redo() {
        val paper = _uiState.value.paperTexture
        if (coloringEngine.redo(paper)) {
            publishCanvasSnapshot()
        }
    }

    fun clearCanvas() {
        val state = _uiState.value
        coloringEngine.clearPaint(state.paperTexture)
        publishCanvasSnapshot()
        showToast(SerenityCatalog.strings(state.lang).toastCleared)
    }

    fun saveCurrentArtworkToProfile() {
        val state = _uiState.value
        val strings = SerenityCatalog.strings(state.lang)
        val art = state.activeArtwork
        val title = art.title.resolve(state.lang)

        viewModelScope.launch {
            val composite = withContext(Dispatchers.Default) { coloringEngine.snapshotDisplayBitmap() }
            val paint = withContext(Dispatchers.Default) { coloringEngine.snapshotPaintBitmap() }
            val updated = repository.saveArtworkToProfile(
                artworkId = art.id,
                title = title,
                compositeBitmap = composite,
                paintBitmap = paint,
                currentList = state.savedArtworks
            )
            composite.recycle()
            paint.recycle()
            _uiState.update { it.copy(savedArtworks = updated) }
            showToast(strings.toastSaved)
        }
    }

    fun exportCurrentArtworkPng() {
        val state = _uiState.value
        val strings = SerenityCatalog.strings(state.lang)
        viewModelScope.launch {
            val composite = withContext(Dispatchers.Default) { coloringEngine.snapshotDisplayBitmap() }
            val ok = repository.exportPngToGallery(composite, "serenity_glow_${state.activeArtworkId}")
            composite.recycle()
            showToast(if (ok) strings.toastExported else strings.toastExportErr)
        }
    }

    fun openSavedArtwork(item: SavedArtworkItem) {
        val artwork = _uiState.value.artworks.find { it.id == item.artworkId } ?: _uiState.value.artworks.first()
        _uiState.update {
            it.copy(
                activeArtworkId = artwork.id,
                activeTab = AppTab.COLOR,
                zoomScale = 1f,
                panX = 0f,
                panY = 0f
            )
        }
        viewModelScope.launch {
            val paintBmp = repository.loadBitmapFromFile(item.paintLayerPath)
            loadArtworkInternal(artwork, restorePaint = paintBmp)
            paintBmp?.recycle()
        }
    }

    fun exportSavedArtworkPng(item: SavedArtworkItem) {
        val strings = SerenityCatalog.strings(_uiState.value.lang)
        viewModelScope.launch {
            val bmp = repository.loadBitmapFromFile(item.previewPath)
            if (bmp != null) {
                val ok = repository.exportPngToGallery(bmp, "serenity_glow_${item.id}")
                bmp.recycle()
                showToast(if (ok) strings.toastExported else strings.toastExportErr)
            } else {
                showToast(strings.toastExportErr)
            }
        }
    }

    fun deleteSavedArtwork(item: SavedArtworkItem) {
        viewModelScope.launch {
            val updated = repository.deleteSavedArtwork(item.id, _uiState.value.savedArtworks)
            _uiState.update { it.copy(savedArtworks = updated) }
        }
    }

    fun importExternalArtwork(uri: Uri) {
        val state = _uiState.value
        val strings = SerenityCatalog.strings(state.lang)
        val app = getApplication<Application>()

        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) { ArtworkRenderer.decodeImportedArtwork(app, uri) }
            if (bmp == null) {
                showToast(strings.toastImportErr)
                return@launch
            }

            val displayName = resolveDisplayName(app, uri) ?: strings.customArtwork
            val currentCustom = _uiState.value.artworks.filter { it.customFilePath != null }
            val (newArt, updatedCustom) = repository.saveCustomArtworkBitmap(displayName, bmp, currentCustom)
            bmp.recycle()

            val allArtworks = SerenityCatalog.builtInArtworks + updatedCustom
            _uiState.update {
                it.copy(
                    artworks = allArtworks,
                    activeArtworkId = newArt.id,
                    activeTab = AppTab.COLOR,
                    zoomScale = 1f,
                    panX = 0f,
                    panY = 0f
                )
            }
            loadArtworkInternal(newArt, restorePaint = null)
            showToast(strings.toastImported)
        }
    }

    private fun resolveDisplayName(app: Application, uri: Uri): String? {
        return try {
            app.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val raw = cursor.getString(0)
                    raw?.substringBeforeLast('.')?.take(32)
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }

    // Quotes
    fun nextQuote() {
        _uiState.update { it.copy(quoteIndex = (it.quoteIndex + 1) % SerenityCatalog.quotes.size) }
    }

    fun toggleCurrentQuoteFavorite() {
        val state = _uiState.value
        val strings = SerenityCatalog.strings(state.lang)
        val qId = SerenityCatalog.quotes[state.quoteIndex].id
        val wasFav = qId in state.favQuoteIds
        val updated = if (wasFav) state.favQuoteIds - qId else state.favQuoteIds + qId
        _uiState.update { it.copy(favQuoteIds = updated) }
        viewModelScope.launch { repository.saveFavQuotes(updated) }
        showToast(if (wasFav) strings.toastFavRemoved else strings.toastFavAdded)
    }

    // Audio
    fun toggleAudioPlay() {
        if (_uiState.value.isPlayingAudio) {
            pauseAudio()
        } else {
            startAudio()
        }
    }

    fun selectTrack(index: Int, autoPlay: Boolean = true) {
        val count = SerenityCatalog.soundTracks.size
        val safeIdx = ((index % count) + count) % count
        val track = SerenityCatalog.soundTracks[safeIdx]
        _uiState.update {
            it.copy(
                activeTrackIndex = safeIdx,
                trackElapsedSec = 0,
                mixerLevels = track.mix
            )
        }
        syncAudioEngine()
        if (autoPlay) startAudio()
    }

    fun prevTrack() = selectTrack(_uiState.value.activeTrackIndex - 1, autoPlay = _uiState.value.isPlayingAudio)
    fun nextTrack() = selectTrack(_uiState.value.activeTrackIndex + 1, autoPlay = _uiState.value.isPlayingAudio)

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _uiState.update { it.copy(volume = clamped, isMuted = clamped <= 0.01f) }
        syncAudioEngine()
    }

    fun toggleMute() {
        _uiState.update { it.copy(isMuted = !it.isMuted) }
        syncAudioEngine()
    }

    fun setMixerChannel(key: String, value: Float) {
        val updatedMix = _uiState.value.mixerLevels.withKey(key, value)
        _uiState.update { it.copy(mixerLevels = updatedMix) }
        syncAudioEngine()
        if (!_uiState.value.isPlayingAudio && value > 0.05f) {
            startAudio()
        }
    }

    fun stopAllAudio() {
        pauseAudio()
    }

    private fun startAudio() {
        syncAudioEngine()
        audioEngine.start()
        _uiState.update { it.copy(isPlayingAudio = true) }
        trackTimerJob?.cancel()
        trackTimerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val state = _uiState.value
                val track = SerenityCatalog.soundTracks[state.activeTrackIndex]
                val nextSec = (state.trackElapsedSec + 1) % track.durationSec
                _uiState.update { it.copy(trackElapsedSec = nextSec) }
            }
        }
    }

    private fun pauseAudio() {
        audioEngine.stop()
        trackTimerJob?.cancel()
        trackTimerJob = null
        _uiState.update { it.copy(isPlayingAudio = false) }
    }

    private fun syncAudioEngine() {
        val state = _uiState.value
        audioEngine.updateParams(state.volume, state.isMuted, state.mixerLevels)
    }

    // Breathing
    fun selectBreathPattern(patternId: String) {
        val wasRunning = _uiState.value.breathRunning
        stopBreathing()
        _uiState.update { it.copy(breathPatternId = patternId) }
        if (wasRunning) startBreathing()
    }

    fun selectBreathDuration(minutes: Int) {
        val wasRunning = _uiState.value.breathRunning
        stopBreathing()
        _uiState.update { it.copy(breathDurationMin = minutes, breathRemainingSec = minutes * 60) }
        if (wasRunning) startBreathing()
    }

    fun toggleBreathing() {
        if (_uiState.value.breathRunning) stopBreathing() else startBreathing()
    }

    private fun startBreathing() {
        breathJob?.cancel()
        val state = _uiState.value
        val pattern = SerenityCatalog.breathPatterns.find { it.id == state.breathPatternId }
            ?: SerenityCatalog.breathPatterns.first()
        val totalSeconds = state.breathDurationMin * 60

        _uiState.update {
            it.copy(
                breathRunning = true,
                breathRemainingSec = totalSeconds
            )
        }

        breathJob = viewModelScope.launch {
            var remaining = totalSeconds
            var stepIndex = 0

            while (isActive && remaining > 0) {
                val step = pattern.steps[stepIndex]
                val targetScale = when (step.phase) {
                    BreathPhase.INHALE -> 1.18f
                    BreathPhase.HOLD -> _uiState.value.breathTargetScale
                    BreathPhase.EXHALE -> 0.72f
                    BreathPhase.READY -> 0.78f
                }
                val animMs = when (step.phase) {
                    BreathPhase.INHALE, BreathPhase.EXHALE -> step.seconds * 1000
                    else -> 400
                }

                for (secLeft in step.seconds downTo 1) {
                    if (!isActive || remaining <= 0) break
                    _uiState.update {
                        it.copy(
                            breathPhase = step.phase,
                            breathCount = secLeft,
                            breathRemainingSec = remaining,
                            breathTargetScale = targetScale,
                            breathAnimDurationMs = animMs
                        )
                    }
                    delay(1000L)
                    remaining--
                }
                stepIndex = (stepIndex + 1) % pattern.steps.size
            }
            stopBreathing()
        }
    }

    private fun stopBreathing() {
        breathJob?.cancel()
        breathJob = null
        _uiState.update {
            it.copy(
                breathRunning = false,
                breathPhase = BreathPhase.READY,
                breathCount = 0,
                breathRemainingSec = it.breathDurationMin * 60,
                breathTargetScale = 0.78f,
                breathAnimDurationMs = 700
            )
        }
    }

    private fun publishCanvasSnapshot() {
        val snap = coloringEngine.snapshotDisplayBitmap()
        _canvasBitmap.value = snap
        _uiState.update {
            it.copy(
                canUndo = coloringEngine.canUndo,
                canRedo = coloringEngine.canRedo,
                canvasVersion = it.canvasVersion + 1
            )
        }
    }

    private fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2600L)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }
}
