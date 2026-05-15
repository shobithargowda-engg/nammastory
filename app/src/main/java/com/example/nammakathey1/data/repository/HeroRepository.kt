package com.example.nammakathey1.data.repository

import android.content.Context
import com.example.nammakathey1.data.model.District
import com.example.nammakathey1.data.model.Hero
import com.google.gson.Gson
import com.google.gson.JsonObject

class HeroRepository(private val context: Context) {

    private val data: JsonObject by lazy {
        val json = context.assets.open("heroes.json").bufferedReader().use { it.readText() }
        Gson().fromJson(json, JsonObject::class.java)
    }

    fun getDistricts(): List<District> {
        val arr = data.getAsJsonArray("districts")
        return Gson().fromJson(arr, Array<District>::class.java).toList()
    }

    fun getHeroesForDistrict(districtId: String): List<Hero> {
        val arr = data.getAsJsonArray("heroes")
        val all = Gson().fromJson(arr, Array<Hero>::class.java).toList()
        return all.filter { it.districtId == districtId }
    }

    fun getHero(heroId: String): Hero? {
        val arr = data.getAsJsonArray("heroes")
        val all = Gson().fromJson(arr, Array<Hero>::class.java).toList()
        return all.find { it.id == heroId }
    }
}
