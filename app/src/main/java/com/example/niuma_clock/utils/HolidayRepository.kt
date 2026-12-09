package com.example.niuma_clock.utils

import com.example.niuma_clock.storage.HolidayDay
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object HolidayRepository {
    private val client = OkHttpClient.Builder().callTimeout(10, TimeUnit.SECONDS).build()
    private val gson = Gson()
    private val listType = object : TypeToken<List<HolidayDay?>>() {}.type

    suspend fun fetchMonthData(year: Int, month: Int): List<HolidayDay> = suspendCancellableCoroutine { continuation ->
        val ym = String.format(Locale.ROOT, "%04d-%02d", year, month)
        val request = Request.Builder().url("https://api.haoshenqi.top/holiday?date=$ym").build()
        val call = client.newCall(request)
        continuation.invokeOnCancellation { call.cancel() }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                continuation.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                try {
                    val days = response.use {
                        if (!it.isSuccessful) throw IOException("假日服务错误：${it.code}")
                        val body = it.body?.charStream() ?: throw IOException("假日服务返回空响应")
                        gson.fromJson<List<HolidayDay?>>(body, listType).orEmpty().filterNotNull()
                    }
                    continuation.resume(days)
                } catch (e: IOException) {
                    continuation.resumeWithException(e)
                } catch (e: JsonParseException) {
                    continuation.resumeWithException(IOException("假日服务数据无效", e))
                }
            }
        })
    }
}
