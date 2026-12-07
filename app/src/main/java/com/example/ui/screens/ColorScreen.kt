package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SerenityCatalog
import com.example.data.SerenityStrings
import com.example.engine.ColoringEngine
import com.example.model.BrushType
import com.example.model.ColoringMode
import com.example.ui.components.AmbientMiniPlayer
import com.example.ui.components.CustomColorPickerDialog
import com.example.ui.components.GlassCard
import com.example.ui.components.QuoteCard
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.WarmDanger
import com.example.viewmodel.SerenityUiState
import kotlin.math.roundToInt

@Composable
fun ColorScreen(
    state: SerenityUiState,
    strings: SerenityStrings,
    canvasBitmap: Bitmap?,
    onSelectArtwork: (String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSaveToProfile: () -> Unit,
    onExportPng: () -> Unit,
    onToggleFocus: () -> Unit,
    onAdjustZoom: (Float) -> Unit,
    onResetZoom: () -> Unit,
    onSetZoomAndPan: (Float, Float, Float, Float) -> Unit,
    onCanvasTapOrStart: (Float, Float) -> Unit,
    onCanvasMove: (Float, Float) -> Unit,
    onCanvasEnd: () -> Unit,
    onCanvasCancel: () -> Unit,
    onSelectColor: (Long) -> Unit,
    onSelectPalette: (String) -> Unit,
    onSelectMode: (ColoringMode) -> Unit,
    onSelectBrush: (BrushType) -> Unit,
    onSetBrushSize: (Float) -> Unit,
    onSetBrushFlow: (Int) -> Unit,
    onTogglePaperTexture: () -> Unit,
    onToggleToolPanel: () -> Unit,
    onTogglePanZoom: () -> Unit,
    onToggleEyedropper: () -> Unit,
    onClearCanvas: () -> Unit,
    onImportClick: () -> Unit,
    onToggleAudioPlay: () -> Unit,
    onPrevTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onToggleMute: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleQuoteFav: () -> Unit,
    onNextQuote: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showColorPicker by remember { mutableStateOf(false) }
    var artworkMenuExpanded by remember { mutableStateOf(false) }

    val activePalette = remember(state.activePaletteId) {
        SerenityCatalog.palettes.find { it.id == state.activePaletteId }
            ?: SerenityCatalog.palettes.first()
    }
    val activeTrack = SerenityCatalog.soundTracks[state.activeTrackIndex]
    val activeQuote = SerenityCatalog.quotes[state.quoteIndex]

    val modeBadgeLabel = when {
        state.eyedropperActive -> strings.modeEyedropper
        state.panZoomMode -> strings.modePan
        state.activeMode == ColoringMode.TAP_TO_FILL -> strings.modeFill
        state.activeMode == ColoringMode.FREEHAND -> strings.modeFree
        else -> strings.modeStay
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Main Coloring Studio Card
        GlassCard(contentPadding = 12.dp) {
            // Top bar: Artwork selector + Undo/Redo/Save/Export/Focus
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        onClick = { artworkMenuExpanded = true },
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFF6F2EC),
                        border = BorderStroke(1.dp, Color(0xFFE7E0D6)),
                        modifier = Modifier.testTag("artwork_selector_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = state.activeArtwork.title.resolve(state.lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = "Select artwork",
                                tint = InkSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = artworkMenuExpanded,
                        onDismissRequest = { artworkMenuExpanded = false }
                    ) {
                        state.artworks.forEach { art ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = art.title.resolve(state.lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (art.id == state.activeArtworkId) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    artworkMenuExpanded = false
                                    onSelectArtwork(art.id)
                                },
                                trailingIcon = if (art.id == state.activeArtworkId) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = AccentBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else null
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    StudioMiniIconBtn(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        desc = "Undo",
                        enabled = state.canUndo,
                        testTag = "canvas_undo_button",
                        onClick = onUndo
                    )
                    StudioMiniIconBtn(
                        icon = Icons.AutoMirrored.Rounded.Redo,
                        desc = "Redo",
                        enabled = state.canRedo,
                        testTag = "canvas_redo_button",
                        onClick = onRedo
                    )
                    StudioMiniIconBtn(
                        icon = Icons.Rounded.BookmarkBorder,
                        desc = "Save to profile",
                        testTag = "canvas_save_button",
                        onClick = onSaveToProfile
                    )
                    StudioMiniIconBtn(
                        icon = Icons.Rounded.Download,
                        desc = "Export PNG",
                        testTag = "canvas_export_button",
                        onClick = onExportPng
                    )
                    StudioMiniIconBtn(
                        icon = if (state.focusMode) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                        desc = if (state.focusMode) strings.focusExit else strings.focusEnter,
                        active = state.focusMode,
                        testTag = "canvas_focus_button",
                        onClick = onToggleFocus
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive 1:1 Coloring Canvas Viewport
            ColoringCanvasViewport(
                canvasBitmap = canvasBitmap,
                canvasVersion = state.canvasVersion,
                zoomScale = state.zoomScale,
                panX = state.panX,
                panY = state.panY,
                panZoomMode = state.panZoomMode,
                activeMode = state.activeMode,
                eyedropperActive = state.eyedropperActive,
                modeBadgeLabel = modeBadgeLabel,
                onTogglePanZoom = onTogglePanZoom,
                onAdjustZoom = onAdjustZoom,
                onResetZoom = onResetZoom,
                onSetZoomAndPan = onSetZoomAndPan,
                onTapOrStart = onCanvasTapOrStart,
                onMove = onCanvasMove,
                onEnd = onCanvasEnd,
                onCancel = onCanvasCancel
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Color & Quick Tool Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Rainbow custom color wheel
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .shadow(3.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(
                                    Color(0xFFFF8A8A),
                                    Color(0xFFF6D365),
                                    Color(0xFF96E6A1),
                                    Color(0xFF84FAB0),
                                    Color(0xFF8FD3F4),
                                    Color(0xFFC4B5FD),
                                    Color(0xFFF9A8D4),
                                    Color(0xFFFF8A8A)
                                )
                            )
                        )
                        .border(2.5.dp, Color.White, CircleShape)
                        .clickable { showColorPicker = true }
                        .testTag("custom_color_wheel_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(state.activeColor))
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                }

                // Eyedropper button
                StudioMiniIconBtn(
                    icon = Icons.Rounded.Colorize,
                    desc = strings.modeEyedropper,
                    active = state.eyedropperActive,
                    testTag = "eyedropper_button",
                    onClick = onToggleEyedropper
                )

                // Horizontal Swatch Strip
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    activePalette.colors.forEachIndexed { idx, colorLong ->
                        val selected = state.activeColor == colorLong && state.activeBrush != BrushType.ERASER
                        Box(
                            modifier = Modifier
                                .size(if (selected) 32.dp else 28.dp)
                                .clip(CircleShape)
                                .background(Color(colorLong))
                                .border(
                                    width = if (selected) 2.5.dp else 2.dp,
                                    color = if (selected) InkPrimary else Color.White,
                                    shape = CircleShape
                                )
                                .clickable { onSelectColor(colorLong) }
                                .testTag("color_swatch_$idx")
                        )
                    }
                }

                // Tool Drawer Toggle & Pan/Zoom Toggle
                StudioMiniIconBtn(
                    icon = Icons.Rounded.Tune,
                    desc = "Studio tools",
                    active = state.toolPanelOpen,
                    testTag = "studio_tools_toggle",
                    onClick = onToggleToolPanel
                )
                StudioMiniIconBtn(
                    icon = Icons.Rounded.OpenWith,
                    desc = strings.modePan,
                    active = state.panZoomMode,
                    testTag = "pan_zoom_toggle",
                    onClick = onTogglePanZoom
                )
            }

            // Expandable Studio Tool Panel
            AnimatedVisibility(
                visible = state.toolPanelOpen,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                StudioToolPanel(
                    state = state,
                    strings = strings,
                    onSelectPalette = onSelectPalette,
                    onSelectMode = onSelectMode,
                    onSelectBrush = onSelectBrush,
                    onSetBrushSize = onSetBrushSize,
                    onSetBrushFlow = onSetBrushFlow,
                    onTogglePaperTexture = onTogglePaperTexture,
                    onClearCanvas = onClearCanvas,
                    onImportClick = onImportClick
                )
            }
        }

        // Ambient Mini-Player & Daily Quote (hidden during Focus Mode)
        AnimatedVisibility(
            visible = !state.focusMode,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AmbientMiniPlayer(
                    strings = strings,
                    track = activeTrack,
                    lang = state.lang,
                    isPlaying = state.isPlayingAudio,
                    isMuted = state.isMuted,
                    volume = state.volume,
                    elapsedSec = state.trackElapsedSec,
                    onTogglePlay = onToggleAudioPlay,
                    onPrevTrack = onPrevTrack,
                    onNextTrack = onNextTrack,
                    onToggleMute = onToggleMute,
                    onVolumeChange = onVolumeChange
                )

                QuoteCard(
                    heading = strings.quoteHeading,
                    quote = activeQuote,
                    lang = state.lang,
                    isFavorite = activeQuote.id in state.favQuoteIds,
                    onToggleFavorite = onToggleQuoteFav,
                    onNextQuote = onNextQuote
                )
            }
        }
    }

    if (showColorPicker) {
        CustomColorPickerDialog(
            initialColor = state.activeColor,
            strings = strings,
            onDismiss = { showColorPicker = false },
            onApplyColor = { color ->
                onSelectColor(color)
                showColorPicker = false
            }
        )
    }
}

