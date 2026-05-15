package com.example.nammakathey1.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.nammakathey1.data.model.Badge
import com.example.nammakathey1.data.repository.BadgeStore
import com.example.nammakathey1.data.repository.HeroRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class BadgesViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = HeroRepository(app)
    private val badgeStore = BadgeStore(app)

    private val allBadges: List<Badge> by lazy {
        val json = com.google.gson.Gson()
        val assets = app.assets.open("heroes.json").bufferedReader().use { it.readText() }
        val obj = json.fromJson(assets, com.google.gson.JsonObject::class.java)
        val heroes = json.fromJson(obj.getAsJsonArray("heroes"), Array<com.example.nammakathey1.data.model.Hero>::class.java)
        heroes.map { it.badge }
    }

    val badgesWithStatus: Flow<List<Pair<Badge, Boolean>>> =
        badgeStore.earnedBadgeIds.combine(kotlinx.coroutines.flow.flowOf(allBadges)) { earned, all ->
            all.map { badge -> badge to (badge.id in earned) }
        }
}
