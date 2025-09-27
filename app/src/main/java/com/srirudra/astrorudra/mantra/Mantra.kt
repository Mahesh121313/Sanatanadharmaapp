package com.srirudra.astrorudra.mantra

/**
 * Lightweight model matching your mantras.json.
 * Fields mostly nullable to match your existing data and uses.
 */
data class Mantra(
    val id: String,
    val title: String,
    val text: String? = null,
    val transliteration: String? = null,
    val meaning: String? = null,
    val source: String? = null,
    val audioUrl: String? = null,
    val rawAudioResource: String? = null,
    val tags: List<String> = emptyList()
)