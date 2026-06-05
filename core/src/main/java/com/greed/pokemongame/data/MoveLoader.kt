package com.greed.pokemongame.data

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.utils.JsonReader
import com.badlogic.gdx.utils.JsonValue
import com.greed.pokemongame.battle.Move
import com.greed.pokemongame.battle.Type
import com.greed.pokemongame.battle.Category

object MoveLoader {
    fun loadMoves(): List<Move> {
        val file = Gdx.files.internal("data/moves.json")
        val root = JsonReader().parse(file)
        val moves = mutableListOf<Move>()

        for (entry: JsonValue in root) {
            val power = if (entry.has("power") && !entry.get("power").isNull) entry.get("power").asInt() else null
            val accuracy = if (entry.has("accuracy") && !entry.get("accuracy").isNull) entry.get("accuracy").asInt() else null
            val effect = if (entry.has("effect") && !entry.get("effect").isNull) entry.get("effect").asString() else null
            val priority = if (entry.has("priority") && !entry.get("priority").isNull) entry.get("priority").asInt() else 0

            moves.add(
                Move(
                    name = entry.getString("name"),
                    type = Type.valueOf(entry.getString("type")),
                    category = Category.valueOf(entry.getString("category")),
                    power = power,
                    accuracy = accuracy,
                    pp = entry.getInt("pp"),
                    effect = effect,
                    priority = priority
                )
            )
        }
        return moves
    }
}
