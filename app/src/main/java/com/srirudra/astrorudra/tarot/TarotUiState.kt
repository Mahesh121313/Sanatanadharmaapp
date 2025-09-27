package com.srirudra.astrorudra.tarot

data class TarotUiState(
    val picked: List<TarotCardModel> = emptyList<TarotCardModel>(),
    val interpretation: String = "",
    val spreadType: String = "3-card",
    val timestamp: Long? = null
)