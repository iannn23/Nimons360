package com.example.ms1_k03_pet.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Menyimpan pinned families secara lokal menggunakan SharedPreferences + Gson.
 * Tidak memerlukan Room/KSP/kapt.
 */
class PinnedFamilyManager(context: Context) {

    private val prefs = context.getSharedPreferences("pinned_families", Context.MODE_PRIVATE)
    private val gson = Gson()

    data class PinnedFamily(
        val familyId: Int,
        val familyName: String,
        val iconUrl: String
    )

    // Ambil semua pinned families
    fun getAllPinned(): List<PinnedFamily> {
        val json = prefs.getString("pinned_list", "[]") ?: "[]"
        val type = object : TypeToken<List<PinnedFamily>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    // Cek apakah family sudah dipin
    fun isPinned(familyId: Int): Boolean {
        return getAllPinned().any { it.familyId == familyId }
    }

    // Pin family
    fun pinFamily(familyId: Int, familyName: String, iconUrl: String) {
        val list = getAllPinned().toMutableList()
        if (!list.any { it.familyId == familyId }) {
            list.add(PinnedFamily(familyId, familyName, iconUrl))
            saveList(list)
        }
    }

    // Unpin family
    fun unpinFamily(familyId: Int) {
        val list = getAllPinned().toMutableList()
        list.removeAll { it.familyId == familyId }
        saveList(list)
    }

    // Toggle pin/unpin
    fun togglePin(familyId: Int, familyName: String, iconUrl: String) {
        if (isPinned(familyId)) unpinFamily(familyId)
        else pinFamily(familyId, familyName, iconUrl)
    }

    // Ambil hanya ID yang dipin
    fun getPinnedIds(): Set<Int> {
        return getAllPinned().map { it.familyId }.toSet()
    }

    private fun saveList(list: List<PinnedFamily>) {
        prefs.edit().putString("pinned_list", gson.toJson(list)).apply()
    }
}