package com.kreasibekas.diy

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Sumber data katalog.
 * Alur: ambil JSON dari API PHP/MySQL (phpMyAdmin) -> jika gagal, pakai assets/crafts.json.
 * Emulator Android: 10.0.2.2 = localhost komputer. HP asli: ganti dengan IP laptop (mis. 192.168.1.5).
 */
class CraftRepository(private val context: Context) {

    companion object {
        const val API_URL = "http://10.0.2.2/kreasibekas/api/crafts.php"
        @Volatile private var cache: List<CraftItem>? = null
    }

    private var craftList: List<CraftItem> = cache ?: emptyList()

    fun loadCrafts(): List<CraftItem> {
        cache?.let { craftList = it; return it }
        val list = try {
            loadCraftsFromJson(httpGet(API_URL))
        } catch (e: Exception) {
            loadCraftsFromJson(context.assets.open("crafts.json").bufferedReader().use { it.readText() })
        }
        cache = list
        craftList = list
        return list
    }

    fun loadCraftsFromJson(json: String): List<CraftItem> {
        val arr = JSONObject(json).getJSONArray("data")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            CraftItem(
                id = o.getString("id"),
                title = o.getString("title"),
                category = o.getString("category"),
                difficulty = o.getString("difficulty"),
                tools = strList(o.optJSONArray("tools")),
                materials = strList(o.optJSONArray("materials")),
                steps = strList(o.optJSONArray("steps")),
                duration = o.optInt("duration", 0),
                emoji = o.optString("emoji", "♻️"),
                image = o.optString("image", "")
            )
        }
    }

    fun getAll(): List<CraftItem> = craftList

    fun filterByCategory(cat: String, source: List<CraftItem> = craftList): List<CraftItem> =
        if (cat == "Semua") source else source.filter { it.category == cat }

    fun searchCrafts(query: String, source: List<CraftItem> = craftList): List<CraftItem> {
        val q = query.trim()
        return if (q.isEmpty()) source else source.filter {
            it.title.contains(q, true) || it.category.contains(q, true)
        }
    }

    fun getCraftById(id: String): CraftItem? {
        if (craftList.isEmpty()) loadCrafts()
        return craftList.firstOrNull { it.id == id }
    }

    private fun strList(a: JSONArray?): List<String> =
        if (a == null) emptyList() else (0 until a.length()).map { a.getString(it) }

    private fun httpGet(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 4000; c.readTimeout = 4000
        return try { c.inputStream.bufferedReader().use { it.readText() } } finally { c.disconnect() }
    }
}
