package com.example.niuma_clock.storage

import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken
import com.tencent.mmkv.MMKV
import java.util.Locale

object HolidayLocalStore {
    private val mmkv by lazy { MMKV.defaultMMKV() }
    private val gson = Gson()
    private val listType = object : TypeToken<List<HolidayDay?>>() {}.type

    private fun keyFor(year: Int, month: Int): String =
        String.format(Locale.ROOT, "holidays_%04d-%02d", year, month)

    fun saveMonth(year: Int, month: Int, list: List<HolidayDay>) {
        mmkv.encode(keyFor(year, month), gson.toJson(list))
    }

    fun loadMonth(year: Int, month: Int): List<HolidayDay>? {
        val json = mmkv.decodeString(keyFor(year, month), null) ?: return null
        return try {
            gson.fromJson<List<HolidayDay?>>(json, listType)?.filterNotNull()
        } catch (_: JsonParseException) {
            null
        }
    }
}
