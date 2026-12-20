package com.kreasibekas.diy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kreasibekas.diy.databinding.ItemCraftBinding

class CraftAdapter(private val onClick: (CraftItem) -> Unit) :
    RecyclerView.Adapter<CraftAdapter.VH>() {

    private var items = listOf<CraftItem>()
    private var showHeart = false

    class VH(val b: ItemCraftBinding) : RecyclerView.ViewHolder(b.root)

    fun submit(list: List<CraftItem>, heart: Boolean) {
        items = list; showHeart = heart; notifyDataSetChanged()
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int) =
        VH(ItemCraftBinding.inflate(LayoutInflater.from(p.context), p, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, pos: Int) {
        val c = items[pos]
        val ctx = h.b.root.context
        h.b.ivThumb.background = Ui.round(Ui.softColor(c.category), Ui.dp(ctx, 12).toFloat())
        h.b.ivThumb.clipToOutline = true
        val img = Ui.craftImage(ctx, c)
        if (img != 0) h.b.ivThumb.setImageResource(img) else h.b.ivThumb.setImageDrawable(null)
        val (bg, fg) = Ui.tagColors(c.category)
        Ui.styleTag(h.b.tvCategory, c.category, bg, fg)
        h.b.tvTitle.text = c.title
        h.b.tvMeta.text = "${c.difficulty} · ${c.duration} menit"
        h.b.ivHeart.visibility = if (showHeart) View.VISIBLE else View.GONE
        h.b.root.setOnClickListener { onClick(c) }
    }
}