@Composable
private fun ColoringCanvasViewport(
    canvasBitmap: Bitmap?,
    canvasVersion: Long,
    zoomScale: Float,
    panX: Float,
    panY: Float,
    panZoomMode: Boolean,
    activeMode: ColoringMode,
    eyedropperActive: Boolean,
    modeBadgeLabel: String,
    onTogglePanZoom: () -> Unit,
    onAdjustZoom: (Float) -> Unit,
    onResetZoom: () -> Unit,
    onSetZoomAndPan: (Float, Float, Float, Float) -> Unit,
    onTapOrStart: (Float, Float) -> Unit,
    onMove: (Float, Float) -> Unit,
    onEnd: () -> Unit,
    onCancel: () -> Unit
) {
    val latestZoom by rememberUpdatedState(zoomScale)
    val latestPanX by rememberUpdatedState(panX)
    val latestPanY by rememberUpdatedState(panY)
    val latestPanMode by rememberUpdatedState(panZoomMode)
    val latestActiveMode by rememberUpdatedState(activeMode)
    val latestEyedropper by rememberUpdatedState(eyedropperActive)
    val latestOnStart by rememberUpdatedState(onTapOrStart)
    val latestOnMove by rememberUpdatedState(onMove)
    val latestOnEnd by rememberUpdatedState(onEnd)
    val latestOnCancel by rememberUpdatedState(onCancel)
    val latestOnZoomPan by rememberUpdatedState(onSetZoomAndPan)

    var boxSize by remember { mutableStateOf(IntSize(1, 1)) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFFFFCF7))
            .border(1.dp, Color(0xFFECE5DA), RoundedCornerShape(18.dp))
            .clipToBounds()
            .onSizeChanged { boxSize = it }
            .testTag("coloring_canvas_viewport")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()

                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val h = size.height.toFloat().coerceAtLeast(1f)
                    val touchSlopPx = viewConfiguration.touchSlop

                    // Track zoom/pan locally within the gesture so rapid 60-120Hz frames
                    // never drop deltas while waiting for Compose recomposition.
                    var curZoom = latestZoom
                    var curPanX = latestPanX
                    var curPanY = latestPanY

                    fun clampPan(z: Float, px: Float, py: Float): Pair<Float, Float> {
                        if (z <= 1.01f) return 0f to 0f
                        val maxPanX = ((z - 1f) * w) / 2f
                        val maxPanY = ((z - 1f) * h) / 2f
                        return px.coerceIn(-maxPanX, maxPanX) to py.coerceIn(-maxPanY, maxPanY)
                    }

                    fun mapToCanvas(pos: Offset): Pair<Float, Float> {
                        val cx = (pos.x - w / 2f - curPanX) / curZoom + w / 2f
                        val cy = (pos.y - h / 2f - curPanY) / curZoom + h / 2f
                        return (cx / w * ColoringEngine.SIZE) to (cy / h * ColoringEngine.SIZE)
                    }

                    val downPos = down.position
                    val deferTapToFill =
                        !latestPanMode &&
                            !latestEyedropper &&
                            latestActiveMode == ColoringMode.TAP_TO_FILL &&
                            curZoom > 1.01f

                    var drawingStarted = false
                    var multiTouchActive = false
                    var draggingAsPan = latestPanMode
                    var movedBeyondSlop = false

                    if (!latestPanMode && !deferTapToFill) {
                        val (cx, cy) = mapToCanvas(downPos)
                        latestOnStart(cx, cy)
                        drawingStarted = true
                    }

                    while (true) {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.isEmpty()) {
                            if (deferTapToFill && !movedBeyondSlop && !multiTouchActive) {
                                val (cx, cy) = mapToCanvas(downPos)
                                latestOnStart(cx, cy)
                            } else if (drawingStarted && !multiTouchActive) {
                                latestOnEnd()
                            }
                            break
                        }

                        if (pressed.size >= 2) {
                            if (drawingStarted) {
                                latestOnCancel()
                                drawingStarted = false
                            }
                            multiTouchActive = true
                            movedBeyondSlop = true
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val centroid = event.calculateCentroid(useCurrent = false)
                            if (zoomChange != 1f || panChange != Offset.Zero) {
                                val nextZoom = (curZoom * zoomChange).coerceIn(1f, 4f)
                                val scaleRatio = if (curZoom > 0f) nextZoom / curZoom else 1f
                                val rawPanX: Float
                                val rawPanY: Float
                                if (centroid != Offset.Unspecified) {
                                    val cx = centroid.x - w / 2f
                                    val cy = centroid.y - h / 2f
                                    rawPanX = (curPanX - cx) * scaleRatio + cx + panChange.x
                                    rawPanY = (curPanY - cy) * scaleRatio + cy + panChange.y
                                } else {
                                    rawPanX = curPanX + panChange.x
                                    rawPanY = curPanY + panChange.y
                                }
                                val (clampedX, clampedY) = clampPan(nextZoom, rawPanX, rawPanY)
                                curZoom = nextZoom
                                curPanX = clampedX
                                curPanY = clampedY
                                latestOnZoomPan(curZoom, curPanX, curPanY, w)
                            }
                            event.changes.forEach { it.consume() }
                        } else if (!multiTouchActive) {
                            val change = pressed.first()
                            val delta = change.position - change.previousPosition

                            if (deferTapToFill && !draggingAsPan) {
                                val totalDist = (change.position - downPos).getDistance()
                                if (totalDist > touchSlopPx) {
                                    movedBeyondSlop = true
                                    draggingAsPan = true
                                }
                            }

                            if (draggingAsPan) {
                                if (delta != Offset.Zero && curZoom > 1.01f) {
                                    val (clampedX, clampedY) = clampPan(
                                        curZoom,
                                        curPanX + delta.x,
                                        curPanY + delta.y
                                    )
                                    curPanX = clampedX
                                    curPanY = clampedY
                                    latestOnZoomPan(curZoom, curPanX, curPanY, w)
                                }
                            } else if (drawingStarted && change.positionChanged()) {
                                val (cx, cy) = mapToCanvas(change.position)
                                latestOnMove(cx, cy)
                            }
                            change.consume()
                        } else {
                            // Remaining single finger after lifting one finger from 2-finger gesture:
                            // allow seamless continued panning if zoomed in!
                            val change = pressed.first()
                            val delta = change.position - change.previousPosition
                            if (delta != Offset.Zero && curZoom > 1.01f) {
                                val (clampedX, clampedY) = clampPan(
                                    curZoom,
                                    curPanX + delta.x,
                                    curPanY + delta.y
                                )
                                curPanX = clampedX
                                curPanY = clampedY
                                latestOnZoomPan(curZoom, curPanX, curPanY, w)
                            }
                            change.consume()
                        }
                    }
                }
            }
    ) {
        val imageBitmap = remember(canvasBitmap, canvasVersion) {
            canvasBitmap?.asImageBitmap()
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoomScale
                    scaleY = zoomScale
                    translationX = panX
                    translationY = panY
                }
        ) {
            if (imageBitmap != null) {
                drawImage(
                    image = imageBitmap,
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
                )
            }
        }

        // Mode indicator badge (top-start)
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.9f),
            border = BorderStroke(1.dp, Color(0xFFEAE3D8)),
            shadowElevation = 2.dp
        ) {
            Text(
                text = modeBadgeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = InkPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        // Floating Zoom & Pan Pill (bottom-end)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, Color(0xFFEAE3D8)),
            shadowElevation = 3.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (zoomScale > 1.01f) {
                    Surface(
                        onClick = onTogglePanZoom,
                        shape = CircleShape,
                        color = if (panZoomMode) AccentBlueSoft else Color.Transparent,
                        border = if (panZoomMode) BorderStroke(1.dp, AccentBlue) else null,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("zoom_pill_pan_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.OpenWith,
                                contentDescription = "Pan drawing",
                                tint = if (panZoomMode) AccentBlue else InkPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                IconButton(
                    onClick = { onAdjustZoom(-0.35f) },
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("zoom_out_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Zoom out",
                        tint = InkPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "${(zoomScale * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkPrimary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                IconButton(
                    onClick = { onAdjustZoom(0.35f) },
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("zoom_in_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Zoom in",
                        tint = InkPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(
                    onClick = onResetZoom,
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("zoom_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CenterFocusStrong,
                        contentDescription = "Reset zoom",
                        tint = InkSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioToolPanel(
    state: SerenityUiState,
    strings: SerenityStrings,
    onSelectPalette: (String) -> Unit,
    onSelectMode: (ColoringMode) -> Unit,
    onSelectBrush: (BrushType) -> Unit,
    onSetBrushSize: (Float) -> Unit,
    onSetBrushFlow: (Int) -> Unit,
    onTogglePaperTexture: () -> Unit,
    onClearCanvas: () -> Unit,
    onImportClick: () -> Unit
) {
    val flowLabel = when (state.activeBrush) {
        BrushType.WATERCOLOR -> strings.lblWater
        BrushType.OIL -> strings.lblSmudge
        else -> strings.lblOpacity
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalDivider(color = Color(0xFFECE6DE))

        // Curated Palette Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.paletteLabel,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary
            )
            SerenityCatalog.palettes.forEach { pal ->
                val active = pal.id == state.activePaletteId
                Surface(
                    onClick = { onSelectPalette(pal.id) },
                    shape = CircleShape,
                    color = if (active) AccentBlueSoft else Color(0xFFF6F2EC),
                    border = BorderStroke(1.dp, if (active) AccentBlue else Color(0xFFE7E0D6)),
                    modifier = Modifier.testTag("palette_chip_${pal.id}")
                ) {
                    Text(
                        text = pal.name.resolve(state.lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // 3 Coloring Modes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ModePill(
                label = strings.modeStay,
                icon = Icons.Rounded.AutoFixHigh,
                selected = state.activeMode == ColoringMode.STAY_IN_LINES && !state.panZoomMode,
                testTag = "mode_stay_in_lines",
                onClick = { onSelectMode(ColoringMode.STAY_IN_LINES) },
                modifier = Modifier.weight(1f)
            )
            ModePill(
                label = strings.modeFill,
                icon = Icons.Rounded.FormatColorFill,
                selected = state.activeMode == ColoringMode.TAP_TO_FILL && !state.panZoomMode,
                testTag = "mode_tap_to_fill",
                onClick = { onSelectMode(ColoringMode.TAP_TO_FILL) },
                modifier = Modifier.weight(1f)
            )
            ModePill(
                label = strings.modeFree,
                icon = Icons.Rounded.Gesture,
                selected = state.activeMode == ColoringMode.FREEHAND && !state.panZoomMode,
                testTag = "mode_freehand",
                onClick = { onSelectMode(ColoringMode.FREEHAND) },
                modifier = Modifier.weight(1f)
            )
        }

        // 5 Realistic Brushes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            BrushChip(
                label = strings.brushPencil,
                icon = Icons.Rounded.Edit,
                selected = state.activeBrush == BrushType.PENCIL,
                testTag = "brush_pencil",
                onClick = { onSelectBrush(BrushType.PENCIL) },
                modifier = Modifier.weight(1f)
            )
            BrushChip(
                label = strings.brushWatercolor,
                icon = Icons.Rounded.WaterDrop,
                selected = state.activeBrush == BrushType.WATERCOLOR,
                testTag = "brush_watercolor",
                onClick = { onSelectBrush(BrushType.WATERCOLOR) },
                modifier = Modifier.weight(1f)
            )
            BrushChip(
                label = strings.brushOil,
                icon = Icons.Rounded.Brush,
                selected = state.activeBrush == BrushType.OIL,
                testTag = "brush_oil",
                onClick = { onSelectBrush(BrushType.OIL) },
                modifier = Modifier.weight(1f)
            )
            BrushChip(
                label = strings.brushMarker,
                icon = Icons.Rounded.Create,
                selected = state.activeBrush == BrushType.MARKER,
                testTag = "brush_marker",
                onClick = { onSelectBrush(BrushType.MARKER) },
                modifier = Modifier.weight(1f)
            )
            BrushChip(
                label = strings.brushEraser,
                icon = Icons.Rounded.DeleteOutline,
                selected = state.activeBrush == BrushType.ERASER,
                testTag = "brush_eraser",
                onClick = { onSelectBrush(BrushType.ERASER) },
                modifier = Modifier.weight(1f)
            )
        }

        // Size & Flow Sliders
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.lblSize, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    Text("${state.brushSize.roundToInt()}", style = MaterialTheme.typography.labelSmall, color = InkPrimary)
                }
                Slider(
                    value = state.brushSize,
                    onValueChange = onSetBrushSize,
                    valueRange = 4f..64f,
                    modifier = Modifier.testTag("brush_size_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = AccentBlue,
                        activeTrackColor = AccentBlue,
                        inactiveTrackColor = Color(0xFFE7E2DA)
                    )
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(flowLabel, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    Text("${state.brushFlow}%", style = MaterialTheme.typography.labelSmall, color = InkPrimary)
                }
                Slider(
                    value = state.brushFlow.toFloat(),
                    onValueChange = { onSetBrushFlow(it.roundToInt()) },
                    valueRange = 15f..100f,
                    modifier = Modifier.testTag("brush_flow_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = AccentBlue,
                        activeTrackColor = AccentBlue,
                        inactiveTrackColor = Color(0xFFE7E2DA)
                    )
                )
            }
        }

        // Paper grain toggle + Clear + Import
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Switch(
                    checked = state.paperTexture,
                    onCheckedChange = { onTogglePaperTexture() },
                    modifier = Modifier.testTag("paper_texture_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AccentBlue
                    )
                )
                Text(
                    text = strings.paperTexture,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    onClick = onClearCanvas,
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFDF2F2),
                    border = BorderStroke(1.dp, Color(0xFFF3D4D4)),
                    modifier = Modifier.testTag("clear_canvas_button")
                ) {
                    Text(
                        text = strings.clearCanvas,
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmDanger,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
                Surface(
                    onClick = onImportClick,
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF6F2EC),
                    border = BorderStroke(1.dp, Color(0xFFE7E0D6)),
                    modifier = Modifier.testTag("import_artwork_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = strings.importBtn,
                            tint = InkPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = strings.importBtn,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioMiniIconBtn(
    icon: ImageVector,
    desc: String,
    testTag: String,
    enabled: Boolean = true,
    active: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(34.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(11.dp),
        color = if (active) AccentBlueSoft else Color.White.copy(alpha = if (enabled) 0.92f else 0.55f),
        border = BorderStroke(1.dp, if (active) AccentBlue else Color(0xFFE7E1D9))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = desc,
                tint = when {
                    !enabled -> InkMuted.copy(alpha = 0.45f)
                    active -> InkPrimary
                    else -> InkPrimary
                },
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun ModePill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) AccentBlueSoft else Color(0xFFF6F3EE),
        border = BorderStroke(1.dp, if (selected) AccentBlue else Color(0xFFE7E1D8))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = InkPrimary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BrushChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) AccentBlueSoft else Color.White.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, if (selected) AccentBlue else Color(0xFFE7E1D8))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = InkPrimary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
