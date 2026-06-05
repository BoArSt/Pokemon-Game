package com.greed.pokemongame.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.utils.viewport.FitViewport
import com.greed.pokemongame.PokemonGame
import com.greed.pokemongame.starter.ChooseStarter
import kotlin.math.abs
import kotlin.math.sin

class StarterSelectionScreen(
    private val game: PokemonGame,
    private val chooseStarter: ChooseStarter
) : Screen {

    companion object {
        // ── Virtual canvas (GBA native resolution) ───────────────────────
        private const val V_WIDTH  = 240f
        private const val V_HEIGHT = 160f

        // ── Sprite sheet regions ──────────────────────────────────────────
        // Background scene occupies the top 240x160 of the texture.
        private const val BG_U = 0; private const val BG_V  = 0
        private const val BG_W = 240; private const val BG_H = 160

        // Pokéball sprite is stored below the scene at y = 160 in the sheet.
        private const val BALL_SHEET_U = 0;  private const val BALL_SHEET_V  = 160
        private const val BALL_SHEET_W = 24; private const val BALL_SHEET_H  = 24

        // ── Pokéball draw size in virtual pixels ──────────────────────────
        private const val BALL_SIZE = 12f

        // ── Ball positions: center X in virtual px, one entry per starter ─
        // These match the three pokéballs visible in StarterSelect.png.
        // Tweak if your PNG differs.
        private val BALL_CENTER_X = floatArrayOf(121f, 133f, 146f)

        // Bottom-left Y of each ball in libGDX coords (Y-up).
        // Balls sit near y = 82 from the top of the 160px image → libGDX y = 160 - 82 - BALL_SIZE
        // The center ball is 4 px higher for a staggered look.
        private val BALL_DRAW_Y = floatArrayOf(
            V_HEIGHT - 86f - BALL_SIZE,   // Treecko
            V_HEIGHT - 82f - BALL_SIZE,   // Torchic (slightly higher)
            V_HEIGHT - 85f - BALL_SIZE    // Mudkip
        )

        private const val BOUNCE_AMP   = 3.5f
        private const val BOUNCE_SPEED = 5.5f

        private const val DIALOG_PAD  =  6f
        private const val DIALOG_Y1   = 40f  // top text line (libGDX Y from bottom)
        private const val LINE_H      =  9f

        private const val INPUT_DELAY = 0.18f
    }

    private lateinit var camera:   OrthographicCamera
    private lateinit var viewport: FitViewport
    private lateinit var batch:    SpriteBatch
    private lateinit var font:     BitmapFont

    private lateinit var texture:    Texture
    private lateinit var background: TextureRegion
    private lateinit var ballRegion: TextureRegion

    private var selectedIndex  = 0
    private var inputCooldown  = 0f
    private var bounceTime     = 0f

    override fun show() {
        camera   = OrthographicCamera()
        viewport = FitViewport(V_WIDTH, V_HEIGHT, camera)
        viewport.apply(true)

        batch = SpriteBatch()

        // Font – scaled tiny to fit inside GBA virtual resolution
        font = try {
            BitmapFont(Gdx.files.internal("skin/default.fnt"), false).also {
                it.region.texture.setFilter(
                    Texture.TextureFilter.Nearest,
                    Texture.TextureFilter.Nearest
                )
                it.data.setScale(0.5f)
            }
        } catch (e: Exception) {
            Gdx.app.error("StarterSelectionScreen", "Custom font not found, using fallback")
            BitmapFont().also { it.data.setScale(0.4f) }
        }

        // Sprite sheet
        texture = Texture(Gdx.files.internal("ui/StarterSelect.png"))
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)

        background = TextureRegion(texture, BG_U, BG_V, BG_W, BG_H)
        ballRegion = TextureRegion(texture,
            BALL_SHEET_U, BALL_SHEET_V,
            BALL_SHEET_W, BALL_SHEET_H
        )
    }

    override fun render(delta: Float) {
        inputCooldown = (inputCooldown - delta).coerceAtLeast(0f)
        bounceTime   += delta

        handleInput()

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        viewport.apply()
        batch.projectionMatrix = camera.combined
        batch.begin()

        batch.draw(background, 0f, 0f, V_WIDTH, V_HEIGHT)

        val count = chooseStarter.starterPokemonCount
        for (i in 0 until count) {
            val bounce = if (i == selectedIndex)
                abs(sin(bounceTime * BOUNCE_SPEED)) * BOUNCE_AMP
            else 0f

            val drawX = BALL_CENTER_X[i] - BALL_SIZE / 2f
            val drawY = BALL_DRAW_Y[i] + bounce

            // Selected ball is full brightness; others are dimmed
            if (i == selectedIndex) batch.setColor(1f, 1f, 1f, 1f)
            else                    batch.setColor(0.45f, 0.45f, 0.45f, 1f)

            batch.draw(ballRegion, drawX, drawY, BALL_SIZE, BALL_SIZE)
        }
        batch.setColor(1f, 1f, 1f, 1f)

        if (selectedIndex < count) {
            font.color = Color.BLACK
            font.draw(
                batch, "v",
                BALL_CENTER_X[selectedIndex] - 2f,
                BALL_DRAW_Y[selectedIndex] - 1f
            )
        }

        val pokemon = chooseStarter.getPokemonByIndex(selectedIndex)
        if (pokemon != null) {
            var ly = DIALOG_Y1

            font.color = Color.BLACK
            font.draw(batch,
                "${pokemon.name}   [${pokemon.type}]",
                DIALOG_PAD, ly
            )
            ly -= LINE_H

            font.draw(batch,
                "HP:${pokemon.maxHp}  ATK:${pokemon.attack}  DEF:${pokemon.defense}  SPD:${pokemon.speed}",
                DIALOG_PAD, ly
            )
            ly -= LINE_H

            val moveLine = pokemon.moves.take(4).joinToString("  ")
            font.draw(batch, moveLine, DIALOG_PAD, ly)
            ly -= LINE_H

            font.color = Color(0.35f, 0.35f, 0.35f, 1f)
            font.draw(batch, "< > Switch    A / Tap center: Choose", DIALOG_PAD, ly)
        }

        batch.end()
    }

    private fun handleInput() {
        if (inputCooldown > 0f) return

        val count = chooseStarter.starterPokemonCount
        if (count == 0) return

        // Keyboard
        when {
            Gdx.input.isKeyJustPressed(Input.Keys.LEFT)  ||
                Gdx.input.isKeyJustPressed(Input.Keys.A)     -> cycle(-1, count)

            Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) ||
                Gdx.input.isKeyJustPressed(Input.Keys.D)     -> cycle(+1, count)

            Gdx.input.isKeyJustPressed(Input.Keys.ENTER) ||
                Gdx.input.isKeyJustPressed(Input.Keys.Z)     ||
                Gdx.input.isKeyJustPressed(Input.Keys.SPACE) -> confirm()
        }

        // Touch: left third = previous, right third = next, center = confirm
        if (Gdx.input.justTouched()) {
            // Map raw screen X to virtual X so layout is viewport-aware
            val tx = Gdx.input.x.toFloat() / Gdx.graphics.width * V_WIDTH
            when {
                tx < V_WIDTH / 3f      -> cycle(-1, count)
                tx > V_WIDTH * 2f / 3f -> cycle(+1, count)
                else                   -> confirm()
            }
        }
    }

    private fun cycle(direction: Int, count: Int) {
        selectedIndex = (selectedIndex + direction + count) % count
        bounceTime    = 0f
        inputCooldown = INPUT_DELAY
    }

    private fun confirm() {
        chooseStarter.getPokemonByIndex(selectedIndex)?.let {
            chooseStarter.selectPokemon(it)
        }
    }

    override fun resize(width: Int, height: Int) { viewport.update(width, height, true) }
    override fun pause()  {}
    override fun resume() {}
    override fun hide()   {}

    override fun dispose() {
        batch.dispose()
        font.dispose()
        texture.dispose()
    }
}
