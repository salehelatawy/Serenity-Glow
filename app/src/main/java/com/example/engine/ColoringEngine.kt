package com.example.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.model.ArtworkItem
import com.example.model.BrushType
import com.example.model.ColoringMode
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class ColoringEngine {
    companion object {
        const val SIZE = ArtworkRenderer.CANVAS_SIZE
        private const val PIXEL_COUNT = SIZE * SIZE
        private const val MAX_UNDO = 16
    }

    private val paperBitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
    private val paintBitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
    private val liveBitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
    private val maskBitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
    private val tempBitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
    private val lineBitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
    private val displayBitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)

    private val paintCanvas = Canvas(paintBitmap)
    private val liveCanvas = Canvas(liveBitmap)
    private val tempCanvas = Canvas(tempBitmap)
    private val displayCanvas = Canvas(displayBitmap)

    private val boundaryMap = ByteArray(PIXEL_COUNT)
    private val paperGrain = FloatArray(PIXEL_COUNT)
    private val bfsQueue = IntArray(PIXEL_COUNT)
    private val pixelBuffer = IntArray(PIXEL_COUNT)

    private val undoStack = ArrayDeque<Bitmap>()
    private val redoStack = ArrayDeque<Bitmap>()

    private val copyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val multiplyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.MULTIPLY)
    }
    private val dstInPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
    }
    private val dstOutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
    }
    private val dabPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private var isDrawing = false
    private var hasActiveMask = false
    private var lastX = 0f
    private var lastY = 0f
    private var oilR = 0f
    private var oilG = 0f
    private var oilB = 0f

    val canUndo: Boolean get() = undoStack.size > 1
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    init {
        generatePaperTexture()
    }

    private fun generatePaperTexture() {
        val pixels = IntArray(PIXEL_COUNT)
        val rng = Random(1337)
        for (i in 0 until PIXEL_COUNT) {
            val n = ((rng.nextFloat() - 0.5f) * 14f).roundToInt()
            paperGrain[i] = 0.5f + rng.nextFloat() * 0.5f
            val r = (254 + n).coerceIn(236, 255)
            val g = (252 + n).coerceIn(234, 255)
            val b = (247 + n).coerceIn(228, 255)
            pixels[i] = Color.argb(255, r, g, b)
        }
        paperBitmap.setPixels(pixels, 0, SIZE, 0, 0, SIZE, SIZE)
    }

    @Synchronized
    fun loadArtwork(artwork: ArtworkItem, restorePaint: Bitmap? = null, paperTexture: Boolean = true) {
        val renderedLines = ArtworkRenderer.renderArtworkBitmap(artwork, SIZE)
        val lineCanvas = Canvas(lineBitmap)
        // Must fill with opaque WHITE (alpha = 255) so PorterDuff.Mode.MULTIPLY
        // leaves unpainted/non-line areas untouched instead of multiplying alpha by 0.
        lineCanvas.drawColor(Color.WHITE)
        lineCanvas.drawBitmap(renderedLines, 0f, 0f, null)
        renderedLines.recycle()

        buildBoundaryMap()

        paintCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        liveCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        if (restorePaint != null) {
            paintCanvas.drawBitmap(restorePaint, null, RectF(0f, 0f, SIZE.toFloat(), SIZE.toFloat()), null)
        }

        clearHistory()
        pushUndoSnapshot()
        rebuildDisplay(paperTexture, BrushType.PENCIL)
    }

    private fun buildBoundaryMap() {
        lineBitmap.getPixels(pixelBuffer, 0, SIZE, 0, 0, SIZE, SIZE)
        for (i in 0 until PIXEL_COUNT) {
            val px = pixelBuffer[i]
            val a = Color.alpha(px)
            val lum = 0.299f * Color.red(px) + 0.587f * Color.green(px) + 0.114f * Color.blue(px)
            boundaryMap[i] = if (a > 110 && lum < 155f) 1 else 0
        }
    }

    private fun clearHistory() {
        undoStack.forEach { it.recycle() }
        undoStack.clear()
        redoStack.forEach { it.recycle() }
        redoStack.clear()
    }

    private fun pushUndoSnapshot() {
        undoStack.addLast(paintBitmap.copy(Bitmap.Config.ARGB_8888, false))
        while (undoStack.size > MAX_UNDO) {
            undoStack.removeFirst().recycle()
        }
        redoStack.forEach { it.recycle() }
        redoStack.clear()
    }

    @Synchronized
    fun undo(paperTexture: Boolean): Boolean {
        if (undoStack.size <= 1) return false
        val current = undoStack.removeLast()
        redoStack.addLast(current)
        val prev = undoStack.last()
        paintCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        paintCanvas.drawBitmap(prev, 0f, 0f, null)
        rebuildDisplay(paperTexture, BrushType.PENCIL)
        return true
    }

    @Synchronized
    fun redo(paperTexture: Boolean): Boolean {
        if (redoStack.isEmpty()) return false
        val next = redoStack.removeLast()
        undoStack.addLast(next)
        paintCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        paintCanvas.drawBitmap(next, 0f, 0f, null)
        rebuildDisplay(paperTexture, BrushType.PENCIL)
        return true
    }

    @Synchronized
    fun clearPaint(paperTexture: Boolean) {
        paintCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        liveCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        pushUndoSnapshot()
        rebuildDisplay(paperTexture, BrushType.PENCIL)
    }

    @Synchronized
    fun sampleColorAt(x: Float, y: Float): Long? {
        val px = x.toInt().coerceIn(0, SIZE - 1)
        val py = y.toInt().coerceIn(0, SIZE - 1)
        val argb = paintBitmap.getPixel(px, py)
        if (Color.alpha(argb) < 20) return null
        return Color.argb(255, Color.red(argb), Color.green(argb), Color.blue(argb)).toLong() and 0xFFFFFFFFL
    }

    @Synchronized
    fun applyTapToFill(
        x: Float,
        y: Float,
        colorArgb: Int,
        brush: BrushType,
        flowPercent: Int,
        paperTexture: Boolean
    ): Boolean {
        val visited = computeRegionMask(x, y) ?: return false
        paintBitmap.getPixels(pixelBuffer, 0, SIZE, 0, 0, SIZE, SIZE)

        val isEraser = brush == BrushType.ERASER
        val alpha = (flowPercent / 100f).coerceIn(0.15f, 1f)
        val sr = Color.red(colorArgb)
        val sg = Color.green(colorArgb)
        val sb = Color.blue(colorArgb)

        for (i in 0 until PIXEL_COUNT) {
            if (visited[i].toInt() == 0) continue
            if (isEraser) {
                pixelBuffer[i] = Color.TRANSPARENT
            } else {
                val grain = if (paperTexture) (0.93f + paperGrain[i] * 0.1f) else 1f
                val nr = (sr * grain).roundToInt().coerceIn(0, 255)
                val ng = (sg * grain).roundToInt().coerceIn(0, 255)
                val nb = (sb * grain).roundToInt().coerceIn(0, 255)
                val existing = pixelBuffer[i]
                val exA = Color.alpha(existing)
                if (alpha >= 0.98f || exA == 0) {
                    pixelBuffer[i] = Color.argb((alpha * 255f).roundToInt(), nr, ng, nb)
                } else {
                    val outR = (nr * alpha + Color.red(existing) * (1f - alpha)).roundToInt().coerceIn(0, 255)
                    val outG = (ng * alpha + Color.green(existing) * (1f - alpha)).roundToInt().coerceIn(0, 255)
                    val outB = (nb * alpha + Color.blue(existing) * (1f - alpha)).roundToInt().coerceIn(0, 255)
                    val outA = (exA + (255 - exA) * alpha).roundToInt().coerceIn(0, 255)
                    pixelBuffer[i] = Color.argb(outA, outR, outG, outB)
                }
            }
        }

        paintBitmap.setPixels(pixelBuffer, 0, SIZE, 0, 0, SIZE, SIZE)
        pushUndoSnapshot()
        rebuildDisplay(paperTexture, brush)
        return true
    }

    @Synchronized
    fun startStroke(
        x: Float,
        y: Float,
        mode: ColoringMode,
        brush: BrushType,
        colorArgb: Int,
        brushSize: Float,
        flowPercent: Int,
        paperTexture: Boolean
    ): Boolean {
        hasActiveMask = false
        if (mode == ColoringMode.STAY_IN_LINES) {
            val mask = computeRegionMask(x, y) ?: return false
            paintMaskBitmap(mask)
            hasActiveMask = true
        }
        isDrawing = true
        lastX = x
        lastY = y
        oilR = Color.red(colorArgb).toFloat()
        oilG = Color.green(colorArgb).toFloat()
        oilB = Color.blue(colorArgb).toFloat()

        liveCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        drawBrushDab(x, y, x, y, brush, colorArgb, brushSize, flowPercent, paperTexture)
        rebuildDisplay(paperTexture, brush)
        return true
    }

    @Synchronized
    fun moveStroke(
        x: Float,
        y: Float,
        brush: BrushType,
        colorArgb: Int,
        brushSize: Float,
        flowPercent: Int,
        paperTexture: Boolean
    ) {
        if (!isDrawing) return
        val dist = hypot((x - lastX).toDouble(), (y - lastY).toDouble()).toFloat()
        val step = max(2f, brushSize * if (brush == BrushType.WATERCOLOR) 0.25f else 0.18f)
        val steps = max(1, ceil(dist / step).toInt())
        for (i in 1..steps) {
            val t = i.toFloat() / steps
            val ix = lastX + (x - lastX) * t
            val iy = lastY + (y - lastY) * t
            drawBrushDab(ix, iy, lastX, lastY, brush, colorArgb, brushSize, flowPercent, paperTexture)
        }
        lastX = x
        lastY = y
        rebuildDisplay(paperTexture, brush)
    }

    @Synchronized
    fun endStroke(brush: BrushType, paperTexture: Boolean): Boolean {
        if (!isDrawing) return false
        tempCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        tempCanvas.drawBitmap(liveBitmap, 0f, 0f, copyPaint)
        if (hasActiveMask) {
            tempCanvas.drawBitmap(maskBitmap, 0f, 0f, dstInPaint)
        }

        if (brush == BrushType.ERASER) {
            paintCanvas.drawBitmap(tempBitmap, 0f, 0f, dstOutPaint)
        } else {
            paintCanvas.drawBitmap(tempBitmap, 0f, 0f, copyPaint)
        }

        liveCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        isDrawing = false
        hasActiveMask = false
        pushUndoSnapshot()
        rebuildDisplay(paperTexture, brush)
        return true
    }

    @Synchronized
    fun cancelStroke(paperTexture: Boolean) {
        if (!isDrawing) return
        liveCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        isDrawing = false
        hasActiveMask = false
        rebuildDisplay(paperTexture, BrushType.PENCIL)
    }

    @Synchronized
    fun rebuildDisplay(paperTexture: Boolean, activeBrush: BrushType) {
        if (paperTexture) {
            displayCanvas.drawBitmap(paperBitmap, 0f, 0f, null)
        } else {
            displayCanvas.drawColor(Color.WHITE)
        }

        displayCanvas.drawBitmap(paintBitmap, 0f, 0f, copyPaint)

        if (isDrawing) {
            tempCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            tempCanvas.drawBitmap(liveBitmap, 0f, 0f, copyPaint)
            if (hasActiveMask) {
                tempCanvas.drawBitmap(maskBitmap, 0f, 0f, dstInPaint)
            }
            displayCanvas.drawBitmap(tempBitmap, 0f, 0f, copyPaint)
        }

        displayCanvas.drawBitmap(lineBitmap, 0f, 0f, multiplyPaint)
    }

    @Synchronized
    fun snapshotDisplayBitmap(): Bitmap = displayBitmap.copy(Bitmap.Config.ARGB_8888, false)

    @Synchronized
    fun snapshotPaintBitmap(): Bitmap = paintBitmap.copy(Bitmap.Config.ARGB_8888, false)

    private fun drawBrushDab(
        x: Float,
        y: Float,
        prevX: Float,
        prevY: Float,
        brush: BrushType,
        colorArgb: Int,
        brushSize: Float,
        flowPercent: Int,
        paperTexture: Boolean
    ) {
        val flow = (flowPercent / 100f).coerceIn(0.15f, 1f)
        val r = Color.red(colorArgb)
        val g = Color.green(colorArgb)
        val b = Color.blue(colorArgb)

        when (brush) {
            BrushType.ERASER -> {
                dabPaint.shader = null
                dabPaint.color = Color.WHITE
                liveCanvas.drawCircle(x, y, brushSize * 0.65f, dabPaint)
            }

            BrushType.PENCIL -> {
                val radius = brushSize * 0.55f
                val grains = max(18, (brushSize * 1.35f).toInt())
                dabPaint.shader = null
                dabPaint.color = Color.argb((0.24f * flow * 255f).roundToInt().coerceIn(8, 255), r, g, b)
                for (i in 0 until grains) {
                    val ang = Random.nextFloat() * (Math.PI * 2.0).toFloat()
                    val rad = sqrt(Random.nextFloat()) * radius
                    val gx = x + cos(ang) * rad
                    val gy = y + sin(ang) * rad
                    val ix = gx.toInt().coerceIn(0, SIZE - 1)
                    val iy = gy.toInt().coerceIn(0, SIZE - 1)
                    if (!paperTexture || paperGrain[iy * SIZE + ix] > 0.62f) {
                        liveCanvas.drawRect(gx, gy, gx + 2.1f, gy + 2.1f, dabPaint)
                    }
                }
            }

            BrushType.WATERCOLOR -> {
                val radius = max(3f, brushSize * 0.85f)
                val coreA = (0.09f * flow * 255f).roundToInt().coerceIn(4, 255)
                val edgeA = (0.14f * flow * 255f).roundToInt().coerceIn(6, 255)
                dabPaint.shader = RadialGradient(
                    x, y, radius,
                    intArrayOf(
                        Color.argb(coreA, r, g, b),
                        Color.argb(edgeA, r, g, b),
                        Color.argb(0, r, g, b)
                    ),
                    floatArrayOf(0f, 0.72f, 1f),
                    Shader.TileMode.CLAMP
                )
                liveCanvas.drawCircle(x, y, radius, dabPaint)
                dabPaint.shader = null
            }

            BrushType.OIL -> {
                val px = x.toInt().coerceIn(0, SIZE - 1)
                val py = y.toInt().coerceIn(0, SIZE - 1)
                val under = paintBitmap.getPixel(px, py)
                val smudge = flow * 0.65f
                if (Color.alpha(under) >= 20) {
                    val blend = smudge * 0.35f
                    oilR = oilR * (1f - blend) + Color.red(under) * blend
                    oilG = oilG * (1f - blend) + Color.green(under) * blend
                    oilB = oilB * (1f - blend) + Color.blue(under) * blend
                } else {
                    oilR = oilR * 0.85f + r * 0.15f
                    oilG = oilG * 0.85f + g * 0.15f
                    oilB = oilB * 0.85f + b * 0.15f
                }

                val angleDeg = Math.toDegrees(atan2((y - prevY).toDouble(), (x - prevX).toDouble())).toFloat()
                val bristles = 7
                dabPaint.shader = null
                liveCanvas.save()
                liveCanvas.translate(x, y)
                liveCanvas.rotate(angleDeg)
                for (br in 0 until bristles) {
                    val offset = (br.toFloat() / (bristles - 1) - 0.5f) * brushSize * 0.9f
                    val shade = if (br % 2 == 0) 10 else -8
                    val cr = (oilR.roundToInt() + shade).coerceIn(0, 255)
                    val cg = (oilG.roundToInt() + shade).coerceIn(0, 255)
                    val cb = (oilB.roundToInt() + shade).coerceIn(0, 255)
                    dabPaint.color = Color.argb(224, cr, cg, cb)
                    val rx = brushSize * 0.42f
                    val ry = brushSize * 0.16f
                    liveCanvas.drawOval(RectF(-rx, offset - ry, rx, offset + ry), dabPaint)
                }
                liveCanvas.restore()
            }

            BrushType.MARKER -> {
                dabPaint.shader = null
                dabPaint.color = Color.argb((0.45f * flow * 255f).roundToInt().coerceIn(10, 255), r, g, b)
                liveCanvas.drawCircle(x, y, brushSize * 0.5f, dabPaint)
            }
        }
    }

    private fun computeRegionMask(startX: Float, startY: Float): ByteArray? {
        var sx = startX.toInt()
        var sy = startY.toInt()
        if (sx !in 0 until SIZE || sy !in 0 until SIZE) return null

        if (boundaryMap[sy * SIZE + sx].toInt() == 1) {
            var found = false
            for (r in 1..6) {
                if (found) break
                for (dy in -r..r) {
                    if (found) break
                    for (dx in -r..r) {
                        if (kotlin.math.abs(dx) != r && kotlin.math.abs(dy) != r) continue
                        val nx = sx + dx
                        val ny = sy + dy
                        if (nx in 0 until SIZE && ny in 0 until SIZE && boundaryMap[ny * SIZE + nx].toInt() == 0) {
                            sx = nx
                            sy = ny
                            found = true
                            break
                        }
                    }
                }
            }
            if (!found) return null
        }

        val visited = ByteArray(PIXEL_COUNT)
        var head = 0
        var tail = 0
        val startIdx = sy * SIZE + sx
        visited[startIdx] = 1
        bfsQueue[tail++] = startIdx

        while (head < tail) {
            val idx = bfsQueue[head++]
            val x = idx % SIZE
            val y = idx / SIZE

            if (x > 0) {
                val n = idx - 1
                if (visited[n].toInt() == 0 && boundaryMap[n].toInt() == 0) {
                    visited[n] = 1
                    bfsQueue[tail++] = n
                }
            }
            if (x < SIZE - 1) {
                val n = idx + 1
                if (visited[n].toInt() == 0 && boundaryMap[n].toInt() == 0) {
                    visited[n] = 1
                    bfsQueue[tail++] = n
                }
            }
            if (y > 0) {
                val n = idx - SIZE
                if (visited[n].toInt() == 0 && boundaryMap[n].toInt() == 0) {
                    visited[n] = 1
                    bfsQueue[tail++] = n
                }
            }
            if (y < SIZE - 1) {
                val n = idx + SIZE
                if (visited[n].toInt() == 0 && boundaryMap[n].toInt() == 0) {
                    visited[n] = 1
                    bfsQueue[tail++] = n
                }
            }
        }
        return visited
    }

    private fun paintMaskBitmap(mask: ByteArray) {
        for (i in 0 until PIXEL_COUNT) {
            pixelBuffer[i] = if (mask[i].toInt() != 0) Color.WHITE else Color.TRANSPARENT
        }
        maskBitmap.setPixels(pixelBuffer, 0, SIZE, 0, 0, SIZE, SIZE)
    }
}
