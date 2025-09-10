package com.example.niuma_clock.storage

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.lang.String.format
import com.tencent.mmkv.MMKV
import java.util.Locale

object HolidayLocalStore {
    private val mmkv by lazy { MMKV.defaultMMKV()!! }
    private val gson = Gson()

    private fun keyFor(year: Int, month: Int): String {
        return "holidays_%04d-%02d".format(year, month)
    }

    fun saveMonth(year: Int, month: Int, list: List<HolidayDay>) {
        val json = gson.toJson(list)
        mmkv.encode(keyFor(year, month), json)
    }

    fun loadMonth(year: Int, month: Int): List<HolidayDay>? {
        val json = mmkv.decodeString(keyFor(year, month), null) ?: return null
        val type = object : TypeToken<List<HolidayDay>>() {}.type
        return try {
            gson.fromJson<List<HolidayDay>>(json, type)
        } catch (e: Exception) {
            null
        }
    }

    fun hasMonth(year: Int, month: Int): Boolean {
        return mmkv.containsKey(keyFor(year, month))
    }

    fun deleteMonth(year: Int, month: Int) {
        mmkv.removeValueForKey(keyFor(year, month))
    }
}



