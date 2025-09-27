package com.srirudra.astrorudra.temple

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class TempleUiState(val temples: List<Temple> = emptyList())

class TempleViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = TempleRepository(app.applicationContext)
    private val _ui = MutableStateFlow(TempleUiState())
    val ui: StateFlow<TempleUiState> = _ui

    init {
        viewModelScope.launch {
            val list = repo.loadAll()
            _ui.value = TempleUiState(temples = list)
        }
    }

    fun findById(id: String): Temple? = _ui.value.temples.firstOrNull { it.id == id }
}