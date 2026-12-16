package com.shivapanchakshara.odia.data

import android.content.res.AssetManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Reads the bundled stotram from assets. There is no network call anywhere in this app:
 * the dataset is shipped inside the APK and parsed once, then cached in memory.
 */
class StotramRepository(private val assets: AssetManager) {

    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var cache: StotramContent? = null

    suspend fun content(): StotramContent = cache ?: withContext(Dispatchers.IO) {
        val raw = assets.open(ASSET_NAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
        json.decodeFromString(StotramContent.serializer(), raw).also { cache = it }
    }

    private companion object {
        const val ASSET_NAME = "stotram_odia.json"
    }
}
