package com.kreasibekas.diy

import android.content.Context
import android.content.SharedPreferences

class FavoriteManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("favorites", Context.MODE_PRIVATE)

    fun saveFavorite(id: String) {
        prefs.edit().putStringSet("ids", getAllFavorites().toMutableSet().apply { add(id) }).apply()
    }
    fun removeFavorite(id: String) {
        prefs.edit().putStringSet("ids", getAllFavorites().toMutableSet().apply { remove(id) }).apply()
    }
    fun isFavorite(id: String): Boolean = getAllFavorites().contains(id)
    fun getAllFavorites(): Set<String> = HashSet(prefs.getStringSet("ids", emptySet()) ?: emptySet())
}
