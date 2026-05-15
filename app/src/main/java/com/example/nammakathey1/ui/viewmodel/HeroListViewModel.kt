package com.example.nammakathey1.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.nammakathey1.data.model.Hero
import com.example.nammakathey1.data.repository.HeroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class HeroListViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = HeroRepository(app)

    private val _heroes = MutableStateFlow<List<Hero>>(emptyList())
    val heroes: StateFlow<List<Hero>> = _heroes

    private val _districtName = MutableStateFlow("")
    val districtName: StateFlow<String> = _districtName

    fun load(districtId: String) {
        _heroes.value = repo.getHeroesForDistrict(districtId)
        _districtName.value = repo.getDistricts().find { it.id == districtId }?.name ?: districtId
    }
}
