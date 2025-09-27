package com.srirudra.astrorudra.tarot

import android.content.Context

class TarotRepository(private val ctx: Context) {

    // Small fallback deck; expand or load from assets/tarot_cards.json as you like
    fun loadAll(): List<TarotCardModel> = listOf(
        TarotCardModel("0", "The Fool", "New beginnings, spontaneity, leap of faith.",
            upright = "Begin fresh with curiosity.",
            reversed = "Hesitation; proceed carefully."),
        TarotCardModel("1", "The Magician", "Power and resourcefulness.",
            upright = "Use your skills to act.",
            reversed = "Scattered energy; focus."),
        TarotCardModel("2", "The High Priestess", "Intuition, inner voice, mystery.",
            upright = "Listen inward.",
            reversed = "Hidden information."),
        TarotCardModel("3", "The Empress", "Nurturing, creativity, abundance.",
            upright = "Create, nurture and grow.",
            reversed = "Creative block."),
        TarotCardModel("4", "The Emperor", "Authority, structure, leadership.",
            upright = "Take disciplined action.",
            reversed = "Rigid thinking."),
        TarotCardModel("5", "The Hierophant", "Tradition, teaching, structure.",
            upright = "Learn from tradition.",
            reversed = "Question received wisdom."),
        TarotCardModel("6", "The Lovers", "Union, choice, meaningful relationships.",
            upright = "Connection and harmony.",
            reversed = "Imbalance or indecision."),
        TarotCardModel("7", "The Chariot", "Willpower, victory through discipline.",
            upright = "Drive forward with focus.",
            reversed = "Scattered will.")
        // add more cards here...
    )
}