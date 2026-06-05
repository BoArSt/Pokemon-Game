package com.greed.pokemongame.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.utils.Array as GdxArray
import com.badlogic.gdx.utils.viewport.ScreenViewport

open class BaseScreen : ScreenAdapter() {

    protected val batch = SpriteBatch()
    protected open val stage = Stage(ScreenViewport(), batch)

    /**
     * Skin loaded once per screen.
     * Font is loaded manually because default.fnt is a 2-page bitmap font,
     * which LibGDX's Skin JSON deserializer cannot handle — it only supports
     * single-page fonts when declared inside uiskin.json.
     */
    protected val skin: Skin = buildSkin()

    // ── Skin construction ──────────────────────────────────────────────────

    private fun buildSkin(): Skin {
        return try {
            loadSkinWithFont()
        } catch (e: Exception) {
            Gdx.app.error("BaseScreen", "Skin/font load failed, using fallback: ${e.message}")
            createFallbackSkin()
        }
    }

    private fun loadSkinWithFont(): Skin {
        // 1. Load the multi-page bitmap font manually.
        //    BitmapFont(FileHandle, Array<TextureRegion>, flip) lets us supply
        //    both pages ourselves — the only reliable way with a pages=2 font.
        val font = loadMultiPageFont()

        // 2. Load the skin JSON (which no longer contains a BitmapFont entry).
        val skin = Skin(Gdx.files.internal("skin/uiskin.json"))

        // 3. Inject the font into the skin under the name used in the JSON styles.
        skin.add("default-font", font)

        // 4. Refresh styles so they actually use the injected font object.
        refreshLabelStyle(skin, font)
        refreshTextButtonStyle(skin, font)

        Gdx.app.log("BaseScreen", "Skin loaded successfully with multi-page font")
        return skin
    }

    /**
     * Loads default.fnt together with its two page textures (font_0.png,
     * font_1.png). All three files must live in assets/skin/.
     */
    private fun loadMultiPageFont(): BitmapFont {
        // BitmapFontData parses the .fnt file but does NOT load textures itself.
        // flip = false: standard Y-down coords that LibGDX Stage/SpriteBatch expect.
        val data = BitmapFont.BitmapFontData(Gdx.files.internal("skin/default.fnt"), false)

        val page0 = Texture(Gdx.files.internal("skin/font_0.png")).also {
            it.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
        }
        val page1 = Texture(Gdx.files.internal("skin/font_1.png")).also {
            it.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
        }

        // BitmapFont(BitmapFontData, Array<TextureRegion>, integer) expects
        // com.badlogic.gdx.utils.Array — NOT a Kotlin/Java native array.
        // integer = false means floating-point glyph positions (smoother rendering).
        val pageRegions = GdxArray<TextureRegion>()
        pageRegions.add(TextureRegion(page0))
        pageRegions.add(TextureRegion(page1))
        return BitmapFont(data, pageRegions, false)
    }

    // ── Style helpers ──────────────────────────────────────────────────────

    private fun refreshLabelStyle(skin: Skin, font: BitmapFont) {
        val style = Label.LabelStyle()
        style.font = font
        style.fontColor = com.badlogic.gdx.graphics.Color.WHITE
        skin.add("default", style)
    }

    private fun refreshTextButtonStyle(skin: Skin, font: BitmapFont) {
        // GET the existing style so we keep the up/down/over drawables
        // that uiskin.json already loaded from the atlas.
        // Creating a new style would wipe them out and leave no button background.
        val style = skin.get("default", TextButton.TextButtonStyle::class.java)
        style.font          = font
        style.fontColor     = com.badlogic.gdx.graphics.Color.BLACK
        style.downFontColor = com.badlogic.gdx.graphics.Color.GRAY
        style.overFontColor = com.badlogic.gdx.graphics.Color.DARK_GRAY
        // no skin.add() needed — we mutated the object that is already registered
    }

    // ── Fallback (no assets at all) ────────────────────────────────────────

    private fun createFallbackSkin(): Skin {
        val fallbackSkin = Skin()
        val font = BitmapFont()

        fallbackSkin.add("default-font", font)

        val labelStyle = Label.LabelStyle()
        labelStyle.font = font
        labelStyle.fontColor = com.badlogic.gdx.graphics.Color.WHITE
        fallbackSkin.add("default", labelStyle)

        val buttonStyle = TextButton.TextButtonStyle()
        buttonStyle.font          = font
        buttonStyle.fontColor     = com.badlogic.gdx.graphics.Color.WHITE
        buttonStyle.downFontColor = com.badlogic.gdx.graphics.Color.GRAY
        buttonStyle.overFontColor = com.badlogic.gdx.graphics.Color.LIGHT_GRAY
        fallbackSkin.add("default", buttonStyle)

        return fallbackSkin
    }

    // ── Screen lifecycle ───────────────────────────────────────────────────

    override fun show() {
        Gdx.input.inputProcessor = stage
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.2f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        stage.act(delta)
        stage.draw()
    }

    override fun resize(width: Int, height: Int) {
        stage.viewport.update(width, height, true)
    }

    override fun dispose() {
        stage.dispose()
        batch.dispose()
        try { skin.dispose() } catch (e: Exception) {
            Gdx.app.error("BaseScreen", "Error disposing skin: ${e.message}")
        }
    }
}
