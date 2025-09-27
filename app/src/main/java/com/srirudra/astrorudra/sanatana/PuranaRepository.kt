package com.srirudra.astrorudra.sanatana

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStreamReader

class PuranaRepository(private val ctx: Context) {
    suspend fun loadAll(assetName: String = "puranas.json"): List<Purana> {
        return withContext(Dispatchers.IO) {
            try {
                ctx.assets.open(assetName).use { stream ->
                    InputStreamReader(stream, Charsets.UTF_8).use { reader ->
                        val type = object : TypeToken<List<Purana>>() {}.type
                        val list: List<Purana>? = Gson().fromJson(reader, type)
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