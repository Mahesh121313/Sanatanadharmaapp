package com.srirudra.astrorudra.temple

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStreamReader

class TempleRepository(private val ctx: Context) {
    suspend fun loadAll(assetName: String = "temples.json"): List<Temple> {
        return withContext(Dispatchers.IO) {
            try {
                ctx.assets.open(assetName).use { stream ->
                    InputStreamReader(stream, Charsets.UTF_8).use { reader ->
                        val type = object : TypeToken<List<Temple>>() {}.type
                        val list: List<Temple>? = Gson().fromJson(reader, type)
                        list ?: emptyList()
                    }
                }
            } catch (t: Throwable) {
                t.printStackTrace()
                emptyList()
            }
        }
    }
}