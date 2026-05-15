package com.example.nammakathey1.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.nammakathey1.data.model.Hero
import com.example.nammakathey1.data.repository.HeroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class StoryViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = HeroRepository(app)

    private val _hero = MutableStateFlow<Hero?>(null)
    val hero: StateFlow<Hero?> = _hero

    private val _isKannada = MutableStateFlow(false)
    val isKannada: StateFlow<Boolean> = _isKannada

    fun load(heroId: String) {
        _hero.value = repo.getHero(heroId)
    }

    fun toggleLanguage() {
        _isKannada.value = !_isKannada.value
    }
}
