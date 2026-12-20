package com.kreasibekas.diy

/** Model data (Class Diagram: CraftItem). duration & emoji ditambahkan agar sesuai desain Figma. */
data class CraftItem(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val tools: List<String>,
    val materials: List<String>,
    val steps: List<String>,      // format: "Judul|Deskripsi"
    val duration: Int,            // menit
    val emoji: String,
    val image: String = ""       // nama file gambar di res/drawable, mis. craft_01
)
