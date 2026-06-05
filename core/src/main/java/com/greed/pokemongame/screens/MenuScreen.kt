package com.greed.pokemongame.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable

class MenuScreen : BaseScreen() {

    private lateinit var router: ScreenRouter

    // Only asset not covered by the skin — the full-screen background art
    private lateinit var backgroundTexture: Texture

    fun setRouter(router: ScreenRouter) {
        this.router = router
    }

    override fun show() {
        // Let BaseScreen wire up the input processor to the shared stage
        super.show()

        // ── Background ────────────────────────────────────────────────────
        backgroundTexture = Texture("ui/rayquaza_bg.png").also {
            it.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
        }
        val background = Image(TextureRegionDrawable(TextureRegion(backgroundTexture)))
        background.setFillParent(true)
        stage.addActor(background)

        // ── Title label ───────────────────────────────────────────────────
        // Re-use the font already loaded by the skin; setFontScale is per-actor
        // and does NOT mutate the shared BitmapFont object.
        val titleStyle = Label.LabelStyle(skin.getFont("default-font"), Color.YELLOW)
        val titleLabel = Label("Pokémon", titleStyle).apply {
            setFontScale(4f)
        }

        // ── Buttons ───────────────────────────────────────────────────────
        // TextButton(text, skin) picks the "default" TextButtonStyle we defined
        // in uiskin.json — includes up/down/over drawables and font colour.
        val startButton = TextButton("Start", skin).apply {
            label.setFontScale(3f)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    if (::router.isInitialized) router.toOverworld()
                    else Gdx.app.error("MenuScreen", "Router not initialized!")
                }
            })
        }

        val optionsButton = TextButton("Options", skin).apply {
            label.setFontScale(3f)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    Gdx.app.log("MenuScreen", "Options clicked")
                }
            })
        }

        // ── Layout ────────────────────────────────────────────────────────
        val buttonsTable = Table().apply {
            defaults().pad(40f).width(500f).height(200f)
            add(startButton)
            add(optionsButton)
        }

        val mainTable = Table().apply {
            setFillParent(true)
            add(titleLabel).expandX().center().padTop(200f).row()
            add().expandY().row()                                     // flexible gap
            add(buttonsTable).expandX().center().padBottom(100f)
        }

        stage.addActor(mainTable)
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        stage.act(delta)
        stage.draw()
    }

    override fun resize(width: Int, height: Int) {
        // BaseScreen.resize already calls stage.viewport.update — nothing else needed
        super.resize(width, height)
    }

    override fun dispose() {
        // BaseScreen.dispose handles stage, batch, and skin (which owns the font)
        super.dispose()
        if (::backgroundTexture.isInitialized) backgroundTexture.dispose()
    }
}
