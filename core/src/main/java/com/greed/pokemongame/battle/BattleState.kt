package com.greed.pokemongame.battle

/**
 * High-level states of a battle.
 * Used by BattleManager to control the flow.
 */
enum class BattleState {
    /** Waiting for the player to choose a move or action */
    SELECT_ACTION,

    /** Resolving the chosen moves (player + enemy) */
    RESOLVE_TURN,

    /** After moves are resolved, check if anyone fainted */
    CHECK_WIN,

    /** Battle is finished (victory, defeat, or escape) */
    END
}
