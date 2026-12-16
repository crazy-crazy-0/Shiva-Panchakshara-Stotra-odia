package com.shivapanchakshara.odia.data

import kotlinx.serialization.Serializable

/** One verse of the stotram, in Odia. */
@Serializable
data class StotramVerse(
    val id: Int,
    /** "Verse-1" … "Verse-5", "Phalashruti". */
    val position: String,
    /** "Stotram" or "Phalashruti" — drives the section headings. */
    val meter: String,
    /** Ready-to-show Odia label, e.g. "ଶ୍ଳୋକ ୩". */
    val label: String,
    /** Verse text in Odia script. */
    val text: String,
    /** Odia meaning (ଅର୍ଥ). */
    val meaning: String,
    /** Where this verse starts in the recording, in ms. 0 means "not timed". */
    val startMs: Long = 0L,
    /** Start of each sung line inside the verse, in ms. */
    val lineStartsMs: List<Long> = emptyList(),
) {
    /** The verse split at its danda, so it prints as the two halves it is chanted in. */
    val lines: List<String>
        get() {
            val cut = text.indexOf('।')
            if (cut <= 0) return listOf(text)
            return listOf(text.substring(0, cut).trim(), text.substring(cut + 1).trim())
        }
}

@Serializable
data class StotramAudio(
    val assetPath: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val sourceUrl: String,
    val rights: String,
    /** The chant opens with an invocation before verse 1; it starts here. */
    val introStartMs: Long = 0L,
    val introLabel: String = "",
)

@Serializable
data class StotramContent(
    val title: String,
    val author: String,
    val language: String,
    val note: String,
    val sourceText: String,
    val verses: List<StotramVerse>,
    val audio: StotramAudio? = null,
)
