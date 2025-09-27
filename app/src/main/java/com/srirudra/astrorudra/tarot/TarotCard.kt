package com.srirudra.astrorudra.tarot

// Simple, stable tarot card model used everywhere
data class TarotCardModel(
    val id: String,
    val name: String,
    val description: String,
    val upright: String? = null,
    val reversed: String? = null
)