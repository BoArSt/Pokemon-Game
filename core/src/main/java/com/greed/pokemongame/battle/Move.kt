package com.greed.pokemongame.battle

/**
 * Represents a Pokémon-style move.
 * Data is loaded from JSON (see assets/data/moves_gen3.json).
 */
data class Move(
    val name: String,
    val type: Type,
    val category: Category,
    val power: Int?,        // null if status move
    val accuracy: Int?,     // null if always hits
    val pp: Int,
    val effect: String? = null,
    val priority: Int = 0   // default to 0 if not specified
)

/** Pokémon-like elemental types. */
enum class Type {
    NORMAL, FIRE, WATER, GRASS, ELECTRIC, ICE, FIGHTING, POISON,
    GROUND, FLYING, PSYCHIC, BUG, ROCK, GHOST, DRAGON, DARK, STEEL
}

/** Physical, Special, or Status. */
enum class Category { PHYSICAL, SPECIAL, STATUS }
