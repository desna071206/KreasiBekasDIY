package com.kreasibekas.diy

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.widget.TextView

object Ui {
    fun dp(ctx: Context, v: Int) = (v * ctx.resources.displayMetrics.density).toInt()

    fun round(color: Int, radius: Float) = GradientDrawable().apply {
        setColor(color); cornerRadius = radius
    }

    fun softColor(cat: String): Int = Color.parseColor(when (cat) {
        "Botol Plastik" -> "#E8F5E9"
        "Kardus" -> "#FBE9DC"
        "Kaleng" -> "#EDE4F5"
        "Sedotan Plastik" -> "#E3F2FD"
        "Tutup Botol" -> "#FFF8E1"
        "Koran Bekas" -> "#ECEFF1"
        else -> "#FCE4EC"
    })

    fun tagColors(cat: String): Pair<Int, Int> = when (cat) {
        "Botol Plastik" -> "#DCEFD9" to "#2E7D32"
        "Kardus" -> "#FDE6D2" to "#B5651D"
        "Kaleng" -> "#E6D9F2" to "#6A4C93"
        "Sedotan Plastik" -> "#D6EAFB" to "#1565C0"
        "Tutup Botol" -> "#FFF0C2" to "#B26A00"
        "Koran Bekas" -> "#E3E7EA" to "#455A64"
        else -> "#FCE4EC" to "#C2185B"
    }.let { Color.parseColor(it.first) to Color.parseColor(it.second) }

    /** Cari gambar kerajinan di res/drawable (nama dari database, cadangan: craft_<id>). 0 = tidak ada. */
    fun craftImage(ctx: Context, c: CraftItem): Int {
        val names = listOf(c.image, "craft_" + c.id.padStart(2, '0')).filter { it.isNotBlank() }
        for (n in names) {
            val id = ctx.resources.getIdentifier(n, "drawable", ctx.packageName)
            if (id != 0) return id
        }
        return 0
    }

    fun styleTag(tv: TextView, text: String, bg: Int, fg: Int) {
        val c = tv.context
        tv.text = text; tv.setTextColor(fg); tv.textSize = 10f
        tv.setPadding(dp(c, 8), dp(c, 3), dp(c, 8), dp(c, 3))
        tv.background = round(bg, dp(c, 8).toFloat())
    }
}
