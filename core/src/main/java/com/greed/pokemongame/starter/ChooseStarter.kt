package com.greed.pokemongame.starter

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.utils.Json
import com.greed.pokemongame.PokemonGame
import com.greed.pokemongame.screens.ScreenRouter
import com.greed.pokemongame.screens.StarterSelectionScreen

/**
 * Manages the starter Pokémon selection flow.
 *
 * Responsibilities:
 *  - Load starter data from JSON (with hardcoded Gen-3 fallback)
 *  - Launch [StarterSelectionScreen]
 *  - Accept the player's choice via [selectPokemon]
 *  - Notify the rest of the game through [OnStarterChosenListener]
 *
 * The class does NOT depend on [ScreenRouter] for anything other than
 * navigating back to the overworld after a choice is confirmed.
 */
class ChooseStarter(
    private val game:   PokemonGame,
    private val router: ScreenRouter
) {

    // ── Public state ──────────────────────────────────────────────────────

    /** Number of available starter Pokémon. Used by [StarterSelectionScreen]. */
    val starterPokemonCount: Int get() = starters.size

    /** The Pokémon the player just confirmed, or null if none chosen yet. */
    var selectedPokemon: PokemonData? = null
        private set

    /** True while [StarterSelectionScreen] is open. */
    var selectionInProgress: Boolean = false
        private set

    // ── Internal data ─────────────────────────────────────────────────────

    private var starters: Array<PokemonData> = emptyArray()

    /**
     * Optional callback fired immediately after the player confirms a starter.
     * Useful for saving progress, updating the Player object, etc.
     * Set this from [LittlerootScreen] or wherever the flow is triggered.
     */
    var onStarterChosen: OnStarterChosenListener? = null

    // ── Init ──────────────────────────────────────────────────────────────

    init {
        loadStarters()
    }

    // ── JSON loading ──────────────────────────────────────────────────────

    private fun loadStarters() {
        val file = Gdx.files.internal(JSON_PATH)

        if (!file.exists()) {
            Gdx.app.error(TAG, "File not found: ${file.path()} – using fallback")
            useDefaultStarters(); return
        }

        if (file.length() == 0L) {
            Gdx.app.error(TAG, "File is empty: ${file.path()} – using fallback")
            useDefaultStarters(); return
        }

        try {
            val json = Json().apply { setIgnoreUnknownFields(true) }
            val loaded = json.fromJson(Array<PokemonData>::class.java, file.readString())

            if (loaded.isNullOrEmpty()) {
                Gdx.app.error(TAG, "JSON parsed but contained no entries – using fallback")
                useDefaultStarters(); return
            }

            starters = loaded
            Gdx.app.log(TAG, "Loaded ${starters.size} starters from $JSON_PATH")
            starters.forEachIndexed { i, p ->
                Gdx.app.log(TAG, "  [${i + 1}] ${p.name} (${p.type})")
            }

        } catch (e: Exception) {
            Gdx.app.error(TAG, "Failed to parse $JSON_PATH: ${e.message} – using fallback")
            useDefaultStarters()
        }
    }

    /**
     * Gen-3 starters matching the visual order in StarterSelect.png:
     * left ball = Treecko, center ball = Torchic, right ball = Mudkip.
     */
    private fun useDefaultStarters() {
        starters = arrayOf(
            PokemonData(
                name     = "Treecko",
                type     = "GRASS",
                maxHp    = 110,
                attack   = 45,
                defense  = 35,
                speed    = 70,
                moves    = arrayOf("Pound", "Leer", "Absorb", "Quick Attack")
            ),
            PokemonData(
                name     = "Torchic",
                type     = "FIRE",
                maxHp    = 100,
                attack   = 60,
                defense  = 40,
                speed    = 45,
                moves    = arrayOf("Scratch", "Growl", "Ember", "Sand Attack")
            ),
            PokemonData(
                name     = "Mudkip",
                type     = "WATER",
                maxHp    = 120,
                attack   = 70,
                defense  = 50,
                speed    = 40,
                moves    = arrayOf("Tackle", "Growl", "Water Gun", "Mud Slap")
            )
        )
        Gdx.app.log(TAG, "Using ${starters.size} default Gen-3 starters")
    }

    // ── Public API ────────────────────────────────────────────────────────

    /**
     * Opens [StarterSelectionScreen]. Call this from the overworld trigger zone.
     * Does nothing if a selection is already in progress or no starters exist.
     */
    fun startSelection() {
        if (selectionInProgress) {
            Gdx.app.log(TAG, "Selection already in progress – ignoring call")
            return
        }
        if (starters.isEmpty()) {
            Gdx.app.error(TAG, "No starters available – cannot open selection screen")
            return
        }

        selectedPokemon     = null
        selectionInProgress = true
        Gdx.app.log(TAG, "Opening starter selection screen")
        game.setScreen(StarterSelectionScreen(game, this))
    }

    /**
     * Called by [StarterSelectionScreen] when the player confirms a choice.
     * Fires [onStarterChosen], then returns the player to the overworld.
     */
    fun selectPokemon(pokemon: PokemonData) {
        selectedPokemon     = pokemon
        selectionInProgress = false

        Gdx.app.log(TAG, "Player chose: ${pokemon.name} [${pokemon.type}]  " +
            "HP=${pokemon.maxHp}  ATK=${pokemon.attack}  " +
            "DEF=${pokemon.defense}  SPD=${pokemon.speed}")
        Gdx.app.log(TAG, "Moves: ${pokemon.moves.joinToString()}")

        // Notify any listener (e.g. save to Player, Preferences, etc.)
        onStarterChosen?.onChosen(pokemon)

        // Return to the overworld
        router.toOverworld()
    }

    /**
     * Returns the [PokemonData] at [index], or null if out of bounds.
     * Safe to call from [StarterSelectionScreen] render loop.
     */
    fun getPokemonByIndex(index: Int): PokemonData? =
        starters.getOrNull(index)

    /** Returns a defensive copy of the full starters list. */
    fun getStarterPokemons(): List<PokemonData> = starters.toList()

    // ── Listener interface ────────────────────────────────────────────────

    /**
     * Implement this to react when the player picks a starter.
     * Example: add the chosen Pokémon to the Player's team and save to Preferences.
     *
     * ```kotlin
     * chooseStarter.onStarterChosen = ChooseStarter.OnStarterChosenListener { pokemon ->
     *     player.addToTeam(pokemon)
     *     saveGame()
     * }
     * ```
     */
    fun interface OnStarterChosenListener {
        fun onChosen(pokemon: PokemonData)
    }

    // ── Companion ─────────────────────────────────────────────────────────

    companion object {
        private const val TAG       = "ChooseStarter"
        private const val JSON_PATH = "data/pokemons.json"
    }
}
