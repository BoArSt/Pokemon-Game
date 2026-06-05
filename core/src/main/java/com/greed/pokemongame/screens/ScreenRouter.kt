package com.greed.pokemongame.screens

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.greed.pokemongame.PokemonGame

class ScreenRouter(private val game: PokemonGame) {

    //fun toMenu() {
       // Gdx.app.log("Router", "Switching to MenuScreen")
       // game.setScreen(MenuScreen(game, this))
   // }

    fun toOverworld() {
        game.setScreen(LittlerootScreen(game, this))
    }

    fun toBattle() {
        game.setScreen(BattleScreen(game, this))
    }
}
