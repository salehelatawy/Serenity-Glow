package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.net.Uri
import android.util.Xml
import androidx.core.graphics.PathParser
import com.example.model.ArtworkItem
import org.xmlpull.v1.XmlPullParser
import java.io.File
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object ArtworkRenderer {
    const val CANVAS_SIZE = 800
    private val LINE_COLOR = Color.parseColor("#22252C")

    fun renderArtworkBitmap(artwork: ArtworkItem, size: Int = CANVAS_SIZE): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.TRANSPARENT)

        val customPath = artwork.customFilePath
        if (customPath != null && File(customPath).exists()) {
            val decoded = BitmapFactory.decodeFile(customPath)
            if (decoded != null) {
                drawCenteredFit(canvas, decoded, size)
                decoded.recycle()
                return bmp
            }
        }

        val scale = size / 800f
        canvas.save()
        canvas.scale(scale, scale)
        when (artwork.id) {
            "lotus_sanctuary" -> drawLotusSanctuary(canvas)
            "celestial_garden" -> drawCelestialMandala(canvas)
            else -> drawMorningMeadow(canvas)
        }
        canvas.restore()
        return bmp
    }

    fun decodeImportedArtwork(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri).orEmpty().lowercase()
        val pathStr = uri.toString().lowercase()

        if (mime.contains("svg") || pathStr.endsWith(".svg")) {
            return try {
                resolver.openInputStream(uri)?.use { stream ->
                    parseSimpleSvgToBitmap(stream.bufferedReader().readText())
                }
            } catch (_: Exception) {
                null
            }
        }

        return try {
            val decoded = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return null

            val out = Bitmap.createBitmap(CANVAS_SIZE, CANVAS_SIZE, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            canvas.drawColor(Color.TRANSPARENT)
            drawCenteredFit(canvas, decoded, CANVAS_SIZE)
            decoded.recycle()
            out
        } catch (_: Exception) {
            null
        }
    }

    private fun drawCenteredFit(canvas: Canvas, src: Bitmap, targetSize: Int) {
        val pad = targetSize * 0.02f
        val avail = targetSize - pad * 2f
        val scale = min(avail / src.width.toFloat(), avail / src.height.toFloat())
        val w = src.width * scale
        val h = src.height * scale
        val left = (targetSize - w) / 2f
        val top = (targetSize - h) / 2f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(src, null, RectF(left, top, left + w, top + h), paint)
    }

    private fun strokePaint(width: Float): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = LINE_COLOR
        style = Paint.Style.STROKE
        strokeWidth = width
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private fun whiteFillPaint(): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private fun drawMorningMeadow(canvas: Canvas) {
        val cx = 400f
        val cy = 400f
        val frameRect = RectF(28f, 28f, 772f, 772f)
        val clipPath = Path().apply { addRoundRect(frameRect, 28f, 28f, Path.Direction.CW) }

        canvas.save()
        canvas.clipPath(clipPath)

        val p35 = strokePaint(3.5f)
        val p40 = strokePaint(4.0f)
        val p45 = strokePaint(4.5f)
        val p30 = strokePaint(3.0f)
        val p25 = strokePaint(2.5f)
        val whiteFill = whiteFillPaint()

        val corners = listOf(28f to 28f, 772f to 28f, 772f to 772f, 28f to 772f)
        corners.forEach { (x, y) ->
            canvas.drawCircle(x, y, 185f, p35)
            canvas.drawCircle(x, y, 130f, p35)
            canvas.drawCircle(x, y, 75f, p35)
        }

        canvas.drawCircle(cx, cy, 345f, p40)
        canvas.drawCircle(cx, cy, 290f, p35)

        for (i in 0 until 16) {
            val a = Math.toRadians(i * 22.5)
            val x1 = (cx + cos(a) * 195.0).toFloat()
            val y1 = (cy + sin(a) * 195.0).toFloat()
            val x2 = (cx + cos(a) * 340.0).toFloat()
            val y2 = (cy + sin(a) * 340.0).toFloat()
            val cxl = (cx + cos(a - 0.14) * 280.0).toFloat()
            val cyl = (cy + sin(a - 0.14) * 280.0).toFloat()
            val cxr = (cx + cos(a + 0.14) * 280.0).toFloat()
            val cyr = (cy + sin(a + 0.14) * 280.0).toFloat()

            val leaf = Path().apply {
                moveTo(x1, y1)
                quadTo(cxl, cyl, x2, y2)
                quadTo(cxr, cyr, x1, y1)
                close()
            }
            canvas.drawPath(leaf, p35)
            canvas.drawLine(x1, y1, x2, y2, p25)
        }

        for (i in 0 until 8) {
            val a = Math.toRadians(i * 45.0)
            val x0 = (cx + cos(a) * 95.0).toFloat()
            val y0 = (cy + sin(a) * 95.0).toFloat()
            val xt = (cx + cos(a) * 250.0).toFloat()
            val yt = (cy + sin(a) * 250.0).toFloat()
            val cxl = (cx + cos(a - 0.34) * 190.0).toFloat()
            val cyl = (cy + sin(a - 0.34) * 190.0).toFloat()
            val cxr = (cx + cos(a + 0.34) * 190.0).toFloat()
            val cyr = (cy + sin(a + 0.34) * 190.0).toFloat()

            val petal = Path().apply {
                moveTo(x0, y0)
                quadTo(cxl, cyl, xt, yt)
                quadTo(cxr, cyr, x0, y0)
                close()
            }
            canvas.drawPath(petal, whiteFill)
            canvas.drawPath(petal, p40)

            val xi = (cx + cos(a) * 125.0).toFloat()
            val yi = (cy + sin(a) * 125.0).toFloat()
            val xit = (cx + cos(a) * 212.0).toFloat()
            val yit = (cy + sin(a) * 212.0).toFloat()
            val cxl2 = (cx + cos(a - 0.16) * 175.0).toFloat()
            val cyl2 = (cy + sin(a - 0.16) * 175.0).toFloat()
            val cxr2 = (cx + cos(a + 0.16) * 175.0).toFloat()
            val cyr2 = (cy + sin(a + 0.16) * 175.0).toFloat()

            val drop = Path().apply {
                moveTo(xi, yi)
                quadTo(cxl2, cyl2, xit, yit)
                quadTo(cxr2, cyr2, xi, yi)
                close()
            }
            canvas.drawPath(drop, p30)
        }

        for (i in 0 until 8) {
            val a = Math.toRadians(i * 45.0 + 22.5)
            val bx = (cx + cos(a) * 225.0).toFloat()
            val by = (cy + sin(a) * 225.0).toFloat()
            for (p in 0 until 6) {
                val pa = Math.toRadians(p * 60.0)
                val px = (bx + cos(pa) * 24.0).toFloat()
                val py = (by + sin(pa) * 24.0).toFloat()
                canvas.drawCircle(px, py, 15f, whiteFill)
                canvas.drawCircle(px, py, 15f, p30)
            }
            canvas.drawCircle(bx, by, 14f, whiteFill)
            canvas.drawCircle(bx, by, 14f, p35)
        }

        for (i in 0 until 8) {
            val a = Math.toRadians(i * 45.0 + 22.5)
            val px = (cx + cos(a) * 72.0).toFloat()
            val py = (cy + sin(a) * 72.0).toFloat()
            canvas.drawCircle(px, py, 42f, whiteFill)
            canvas.drawCircle(px, py, 42f, p40)
        }
        canvas.drawCircle(cx, cy, 50f, whiteFill)
        canvas.drawCircle(cx, cy, 50f, p45)
        canvas.drawCircle(cx, cy, 26f, whiteFill)
        canvas.drawCircle(cx, cy, 26f, p35)

        canvas.restore()
        canvas.drawRoundRect(frameRect, 28f, 28f, strokePaint(5f))
    }

    private fun drawLotusSanctuary(canvas: Canvas) {
        val cx = 400f
        val cy = 430f
        val frameRect = RectF(32f, 32f, 768f, 768f)
        val clipPath = Path().apply { addRoundRect(frameRect, 28f, 28f, Path.Direction.CW) }

        canvas.save()
        canvas.clipPath(clipPath)

        val p30 = strokePaint(3.0f)
        val p35 = strokePaint(3.5f)
        val p40 = strokePaint(4.0f)
        val whiteFill = whiteFillPaint()

        canvas.drawCircle(400f, 240f, 145f, p35)
        canvas.drawCircle(400f, 240f, 95f, p35)
        for (i in 0 until 12) {
            val a = Math.toRadians(-180.0 + i * 16.36)
            val x1 = (400.0 + cos(a) * 95.0).toFloat()
            val y1 = (240.0 + sin(a) * 95.0).toFloat()
            val x2 = (400.0 + cos(a) * 380.0).toFloat()
            val y2 = (240.0 + sin(a) * 380.0).toFloat()
            canvas.drawLine(x1, y1, x2, y2, p30)
        }

        for (w in 0 until 4) {
            val y = 585f + w * 46f
            val wave = Path().apply {
                moveTo(32f, y)
                quadTo(215f, y - 22f, 400f, y)
                quadTo(585f, y + 22f, 768f, y)
            }
            canvas.drawPath(wave, p35)
        }

        val padRect = RectF(400f - 270f, 560f - 62f, 400f + 270f, 560f + 62f)
        canvas.drawOval(padRect, whiteFill)
        canvas.drawOval(padRect, p40)

        val outerAngles = listOf(-72, -48, -24, 0, 24, 48, 72)
        outerAngles.forEach { deg ->
            val rad = Math.toRadians(deg - 90.0)
            val len = 250.0 - abs(deg) * 0.9
            val tx = (cx + cos(rad) * len).toFloat()
            val ty = (cy + 90.0 + sin(rad) * len).toFloat()
            val spread = 0.28
            val c1x = (cx + cos(rad - spread) * (len * 0.65)).toFloat()
            val c1y = (cy + 90.0 + sin(rad - spread) * (len * 0.65)).toFloat()
            val c2x = (cx + cos(rad + spread) * (len * 0.65)).toFloat()
            val c2y = (cy + 90.0 + sin(rad + spread) * (len * 0.65)).toFloat()

            val petal = Path().apply {
                moveTo(cx, cy + 95f)
                quadTo(c1x, c1y, tx, ty)
                quadTo(c2x, c2y, cx, cy + 95f)
                close()
            }
            canvas.drawPath(petal, whiteFill)
            canvas.drawPath(petal, p40)
        }

        val innerAngles = listOf(-38, -19, 0, 19, 38)
        innerAngles.forEach { deg ->
            val rad = Math.toRadians(deg - 90.0)
            val len = 185.0 - abs(deg) * 0.7
            val tx = (cx + cos(rad) * len).toFloat()
            val ty = (cy + 95.0 + sin(rad) * len).toFloat()
            val c1x = (cx + cos(rad - 0.24) * (len * 0.6)).toFloat()
            val c1y = (cy + 95.0 + sin(rad - 0.24) * (len * 0.6)).toFloat()
            val c2x = (cx + cos(rad + 0.24) * (len * 0.6)).toFloat()
            val c2y = (cy + 95.0 + sin(rad + 0.24) * (len * 0.6)).toFloat()

            val petal = Path().apply {
                moveTo(cx, cy + 95f)
                quadTo(c1x, c1y, tx, ty)
                quadTo(c2x, c2y, cx, cy + 95f)
                close()
            }
            canvas.drawPath(petal, whiteFill)
            canvas.drawPath(petal, p40)
        }

        canvas.restore()
        canvas.drawRoundRect(frameRect, 28f, 28f, strokePaint(5f))
    }

    private fun drawCelestialMandala(canvas: Canvas) {
        val cx = 400f
        val cy = 400f
        val frameRect = RectF(30f, 30f, 770f, 770f)
        val clipPath = Path().apply { addRoundRect(frameRect, 28f, 28f, Path.Direction.CW) }

        canvas.save()
        canvas.clipPath(clipPath)

        val p35 = strokePaint(3.5f)
        val p40 = strokePaint(4.0f)

        listOf(350f, 290f, 225f, 160f, 100f, 48f).forEach { r ->
            canvas.drawCircle(cx, cy, r, p40)
        }

        for (i in 0 until 12) {
            val a = Math.toRadians(i * 30.0)
            val x1 = (cx + cos(a) * 48.0).toFloat()
            val y1 = (cy + sin(a) * 48.0).toFloat()
            val x2 = (cx + cos(a) * 350.0).toFloat()
            val y2 = (cy + sin(a) * 350.0).toFloat()
            canvas.drawLine(x1, y1, x2, y2, p35)
        }

        val star1 = Path()
        val star2 = Path()
        for (i in 0 until 12) {
            val a1 = Math.toRadians(i * 30.0)
            val r1 = if (i % 2 == 0) 290.0 else 160.0
            val x1 = (cx + cos(a1) * r1).toFloat()
            val y1 = (cy + sin(a1) * r1).toFloat()
            if (i == 0) star1.moveTo(x1, y1) else star1.lineTo(x1, y1)

            val a2 = Math.toRadians(i * 30.0 + 15.0)
            val r2 = if (i % 2 == 0) 225.0 else 100.0
            val x2 = (cx + cos(a2) * r2).toFloat()
            val y2 = (cy + sin(a2) * r2).toFloat()
            if (i == 0) star2.moveTo(x2, y2) else star2.lineTo(x2, y2)
        }
        star1.close()
        star2.close()
        canvas.drawPath(star1, p40)
        canvas.drawPath(star2, p35)

        listOf(30f to 30f, 770f to 30f, 770f to 770f, 30f to 770f).forEach { (x, y) ->
            canvas.drawCircle(x, y, 140f, p35)
            canvas.drawCircle(x, y, 80f, p35)
        }

        canvas.restore()
        canvas.drawRoundRect(frameRect, 28f, 28f, strokePaint(5f))
    }

    private fun parseSimpleSvgToBitmap(svgXml: String): Bitmap? {
        return try {
            val parser = Xml.newPullParser()
            parser.setInput(svgXml.reader())

            var vbMinX = 0f
            var vbMinY = 0f
            var vbWidth = 800f
            var vbHeight = 800f

            data class DrawOp(val path: Path, val strokeWidth: Float, val hasWhiteFill: Boolean)
            val ops = mutableListOf<DrawOp>()

            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG) {
                    val tag = parser.name.lowercase()
                    if (tag == "svg") {
                        val vb = parser.getAttributeValue(null, "viewBox")
                        if (!vb.isNullOrBlank()) {
                            val nums = vb.trim().split(Regex("[\\s,]+")).mapNotNull { it.toFloatOrNull() }
                            if (nums.size == 4 && nums[2] > 0f && nums[3] > 0f) {
                                vbMinX = nums[0]
                                vbMinY = nums[1]
                                vbWidth = nums[2]
                                vbHeight = nums[3]
                            }
                        } else {
                            val w = parser.getAttributeValue(null, "width")?.replace(Regex("[^0-9.]"), "")?.toFloatOrNull()
                            val h = parser.getAttributeValue(null, "height")?.replace(Regex("[^0-9.]"), "")?.toFloatOrNull()
                            if (w != null && h != null && w > 0f && h > 0f) {
                                vbWidth = w
                                vbHeight = h
                            }
                        }
                    } else {
                        val sw = parser.getAttributeValue(null, "stroke-width")?.toFloatOrNull() ?: 3.5f
                        val fillAttr = parser.getAttributeValue(null, "fill")?.lowercase().orEmpty()
                        val whiteFill = fillAttr == "#fff" || fillAttr == "#ffffff" || fillAttr == "white"

                        val p: Path? = when (tag) {
                            "path" -> {
                                val d = parser.getAttributeValue(null, "d")
                                if (!d.isNullOrBlank()) PathParser.createPathFromPathData(d) else null
                            }
                            "circle" -> {
                                val cx = parser.getAttributeValue(null, "cx")?.toFloatOrNull() ?: 0f
                                val cy = parser.getAttributeValue(null, "cy")?.toFloatOrNull() ?: 0f
                                val r = parser.getAttributeValue(null, "r")?.toFloatOrNull() ?: 0f
                                if (r > 0f) Path().apply { addCircle(cx, cy, r, Path.Direction.CW) } else null
                            }
                            "ellipse" -> {
                                val cx = parser.getAttributeValue(null, "cx")?.toFloatOrNull() ?: 0f
                                val cy = parser.getAttributeValue(null, "cy")?.toFloatOrNull() ?: 0f
                                val rx = parser.getAttributeValue(null, "rx")?.toFloatOrNull() ?: 0f
                                val ry = parser.getAttributeValue(null, "ry")?.toFloatOrNull() ?: 0f
                                if (rx > 0f && ry > 0f) {
                                    Path().apply { addOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), Path.Direction.CW) }
                                } else null
                            }
                            "rect" -> {
                                val x = parser.getAttributeValue(null, "x")?.toFloatOrNull() ?: 0f
                                val y = parser.getAttributeValue(null, "y")?.toFloatOrNull() ?: 0f
                                val w = parser.getAttributeValue(null, "width")?.toFloatOrNull() ?: 0f
                                val h = parser.getAttributeValue(null, "height")?.toFloatOrNull() ?: 0f
                                val rx = parser.getAttributeValue(null, "rx")?.toFloatOrNull() ?: 0f
                                if (w > 0f && h > 0f) {
                                    Path().apply { addRoundRect(RectF(x, y, x + w, y + h), rx, rx, Path.Direction.CW) }
                                } else null
                            }
                            "line" -> {
                                val x1 = parser.getAttributeValue(null, "x1")?.toFloatOrNull() ?: 0f
                                val y1 = parser.getAttributeValue(null, "y1")?.toFloatOrNull() ?: 0f
                                val x2 = parser.getAttributeValue(null, "x2")?.toFloatOrNull() ?: 0f
                                val y2 = parser.getAttributeValue(null, "y2")?.toFloatOrNull() ?: 0f
                                Path().apply {
                                    moveTo(x1, y1)
                                    lineTo(x2, y2)
                                }
                            }
                            "polygon", "polyline" -> {
                                val ptsRaw = parser.getAttributeValue(null, "points")
                                val nums = ptsRaw?.trim()?.split(Regex("[\\s,]+"))?.mapNotNull { it.toFloatOrNull() }
                                if (nums != null && nums.size >= 4) {
                                    Path().apply {
                                        moveTo(nums[0], nums[1])
                                        var idx = 2
                                        while (idx + 1 < nums.size) {
                                            lineTo(nums[idx], nums[idx + 1])
                                            idx += 2
                                        }
                                        if (tag == "polygon") close()
                                    }
                                } else null
                            }
                            else -> null
                        }
                        if (p != null) ops.add(DrawOp(p, sw, whiteFill))
                    }
                }
                event = parser.next()
            }

            if (ops.isEmpty()) return null

            val bmp = Bitmap.createBitmap(CANVAS_SIZE, CANVAS_SIZE, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val pad = 16f
            val scale = min((CANVAS_SIZE - pad * 2f) / vbWidth, (CANVAS_SIZE - pad * 2f) / vbHeight)
            val offsetX = (CANVAS_SIZE - vbWidth * scale) / 2f - vbMinX * scale
            val offsetY = (CANVAS_SIZE - vbHeight * scale) / 2f - vbMinY * scale

            canvas.save()
            canvas.translate(offsetX, offsetY)
            canvas.scale(scale, scale)

            val fillPaint = whiteFillPaint()
            val stroke = strokePaint(3.5f)
            ops.forEach { op ->
                if (op.hasWhiteFill) canvas.drawPath(op.path, fillPaint)
                stroke.strokeWidth = op.strokeWidth.coerceIn(1.5f, 12f)
                canvas.drawPath(op.path, stroke)
            }
            canvas.restore()
            bmp
        } catch (_: Exception) {
            null
        }
    }
}
