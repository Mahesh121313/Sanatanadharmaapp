package com.srirudra.astrorudra.sanatana

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class PuranaUiState(
    val loading: Boolean = true,
    val puranas: List<Purana> = emptyList()
)

class PuranaViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = PuranaRepository(app.applicationContext)

    private val _ui = MutableStateFlow(PuranaUiState())
    val ui: StateFlow<PuranaUiState> = _ui

    init {
        loadAll()
    }

    private fun loadAll() {
        viewModelScope.launch {
            _ui.value = _ui.value.copy(loading = true)
            val list = try { repo.loadAll() } catch (t: Throwable) { t.printStackTrace(); emptyList() }
            _ui.value = PuranaUiState(loading = false, puranas = list)
        }
    }

    fun findById(id: String): Purana? = _ui.value.puranas.firstOrNull { it.id == id }
}