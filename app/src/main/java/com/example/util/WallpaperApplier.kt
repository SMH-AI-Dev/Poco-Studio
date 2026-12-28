package com.example.util

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import com.example.model.WallpaperPreset
import com.example.model.WallpaperStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class WallpaperTarget {
    HOME,
    LOCK,
    BOTH
}

object WallpaperApplier {

    suspend fun applyWallpaper(
        context: Context,
        preset: WallpaperPreset,
        target: WallpaperTarget
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = renderWallpaperBitmap(preset, width = 1080, height = 2400)
            try {
                val manager = WallpaperManager.getInstance(context.applicationContext)
                val flags = when (target) {
                    WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                    WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                    WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                }
                manager.setBitmap(bitmap, null, true, flags)
            } finally {
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
            }
            Unit
        }
    }

    private fun parseColorSafe(hex: String, fallback: Int): Int {
        return try {
            Color.parseColor(hex)
        } catch (_: Exception) {
            fallback
        }
    }

    private fun withAlpha(color: Int, alphaFraction: Float): Int {
        val a = (alphaFraction.coerceIn(0f, 1f) * 255f).toInt()
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
    }

    fun renderWallpaperBitmap(preset: WallpaperPreset, width: Int = 1080, height: Int = 2400): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val w = width.toFloat()
        val h = height.toFloat()

        val cA = parseColorSafe(preset.colorAHex, Color.parseColor("#0A0E17"))
        val cB = parseColorSafe(preset.colorBHex, Color.parseColor("#FFD600"))
        val cC = parseColorSafe(preset.colorCHex, Color.parseColor("#00E5FF"))
        val seedF = (preset.seed % 100) / 100f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(cA, withAlpha(cA, 0.94f), withAlpha(cB, 0.36f)),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (preset.style) {
            WallpaperStyle.AURORA -> {
                val cx1 = w * (0.2f + seedF * 0.6f)
                val cy1 = h * 0.30f
                val r1 = w * 0.78f
                paint.shader = RadialGradient(
                    cx1, cy1, r1,
                    intArrayOf(withAlpha(cB, 0.68f), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx1, cy1, r1, paint)

                val cx2 = w * (0.8f - seedF * 0.5f)
                val cy2 = h * 0.75f
                val r2 = w * 0.80f
                paint.shader = RadialGradient(
                    cx2, cy2, r2,
                    intArrayOf(withAlpha(cC, 0.60f), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx2, cy2, r2, paint)
            }

            WallpaperStyle.WAVES, WallpaperStyle.SILK -> {
                for (band in 0..2) {
                    val baseY = h * (0.28f + band * 0.22f)
                    val path = Path().apply {
                        moveTo(0f, baseY)
                        cubicTo(
                            w * 0.30f, baseY - h * (0.12f + seedF * 0.08f),
                            w * 0.68f, baseY + h * 0.14f,
                            w, baseY - h * 0.06f
                        )
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    val color = if (band % 2 == 0) cB else cC
                    paint.shader = LinearGradient(
                        0f, h * 0.2f, 0f, h,
                        intArrayOf(withAlpha(color, 0.38f - band * 0.07f), Color.TRANSPARENT),
                        null, Shader.TileMode.CLAMP
                    )
                    canvas.drawPath(path, paint)
                }
            }

            WallpaperStyle.RINGS -> {
                paint.shader = null
                paint.style = Paint.Style.STROKE
                val cx = w * (0.35f + seedF * 0.3f)
                val cy = h * 0.48f
                for (i in 1..6) {
                    paint.strokeWidth = 6f + (i % 2) * 4f
                    paint.color = withAlpha(if (i % 2 == 0) cB else cC, (0.48f - i * 0.06f).coerceAtLeast(0.12f))
                    canvas.drawCircle(cx, cy, w * (0.14f * i), paint)
                }
                paint.style = Paint.Style.FILL
            }

            WallpaperStyle.PRISM -> {
                val p1 = Path().apply {
                    moveTo(w * 0.1f, h * 0.15f)
                    lineTo(w * 0.85f, h * (0.28f + seedF * 0.2f))
                    lineTo(w * 0.42f, h * 0.88f)
                    close()
                }
                paint.shader = LinearGradient(
                    0f, 0f, w, h,
                    intArrayOf(withAlpha(cB, 0.48f), withAlpha(cC, 0.22f)),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawPath(p1, paint)

                val p2 = Path().apply {
                    moveTo(w * 0.9f, h * 0.08f)
                    lineTo(w * 0.35f, h * 0.55f)
                    lineTo(w * 0.95f, h * 0.86f)
                    close()
                }
                paint.shader = LinearGradient(
                    w * 0.35f, h * 0.08f, w, h * 0.86f,
                    intArrayOf(withAlpha(cC, 0.42f), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawPath(p2, paint)
            }

            WallpaperStyle.MESH -> {
                val pts = listOf(
                    Triple(0.15f, 0.15f, cB to 0.55f),
                    Triple(0.88f, 0.40f, cC to 0.52f),
                    Triple(0.42f, 0.92f, cB to 0.40f)
                )
                pts.forEach { (fx, fy, pair) ->
                    val r = w * 0.72f
                    paint.shader = RadialGradient(
                        w * fx, h * fy, r,
                        intArrayOf(withAlpha(pair.first, pair.second), Color.TRANSPARENT),
                        null, Shader.TileMode.CLAMP
                    )
                    canvas.drawCircle(w * fx, h * fy, r, paint)
                }
            }

            WallpaperStyle.STARS -> {
                val r = w * 0.85f
                paint.shader = RadialGradient(
                    w * 0.5f, h * 0.3f, r,
                    intArrayOf(withAlpha(cC, 0.35f), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(w * 0.5f, h * 0.3f, r, paint)

                paint.shader = null
                for (i in 0 until 45) {
                    val sx = ((preset.seed * (i + 7) * 37) % 100) / 100f * w
                    val sy = ((preset.seed * (i + 13) * 53) % 100) / 100f * h
                    val sr = 3.5f + (i % 4) * 3.0f
                    paint.color = withAlpha(if (i % 3 == 0) cB else Color.WHITE, 0.58f + (i % 4) * 0.1f)
                    canvas.drawCircle(sx, sy, sr, paint)
                }
            }

            WallpaperStyle.GRID -> {
                paint.shader = null
                paint.strokeWidth = 2.5f
                val step = w / 7f
                var x = 0f
                paint.color = withAlpha(cC, 0.20f)
                while (x <= w) {
                    canvas.drawLine(x, 0f, x, h, paint)
                    x += step
                }
                var y = 0f
                paint.color = withAlpha(cB, 0.18f)
                while (y <= h) {
                    canvas.drawLine(0f, y, w, y, paint)
                    y += step
                }
                val r = w * 0.55f
                paint.shader = RadialGradient(
                    w * 0.5f, h * 0.5f, r,
                    intArrayOf(withAlpha(cB, 0.48f), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(w * 0.5f, h * 0.5f, r, paint)
            }
        }
        return bitmap
    }
}
