package com.example.nammakathey1.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.nammakathey1.data.model.District
import com.example.nammakathey1.data.repository.HeroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = HeroRepository(app)

    private val _districts = MutableStateFlow<List<District>>(emptyList())
    val districts: StateFlow<List<District>> = _districts

    init {
        _districts.value = repo.getDistricts()
    }
}
