package com.srirudra.astrorudra.tarot

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class TarotViewModel : ViewModel() {

    // public deck state (other files can collectAsState on this)
    private val _deck = MutableStateFlow<List<TarotCardModel>>(emptyList())
    val deck: StateFlow<List<TarotCardModel>> = _deck

    // last pick (list of picked cards)
    private val _picked = MutableStateFlow<List<TarotCardModel>>(emptyList())
    val picked: StateFlow<List<TarotCardModel>> = _picked

    // load (call with context when entering Tarot pick screen)
    fun load(context: Context) {
        if (_deck.value.isEmpty()) {
            viewModelScope.launch {
                val repo = TarotRepository(context)
                _deck.value = repo.loadAll()
            }
        }
    }

    fun shuffleDeck() {
        val shuffled = _deck.value.shuffled(Random(System.currentTimeMillis()))
        _deck.value = shuffled
    }

    /**
     * Pick `count` cards from the top of a shuffled deck. Returns the picked cards.
     */
    fun pickCards(count: Int = 3) {
        val d = _deck.value.ifEmpty { _deck.value } // ensure not empty
        val picks = d.shuffled(Random(System.currentTimeMillis())).take(count)
        _picked.value = picks
    }

    fun clearPicked() {
        _picked.value = emptyList()
    }
}