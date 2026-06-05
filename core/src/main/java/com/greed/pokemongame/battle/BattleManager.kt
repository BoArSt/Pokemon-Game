package com.greed.pokemongame.battle

import kotlin.random.Random

/**
 * Handles turn order, move resolution, and win conditions for Monsters.
 */
class BattleManager(
    val player: Monster,
    val enemy: Monster
) {
    var state: BattleState = BattleState.SELECT_ACTION
    var selectedMove: Move? = null
    private var enemyMove: Move? = null

    fun update() {
        when (state) {
            BattleState.RESOLVE_TURN -> resolveTurn()
            BattleState.CHECK_WIN -> checkWin()
            else -> {}
        }
    }

    private fun resolveTurn() {
        val playerMove = selectedMove ?: return
        enemyMove = enemy.moves.random()

        // Decide order: priority > speed > random
        val first: Pair<Monster, Move>
        val second: Pair<Monster, Move>

        if (playerMove.priority != enemyMove!!.priority) {
            if (playerMove.priority > enemyMove!!.priority) {
                first = player to playerMove
                second = enemy to enemyMove!!
            } else {
                first = enemy to enemyMove!!
                second = player to playerMove
            }
        } else if (player.speed != enemy.speed) {
            if (player.speed > enemy.speed) {
                first = player to playerMove
                second = enemy to enemyMove!!
            } else {
                first = enemy to enemyMove!!
                second = player to playerMove
            }
        } else {
            if (Random.nextBoolean()) {
                first = player to playerMove
                second = enemy to enemyMove!!
            } else {
                first = enemy to enemyMove!!
                second = player to playerMove
            }
        }

        performMove(first.first, first.second, if (first.first == player) enemy else player)
        if (!enemy.isFainted && !player.isFainted) {
            performMove(second.first, second.second, if (second.first == player) enemy else player)
        }

        state = BattleState.CHECK_WIN
    }

    private fun performMove(user: Monster, move: Move, target: Monster) {
        // Accuracy check
        if (move.accuracy != null && Random.nextInt(100) >= move.accuracy) {
            println("${user.name} used ${move.name}, but it missed!")
            return
        }

        if (move.power != null) {
            // Simple damage formula: ( (2 * Atk / Def) * Power / 5 ) + random variance
            val attackStat = user.attack
            val defenseStat = target.defense
            val baseDamage = ((2f * attackStat / defenseStat) * move.power / 5f).toInt()
            val variance = Random.nextInt(85, 101) / 100f // 0.85–1.0
            val damage = (baseDamage * variance).toInt().coerceAtLeast(1)

            target.takeDamage(damage)
            println("${user.name} used ${move.name}! It dealt $damage damage.")
        } else {
            // Status move (no direct damage)
            println("${user.name} used ${move.name}! ${move.effect ?: ""}")
        }
    }

    private fun checkWin() {
        if (player.isFainted || enemy.isFainted) {
            state = BattleState.END
        } else {
            state = BattleState.SELECT_ACTION
        }
    }
}
