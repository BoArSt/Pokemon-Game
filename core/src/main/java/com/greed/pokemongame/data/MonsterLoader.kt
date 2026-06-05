package com.greed.pokemongame.data

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.utils.JsonReader
import com.badlogic.gdx.utils.JsonValue
import com.greed.pokemongame.battle.Monster
import com.greed.pokemongame.battle.Move
import com.greed.pokemongame.battle.Type

object MonsterLoader {
    fun loadMonsters(allMoves: List<Move>): List<Monster> {
        val file = Gdx.files.internal("data/pokemons.json")
        val root = JsonReader().parse(file)
        val monsters = mutableListOf<Monster>()

        for (entry: JsonValue in root) {
            val moveNames = entry.get("moves").asStringArray()
            val moves = allMoves.filter { it.name in moveNames }

            monsters.add(
                Monster(
                    name = entry.getString("name"),
                    type = Type.valueOf(entry.getString("type")),
                    maxHp = entry.getInt("maxHp"),
                    attack = entry.getInt("attack"),
                    defense = entry.getInt("defense"),
                    speed = entry.getInt("speed"),
                    moves = moves
                )
            )
        }
        return monsters
    }
}
