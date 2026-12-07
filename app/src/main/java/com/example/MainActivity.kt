package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SerenityCatalog
import com.example.model.AppLang
import com.example.model.AppTab
import com.example.ui.components.SerenityBackgroundBrush
import com.example.ui.components.SerenityBottomBar
import com.example.ui.components.SerenityHeader
import com.example.ui.components.SerenityToastOverlay
import com.example.ui.screens.ColorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MeditateScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SoundScreen
import com.example.ui.theme.SerenityGlowTheme
import com.example.viewmodel.SerenityViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )
        setContent {
            SerenityGlowApp()
        }
    }
}

@Composable
fun SerenityGlowApp(
    viewModel: SerenityViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val canvasBitmap by viewModel.canvasBitmap.collectAsStateWithLifecycle()
    val strings = SerenityCatalog.strings(state.lang)
    val layoutDirection = if (state.lang == AppLang.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    val importArtworkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importExternalArtwork(uri)
        }
    }

    val launchArtworkPicker = {
        importArtworkLauncher.launch(
            arrayOf("image/png", "image/svg+xml", "image/jpeg", "image/webp")
        )
    }

    BackHandler(enabled = state.activeTab != AppTab.COLOR) {
        viewModel.selectTab(AppTab.COLOR)
    }

    SerenityGlowTheme(useArabicTypography = state.lang == AppLang.AR) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SerenityBackgroundBrush)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.TopCenter)
                        .widthIn(max = 560.dp)
                ) {
                    SerenityHeader(
                        strings = strings,
                        onToggleLanguage = viewModel::toggleLanguage
                    )

                    Crossfade(
                        targetState = state.activeTab,
                        animationSpec = tween(durationMillis = 220),
                        label = "tab_crossfade",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) { tab ->
                        val scrollState = rememberScrollState()
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState)
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            when (tab) {
                                AppTab.HOME -> HomeScreen(
                                    state = state,
                                    strings = strings,
                                    canvasBitmap = canvasBitmap,
                                    onResumeColoring = { viewModel.selectTab(AppTab.COLOR) },
                                    onSelectArtwork = { artId ->
                                        viewModel.selectArtwork(artId, navigateToColor = true)
                                    },
                                    onImportClick = launchArtworkPicker,
                                    onToggleQuoteFav = viewModel::toggleCurrentQuoteFavorite,
                                    onNextQuote = viewModel::nextQuote
                                )

                                AppTab.COLOR -> ColorScreen(
                                    state = state,
                                    strings = strings,
                                    canvasBitmap = canvasBitmap,
                                    onSelectArtwork = { viewModel.selectArtwork(it, navigateToColor = false) },
                                    onUndo = viewModel::undo,
                                    onRedo = viewModel::redo,
                                    onSaveToProfile = viewModel::saveCurrentArtworkToProfile,
                                    onExportPng = viewModel::exportCurrentArtworkPng,
                                    onToggleFocus = viewModel::toggleFocusMode,
                                    onAdjustZoom = viewModel::adjustZoom,
                                    onResetZoom = viewModel::resetZoom,
                                    onSetZoomAndPan = viewModel::setZoomAndPan,
                                    onCanvasTapOrStart = viewModel::onCanvasTapOrStart,
                                    onCanvasMove = viewModel::onCanvasMove,
                                    onCanvasEnd = viewModel::onCanvasEnd,
                                    onCanvasCancel = viewModel::onCanvasCancel,
                                    onSelectColor = viewModel::selectColor,
                                    onSelectPalette = viewModel::selectPalette,
                                    onSelectMode = viewModel::selectMode,
                                    onSelectBrush = viewModel::selectBrush,
                                    onSetBrushSize = viewModel::setBrushSize,
                                    onSetBrushFlow = viewModel::setBrushFlow,
                                    onTogglePaperTexture = viewModel::togglePaperTexture,
                                    onToggleToolPanel = viewModel::toggleToolPanel,
                                    onTogglePanZoom = viewModel::togglePanZoomMode,
                                    onToggleEyedropper = viewModel::toggleEyedropper,
                                    onClearCanvas = viewModel::clearCanvas,
                                    onImportClick = launchArtworkPicker,
                                    onToggleAudioPlay = viewModel::toggleAudioPlay,
                                    onPrevTrack = viewModel::prevTrack,
                                    onNextTrack = viewModel::nextTrack,
                                    onToggleMute = viewModel::toggleMute,
                                    onVolumeChange = viewModel::setVolume,
                                    onToggleQuoteFav = viewModel::toggleCurrentQuoteFavorite,
                                    onNextQuote = viewModel::nextQuote
                                )

                                AppTab.MEDITATE -> MeditateScreen(
                                    state = state,
                                    strings = strings,
                                    onSelectPattern = viewModel::selectBreathPattern,
                                    onSelectDuration = viewModel::selectBreathDuration,
                                    onToggleBreathing = viewModel::toggleBreathing
                                )

                                AppTab.SOUND -> SoundScreen(
                                    state = state,
                                    strings = strings,
                                    onSelectTrack = { viewModel.selectTrack(it, autoPlay = true) },
                                    onToggleAudioPlay = viewModel::toggleAudioPlay,
                                    onStopAllAudio = viewModel::stopAllAudio,
                                    onSetMixerChannel = viewModel::setMixerChannel
                                )

                                AppTab.PROFILE -> ProfileScreen(
                                    state = state,
                                    strings = strings,
                                    onOpenSavedArtwork = viewModel::openSavedArtwork,
                                    onExportSavedArtwork = viewModel::exportSavedArtworkPng,
                                    onDeleteSavedArtwork = viewModel::deleteSavedArtwork,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onImportClick = launchArtworkPicker
                                )
                            }

                            Spacer(
                                modifier = Modifier
                                    .navigationBarsPadding()
                                    .height(92.dp)
                            )
                        }
                    }
                }

                SerenityBottomBar(
                    activeTab = state.activeTab,
                    strings = strings,
                    onSelectTab = viewModel::selectTab,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                SerenityToastOverlay(
                    message = state.toastMessage,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
