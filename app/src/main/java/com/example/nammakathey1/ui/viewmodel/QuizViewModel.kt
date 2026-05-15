package com.example.nammakathey1.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nammakathey1.data.model.Hero
import com.example.nammakathey1.data.model.QuizQuestion
import com.example.nammakathey1.data.repository.BadgeStore
import com.example.nammakathey1.data.repository.HeroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class QuizState(
    val hero: Hero? = null,
    val currentIndex: Int = 0,
    val selectedAnswer: Int? = null,
    val score: Int = 0,
    val finished: Boolean = false,
    val badgeAwarded: Boolean = false,
    val isKannada: Boolean = false
) {
    val currentQuestion: QuizQuestion?
        get() = hero?.quiz?.getOrNull(currentIndex)
}

class QuizViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = HeroRepository(app)
    private val badgeStore = BadgeStore(app)

    private val _state = MutableStateFlow(QuizState())
    val state: StateFlow<QuizState> = _state

    fun load(heroId: String, isKannada: Boolean) {
        _state.value = QuizState(hero = repo.getHero(heroId), isKannada = isKannada)
    }

    fun selectAnswer(index: Int) {
        val s = _state.value
        if (s.selectedAnswer != null) return
        val correct = s.currentQuestion?.answerIndex == index
        _state.value = s.copy(
            selectedAnswer = index,
            score = if (correct) s.score + 1 else s.score
        )
    }

    fun nextQuestion() {
        val s = _state.value
        val nextIndex = s.currentIndex + 1
        if (nextIndex >= (s.hero?.quiz?.size ?: 0)) {
            finishQuiz()
        } else {
            _state.value = s.copy(currentIndex = nextIndex, selectedAnswer = null)
        }
    }

    private fun finishQuiz() {
        val s = _state.value
        _state.value = s.copy(finished = true)
        val badgeId = s.hero?.badge?.id ?: return
        viewModelScope.launch {
            badgeStore.awardBadge(badgeId)
            _state.value = _state.value.copy(badgeAwarded = true)
        }
    }
}
