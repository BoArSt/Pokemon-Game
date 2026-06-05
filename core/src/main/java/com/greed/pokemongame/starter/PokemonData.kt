package com.greed.pokemongame.starter

import com.badlogic.gdx.utils.Json
import com.badlogic.gdx.utils.JsonValue
import com.badlogic.gdx.utils.Json.Serializable

// Класс для сериализации JSON - должен быть открытым и иметь пустой конструктор
open class PokemonData : Serializable {
    var name: String = ""
    var type: String = ""
    var maxHp: Int = 0
    var attack: Int = 0
    var defense: Int = 0
    var speed: Int = 0
    var moves: Array<String> = emptyArray()

    // Пустой конструктор для LibGDX Json
    constructor()

    // Конструктор с параметрами
    constructor(
        name: String,
        type: String,
        maxHp: Int,
        attack: Int,
        defense: Int,
        speed: Int,
        moves: Array<String>
    ) {
        this.name = name
        this.type = type
        this.maxHp = maxHp
        this.attack = attack
        this.defense = defense
        this.speed = speed
        this.moves = moves
    }

    // Для сериализации LibGDX
    override fun write(json: Json) {
        json.writeValue("name", name)
        json.writeValue("type", type)
        json.writeValue("maxHp", maxHp)
        json.writeValue("attack", attack)
        json.writeValue("defense", defense)
        json.writeValue("speed", speed)
        json.writeValue("moves", moves)
    }

    // Для десериализации LibGDX
    override fun read(json: Json, jsonData: JsonValue) {
        name = jsonData.getString("name", "")
        type = jsonData.getString("type", "")
        maxHp = jsonData.getInt("maxHp", 0)
        attack = jsonData.getInt("attack", 0)
        defense = jsonData.getInt("defense", 0)
        speed = jsonData.getInt("speed", 0)

        // Читаем массив moves
        val movesArray = jsonData.get("moves")
        if (movesArray != null && movesArray.isArray) {
            moves = Array(movesArray.size) { i -> movesArray.get(i).asString() }
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as PokemonData

        if (name != other.name) return false
        if (type != other.type) return false
        if (maxHp != other.maxHp) return false
        if (attack != other.attack) return false
        if (defense != other.defense) return false
        if (speed != other.speed) return false
        if (!moves.contentEquals(other.moves)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = name.hashCode()
        result = 31 * result + type.hashCode()
        result = 31 * result + maxHp
        result = 31 * result + attack
        result = 31 * result + defense
        result = 31 * result + speed
        result = 31 * result + moves.contentHashCode()
        return result
    }

    override fun toString(): String {
        return "PokemonData(name='$name', type='$type', maxHp=$maxHp, attack=$attack, defense=$defense, speed=$speed, moves=${moves.contentToString()})"
    }
}
