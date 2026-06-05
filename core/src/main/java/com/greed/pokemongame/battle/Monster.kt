package com.greed.pokemongame.battle

/**
 * Represents a Pokémon-style monster.
 */
data class Monster(
    val name: String,
    val type: Type,
    val maxHp: Int,
    val attack: Int,
    val defense: Int,
    val speed: Int,
    val moves: List<Move>
) {
    var hp: Int = maxHp
        private set

    val isFainted: Boolean
        get() = hp <= 0

    fun takeDamage(amount: Int) {
        hp = (hp - amount).coerceAtLeast(0)
    }

    fun heal(amount: Int) {
        hp = (hp + amount).coerceAtMost(maxHp)
    }
}
