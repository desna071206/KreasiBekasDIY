package com.kreasibekas.diy

import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.kreasibekas.diy.databinding.ActivityDetailBinding
import com.kreasibekas.diy.databinding.ItemStepBinding

/** Detail Screen: alat, bahan, langkah, dan tombol simpan favorit. */
class DetailActivity : AppCompatActivity() {

    companion object { const val EXTRA_ID = "craft_id" }

    private lateinit var b: ActivityDetailBinding
    private lateinit var repo: CraftRepository
    private lateinit var fav: FavoriteManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(b.root)
        repo = CraftRepository(this)
        fav = FavoriteManager(this)

        val id = intent.getStringExtra(EXTRA_ID) ?: run { finish(); return }
        b.btnBack.setOnClickListener { finish() }

        Thread {
            val craft = repo.getCraftById(id)   // ambil detail berdasarkan ID
            runOnUiThread { if (craft == null) finish() else bind(craft) }
        }.start()
    }

    private fun bind(c: CraftItem) {
        b.hero.setBackgroundColor(Ui.softColor(c.category))
        val img = Ui.craftImage(this, c)
        if (img != 0) b.ivHero.setImageResource(img)
        b.tvTitle.text = c.title

        val (cbg, cfg) = Ui.tagColors(c.category)
        addTag(c.category, cbg, cfg)
        addTag(c.difficulty, Color.parseColor("#FCE4EC"), Color.parseColor("#C2185B"))
        addTag("${c.duration} Menit", Color.parseColor("#FDE6D2"), Color.parseColor("#B5651D"))

        (c.tools + c.materials).forEach {
            b.toolsContainer.addView(TextView(this).apply {
                text = "•  $it"; textSize = 12f
                setTextColor(Color.parseColor("#555555"))
                setPadding(0, Ui.dp(context, 2), 0, Ui.dp(context, 2))
            })
        }

        c.steps.forEachIndexed { i, s ->
            val parts = s.split("|", limit = 2)
            val sb = ItemStepBinding.inflate(layoutInflater, b.stepsContainer, false)
            sb.tvNum.text = "${i + 1}"
            sb.tvStepTitle.text = parts[0]
            sb.tvStepDesc.text = parts.getOrElse(1) { "" }
            b.stepsContainer.addView(sb.root)
        }

        val toggle = {
            if (fav.isFavorite(c.id)) fav.removeFavorite(c.id) else fav.saveFavorite(c.id)
            refreshFav(c.id)
        }
        b.btnSave.setOnClickListener { toggle() }
        b.btnFavTop.setOnClickListener { toggle() }
        refreshFav(c.id)
    }

    private fun addTag(text: String, bg: Int, fg: Int) {
        val tv = TextView(this)
        Ui.styleTag(tv, text, bg, fg)
        tv.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { marginEnd = Ui.dp(this@DetailActivity, 8) }
        b.tagRow.addView(tv)
    }

    private fun refreshFav(id: String) {
        val saved = fav.isFavorite(id)
        b.btnFavTop.setImageResource(if (saved) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline)
        b.btnSave.text = if (saved) "♥  Ide Tersimpan" else "♡  Simpan Ide Ini"
        b.btnSave.background = Ui.round(
            Color.parseColor(if (saved) "#F48FB1" else "#E91E63"), Ui.dp(this, 14).toFloat()
        )
    }
}
