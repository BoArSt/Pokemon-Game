package com.greed.pokemongame.screens

import com.badlogic.gdx.Game
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.greed.pokemongame.PokemonGame
import com.greed.pokemongame.battle.*

class BattleScreen(
    private val game: PokemonGame,
    private val router: ScreenRouter
) : BaseScreen() {

    private val font = BitmapFont()

    // Pick monsters from the loaded list
    private val playerMonster = (game.allMonsters.firstOrNull { it.name == "Charmander" }
        ?: game.allMonsters.first()).copy()
    private val enemyMonster = (game.allMonsters.firstOrNull { it.name == "Squirtle" }
        ?: game.allMonsters.last()).copy()

    private val manager = BattleManager(playerMonster, enemyMonster)

    override fun show() {
        super.show()

        val table = Table().apply {
            setFillParent(true)
            bottom().padBottom(16f)
        }

        // Dynamically create buttons for the player's moves
        playerMonster.moves.forEachIndexed { i, move ->
            val btn = TextButton(move.name, skin)
            btn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    manager.selectedMove = move
                    manager.state = BattleState.RESOLVE_TURN
                }
            })
            table.add(btn).width(160f).height(50f).pad(6f)
            if ((i + 1) % 2 == 0) table.row()
        }

        // Add a "Run" button to exit back to overworld
        val runBtn = TextButton("Run", skin)
        runBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                router.toOverworld()
            }
        })
        table.row()
        table.add(runBtn).colspan(2).width(160f).height(50f).pad(6f)

        stage.addActor(table)
    }

    override fun render(delta: Float) {
        manager.update()

        super.render(delta)
        batch.begin()
        font.draw(batch, "${playerMonster.name} HP: ${playerMonster.hp}/${playerMonster.maxHp}", 40f, 420f)
        font.draw(batch, "${enemyMonster.name} HP: ${enemyMonster.hp}/${enemyMonster.maxHp}", 420f, 420f)

        if (manager.state == BattleState.END) {
            val result = when {
                playerMonster.isFainted -> "You lost!"
                enemyMonster.isFainted -> "You won!"
                else -> "Battle ended."
            }
            font.draw(batch, result, 250f, 240f)
        }
        batch.end()
    }

    override fun dispose() {
        super.dispose()
        font.dispose()
    }
}
