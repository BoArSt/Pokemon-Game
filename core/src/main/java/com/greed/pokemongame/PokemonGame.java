package com.greed.pokemongame;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.greed.pokemongame.battle.Monster;
import com.greed.pokemongame.battle.Move;
import com.greed.pokemongame.data.MonsterLoader;
import com.greed.pokemongame.data.MoveLoader;
import com.greed.pokemongame.screens.MenuScreen;
import com.greed.pokemongame.screens.ScreenRouter;

import java.util.List;

/**
 * Main entry point for the game.
 * Loads data and sets up the first screen.
 */
public class PokemonGame extends Game {
    public List<Move> allMoves;
    public List<Monster> allMonsters;
    public ScreenRouter router;

    @Override
    public void create() {
        Gdx.app.log("PokemonGame", "create() called");

        try {
            Gdx.app.log("PokemonGame", "Loading moves...");
            allMoves = MoveLoader.INSTANCE.loadMoves();
            Gdx.app.log("PokemonGame", "Moves loaded: " + allMoves.size());

            Gdx.app.log("PokemonGame", "Loading monsters...");
            allMonsters = MonsterLoader.INSTANCE.loadMonsters(allMoves);
            Gdx.app.log("PokemonGame", "Monsters loaded: " + allMonsters.size());

            router = new ScreenRouter(this);
            // Создаем MenuScreen и устанавливаем router
            MenuScreen menuScreen = new MenuScreen();
            menuScreen.setRouter(router);
            setScreen(menuScreen);

            Gdx.app.log("PokemonGame", "MenuScreen set");
        } catch (Exception e) {
            Gdx.app.error("PokemonGame", "Crash during create()", e);
        }
    }

}

