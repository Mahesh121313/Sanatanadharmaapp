package com.srirudra.astrorudra.temple

data class Temple(
    val id: String,
    val name: String,
    val lat: Double,
    val lng: Double,
    val establishedYear: String? = null,
    val importance: String? = null,
    val short: String = "",
    val overview: String = "",
    val stalaPurana: List<String> = emptyList(),
    val imageUrl: String? = null
)