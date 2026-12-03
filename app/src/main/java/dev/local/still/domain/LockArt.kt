package dev.local.still.domain

import kotlin.random.Random

/** Pure layout math for the lock-screen wallpapers. Top of the screen is kept clear for the system lock clock. */
object LockArt {
    const val CLEAR_TOP_ROWS_FRACTION = 0.4f

    data class Circle(val cx: Float, val cy: Float, val r: Float)
    data class Drop(val col: Int, val row: Int, val alpha: Float, val glyph: Int)

    fun sun(w: Int, h: Int) = Circle(cx = w * 0.5f, cy = h * 0.76f, r = w * 0.14f)

    /** Horizontal grid lines from the horizon to the bottom; quadratic spacing reads as perspective. */
    fun gridRows(horizon: Float, bottom: Float, count: Int): List<Float> =
        (1..count).map { i -> val t = i.toFloat() / count; horizon + (bottom - horizon) * t * t }

    fun rainColumns(w: Int, cell: Int): List<Int> = (0 until w / cell).map { it * cell + cell / 2 }

    fun rainDrops(columns: Int, rows: Int, seed: Int): List<Drop> {
        val rnd = Random(seed)
        val top = (rows * CLEAR_TOP_ROWS_FRACTION).toInt().let { if (it < rows * CLEAR_TOP_ROWS_FRACTION) it + 1 else it }
        val out = mutableListOf<Drop>()
        for (c in 0 until columns) {
            if (rnd.nextFloat() > 0.6f) continue
            val head = rnd.nextInt(top, rows)
            val len = rnd.nextInt(4, 15)
            for (k in 0 until len) {
                val row = head - k
                if (row < top) break
                out += Drop(c, row, alpha = if (k == 0) 1f else 0.75f * (1f - k.toFloat() / len), glyph = rnd.nextInt(1 shl 16))
            }
        }
        return out
    }
}
