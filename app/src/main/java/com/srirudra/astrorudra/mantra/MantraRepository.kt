package com.srirudra.astrorudra.mantra

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStreamReader

/**
 * Simple repository: loads mantras from assets/mantras.json
 * Add remote fetching later if you want.
 */
class MantraRepository(private val ctx: Context) {

    /**
     * Reads app/src/main/assets/mantras.json and parses into List<Mantra>.
     * Returns emptyList() on error.
     */
    suspend fun loadAll(assetName: String = "mantras.json"): List<Mantra> {
        return withContext(Dispatchers.IO) {
            try {
                ctx.assets.open(assetName).use { stream ->
                    InputStreamReader(stream, Charsets.UTF_8).use { reader ->
                        val type = object : TypeToken<List<Mantra>>() {}.type
                        val list: List<Mantra>? = Gson().fromJson(reader, type)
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