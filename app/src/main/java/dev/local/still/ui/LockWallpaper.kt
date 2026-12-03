package dev.local.still.ui

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.view.WindowManager
import androidx.compose.ui.graphics.toArgb
import dev.local.still.domain.LockArt
import dev.local.still.domain.ThemeId

/** Draws a plain wallpaper for a theme and sets it on the lock screen only. The real (secure) lock screen is untouched. */
object LockWallpaper {
    private const val RAIN_GLYPHS = "01アイウエオカキクケコサシスセソタチツテト{}<>/\\$#=+*"

    fun apply(ctx: Context, look: Look) {
        val (w, h) = screenSize(ctx)
        val bmp = render(look, w, h)
        WallpaperManager.getInstance(ctx).setBitmap(bmp, null, true, WallpaperManager.FLAG_LOCK)
        bmp.recycle()
    }

    private fun screenSize(ctx: Context): Pair<Int, Int> {
        val b = ctx.getSystemService(WindowManager::class.java).maximumWindowMetrics.bounds
        val w = minOf(b.width(), b.height()); val h = maxOf(b.width(), b.height())
        return w to h
    }

    fun render(look: Look, w: Int, h: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(look.bg.toArgb())
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        when (look.id) {
            ThemeId.DEFAULT -> Unit // pure black
            ThemeId.JAPANESE -> {
                val s = LockArt.sun(w, h)
                p.color = look.accent.toArgb()
                c.drawCircle(s.cx, s.cy, s.r, p)
                // 静 ("still") cut out of the sun in paper colour.
                p.color = look.bg.toArgb()
                p.typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
                p.textSize = s.r * 1.1f; p.textAlign = Paint.Align.CENTER
                c.drawText("静", s.cx, s.cy - (p.ascent() + p.descent()) / 2, p)
            }
            ThemeId.TECHNO -> {
                val horizon = h * 0.70f
                p.shader = LinearGradient(0f, horizon, 0f, h.toFloat(), look.bg.toArgb(), look.surface.toArgb(), Shader.TileMode.CLAMP)
                c.drawRect(0f, horizon, w.toFloat(), h.toFloat(), p); p.shader = null
                p.strokeWidth = 2f; p.color = look.ink.toArgb(); p.alpha = 70
                LockArt.gridRows(horizon, h.toFloat(), 12).forEach { y -> c.drawLine(0f, y, w.toFloat(), y, p) }
                val vx = w / 2f
                for (i in -10..10) c.drawLine(vx, horizon, vx + i * w * 0.16f, h.toFloat(), p)
                p.color = look.accent.toArgb(); p.alpha = 200; p.strokeWidth = 3f
                c.drawLine(0f, horizon, w.toFloat(), horizon, p)
            }
            ThemeId.HACKER -> {
                val cell = (w / 27f).toInt().coerceAtLeast(24)
                val cols = LockArt.rainColumns(w, cell)
                val rows = h / cell
                p.typeface = Typeface.MONOSPACE; p.textSize = cell * 0.8f; p.textAlign = Paint.Align.CENTER
                val base = look.ink.toArgb()
                LockArt.rainDrops(cols.size, rows, seed = 7).forEach { d ->
                    p.color = base; p.alpha = (d.alpha * 90).toInt()
                    c.drawText(RAIN_GLYPHS[d.glyph % RAIN_GLYPHS.length].toString(), cols[d.col].toFloat(), (d.row + 1) * cell.toFloat(), p)
                }
            }
        }
        return bmp
    }
}
