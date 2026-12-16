package com.shivapanchakshara.odia.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.stotramDataStore: DataStore<Preferences> by preferencesDataStore(name = "stotram")

/**
 * Preferences: type size, meaning visibility, path count, and the sync marks the
 * reader sets while listening.
 */
class StotramPrefs(private val context: Context) {

    val fontScale: Flow<Float> =
        context.stotramDataStore.data.map { it[KEY_FONT_SCALE] ?: DEFAULT_FONT_SCALE }

    val showMeaning: Flow<Boolean> =
        context.stotramDataStore.data.map { it[KEY_SHOW_MEANING] ?: true }

    val jaapCount: Flow<Int> =
        context.stotramDataStore.data.map { it[KEY_JAAP_COUNT] ?: 0 }

    /** verse id -> where that verse starts in the recording, in ms. */
    val marks: Flow<Map<Int, Long>> =
        context.stotramDataStore.data.map { decode(it[KEY_MARKS]) }

    suspend fun setFontScale(value: Float) {
        context.stotramDataStore.edit {
            it[KEY_FONT_SCALE] = value.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        }
    }

    suspend fun setShowMeaning(value: Boolean) {
        context.stotramDataStore.edit { it[KEY_SHOW_MEANING] = value }
    }

    suspend fun incrementJaap() {
        context.stotramDataStore.edit { prefs ->
            prefs[KEY_JAAP_COUNT] = (prefs[KEY_JAAP_COUNT] ?: 0) + 1
        }
    }

    suspend fun resetJaap() {
        context.stotramDataStore.edit { it[KEY_JAAP_COUNT] = 0 }
    }

    suspend fun setMark(verseId: Int, positionMs: Long) {
        context.stotramDataStore.edit { prefs ->
            val marks = decode(prefs[KEY_MARKS]).toMutableMap()
            marks[verseId] = positionMs
            prefs[KEY_MARKS] = encode(marks)
        }
    }

    suspend fun clearMarks() {
        context.stotramDataStore.edit { it.remove(KEY_MARKS) }
    }

    private fun decode(raw: String?): Map<Int, Long> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(';').mapNotNull { pair ->
            val parts = pair.split(':')
            val id = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
            val ms = parts.getOrNull(1)?.toLongOrNull() ?: return@mapNotNull null
            id to ms
        }.toMap()
    }

    private fun encode(marks: Map<Int, Long>): String =
        marks.entries.sortedBy { it.key }.joinToString(";") { "${it.key}:${it.value}" }

    companion object {
        const val DEFAULT_FONT_SCALE = 1.0f
        const val MIN_FONT_SCALE = 0.85f
        const val MAX_FONT_SCALE = 1.9f
        const val FONT_STEP = 0.15f

        private val KEY_FONT_SCALE = floatPreferencesKey("font_scale")
        private val KEY_SHOW_MEANING = booleanPreferencesKey("show_meaning")
        private val KEY_JAAP_COUNT = intPreferencesKey("jaap_count")
        private val KEY_MARKS = stringPreferencesKey("sync_marks")
    }
}
