package com.example.niuma_clock.utils

import com.example.niuma_clock.storage.HolidayDay
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

object HolidayRepository {
    private val client = OkHttpClient()
    private val gson = Gson()

    suspend fun fetchMonthData(year: Int, month: Int): List<HolidayDay> = withContext(Dispatchers.IO) {
        val ym = "%04d-%02d".format(year, month)
        val url = "https://api.haoshenqi.top/holiday?date=$ym"

        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        val response: Response = client.newCall(request).execute()
        if (!response.isSuccessful) {
            throw IOException("请求失败 code=${response.code}")
        }

        val bodyStr = response.body?.string() ?: throw IOException("空响应")
        val arrType = com.google.gson.reflect.TypeToken.getParameterized(
            List::class.java,
            HolidayDay::class.java
        ).type
        return@withContext gson.fromJson<List<HolidayDay>>(bodyStr, arrType)
    }
}


