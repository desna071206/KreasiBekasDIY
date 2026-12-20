package com.kreasibekas.diy

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.kreasibekas.diy.databinding.ActivityMainBinding

/** Halaman Katalog + Ide Tersimpan (Home Screen pada Activity Diagram). */
class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private lateinit var repo: CraftRepository
    private lateinit var fav: FavoriteManager
    private lateinit var adapter: CraftAdapter

    private val categories = listOf(
        "Semua", "Botol Plastik", "Kardus", "Kaleng", "Kain Perca",
        "Sedotan Plastik", "Tutup Botol", "Koran Bekas"
    )
    private var category = "Semua"
    private var query = ""
    private var savedTab = false
    private var loaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)
        repo = CraftRepository(this)
        fav = FavoriteManager(this)

        adapter = CraftAdapter { openCraftDetail(it.id) }
        b.recycler.layoutManager = LinearLayoutManager(this)
        b.recycler.adapter = adapter

        setupChips()
        b.etSearch.doAfterTextChanged { query = it?.toString().orEmpty(); displayCatalog() }
        b.btnHeader.setOnClickListener { b.bottomNav.selectedItemId = R.id.nav_saved }
        b.bottomNav.setOnItemSelectedListener {
            savedTab = it.itemId == R.id.nav_saved
            displayCatalog(); true
        }

        b.progress.visibility = View.VISIBLE
        Thread {
            repo.loadCrafts()   // baca & parsing JSON (API / assets)
            runOnUiThread { loaded = true; b.progress.visibility = View.GONE; displayCatalog() }
        }.start()
    }

    override fun onResume() {
        super.onResume()
        if (loaded) displayCatalog()   // perbarui favorit setelah kembali dari detail
    }

    private fun setupChips() {
        categories.forEach { c ->
            val chip = LayoutInflater.from(this).inflate(R.layout.item_chip, b.chipGroup, false) as Chip
            chip.text = c
            chip.isChecked = c == category
            chip.setOnClickListener { category = c; displayCatalog() }
            b.chipGroup.addView(chip)
        }
    }

    fun displayCatalog() {
        val list = if (savedTab) repo.getAll().filter { fav.isFavorite(it.id) }
        else repo.searchCrafts(query, repo.filterByCategory(category))

        adapter.submit(list, savedTab)

        if (savedTab) {
            b.tvKicker.text = "KOLEKSI KECILMU"
            b.tvTitle.text = "Ide Tersimpan"
            b.tvSubtitle.visibility = View.VISIBLE
            b.tvSubtitle.text = "${list.size} ide untuk kreasi berikutnya"
            b.controls.visibility = View.GONE
            b.bannerSaved.visibility = View.VISIBLE
            b.btnHeader.visibility = View.GONE
            b.tvEmpty.text = "Belum ada ide tersimpan.\nBuka detail karya lalu tekan Simpan."
        } else {
            b.tvKicker.text = "Yuk, bikin sesuatu!"
            b.tvTitle.text = "KreasiBekas DIY"
            b.tvSubtitle.visibility = View.GONE
            b.controls.visibility = View.VISIBLE
            b.bannerSaved.visibility = View.GONE
            b.btnHeader.visibility = View.VISIBLE
            b.tvCount.text = "${list.size} ide pilihan"
            b.tvEmpty.text = "Ide tidak ditemukan."
        }
        b.tvEmpty.visibility = if (list.isEmpty() && loaded) View.VISIBLE else View.GONE
    }

    fun openCraftDetail(id: String) {
        startActivity(Intent(this, DetailActivity::class.java).putExtra(DetailActivity.EXTRA_ID, id))
    }
}
