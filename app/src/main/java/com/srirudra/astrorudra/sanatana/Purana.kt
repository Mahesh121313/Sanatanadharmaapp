package com.srirudra.astrorudra.sanatana

data class Purana(
    val id: String,
    val title: String,
    val short: String,
    val overview: String,
    val keyStories: List<Story> = emptyList(),
    val themes: List<String> = emptyList(),
    val practices: List<String> = emptyList(),
    val media: List<MediaItem> = emptyList()
)

data class Story(val title: String, val text: String)
data class MediaItem(val type: String, val url: String) // type: "image"|"audio"|"video"
