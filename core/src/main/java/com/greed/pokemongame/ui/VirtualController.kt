// VirtualController.kt
package com.greed.pokemongame.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.math.Rectangle

class VirtualController {

    // Direction buttons (D-Pad) - 3x size (192px)
    val upButton = Rectangle()
    val downButton = Rectangle()
    val leftButton = Rectangle()
    val rightButton = Rectangle()

    // Action buttons (A/B) - 2.5x size (160px)
    val aButton = Rectangle()  // Bottom-right (primary)
    val bButton = Rectangle()  // Top-left (secondary)


    // Touch tracking
    private var touchId = -1
    var currentDirection = Direction.NONE
    var aPressed = false
    private var aJustPressed = false
    var bPressed = false

    // Button sizes
    private val directionButtonSize = 192f  // 3x original (64 * 3 = 192)
    private val actionButtonSize = 160f     // 2.5x original (64 * 2.5 = 160)

    // Button textures - we'll create gray transparent circles
    private val directionButtonTexture: Texture
    private val directionButtonRegion: TextureRegion
    private val actionButtonTexture: Texture
    private val actionButtonRegion: TextureRegion

    // Font for labels
    private val font: BitmapFont

    enum class Direction {
        UP, DOWN, LEFT, RIGHT, NONE
    }

    init {
        // Create direction button texture (gray transparent circle)
        directionButtonTexture = createButtonTexture(
            directionButtonSize.toInt(),
            Color(0.3f, 0.3f, 0.3f, 0.6f)  // Gray with 60% opacity
        )
        directionButtonRegion = TextureRegion(directionButtonTexture)

        // Create action button texture (gray transparent circle)
        actionButtonTexture = createButtonTexture(
            actionButtonSize.toInt(),
            Color(0.4f, 0.4f, 0.4f, 0.7f)  // Slightly lighter gray with 70% opacity
        )
        actionButtonRegion = TextureRegion(actionButtonTexture)

        // Initialize font
        font = BitmapFont()
        font.color = Color.WHITE
        font.data.setScale(2.5f) // Larger font for better visibility

        // Initial button positions
        updateButtonPositions(Gdx.graphics.width, Gdx.graphics.height)
    }

    private fun createButtonTexture(size: Int, color: Color): Texture {
        val pixmap = com.badlogic.gdx.graphics.Pixmap(size, size,
            com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888)

        // Draw a gray transparent circle
        pixmap.setColor(color)
        pixmap.fillCircle(size/2, size/2, size/2 - 5)

        // Optional: Add a subtle border
        pixmap.setColor(Color(0.2f, 0.2f, 0.2f, 0.8f))
        pixmap.drawCircle(size/2, size/2, size/2 - 3)

        val texture = Texture(pixmap)
        pixmap.dispose()
        return texture
    }

    fun updateButtonPositions(screenWidth: Int, screenHeight: Int) {
        val padding = 40f

        // Position D-pad on left side (cross pattern)
        val dpadCenterX = padding + directionButtonSize
        val dpadCenterY = padding + directionButtonSize

        // D-pad buttons in cross pattern
        upButton.set(
            dpadCenterX - directionButtonSize/2,
            dpadCenterY + directionButtonSize/2,
            directionButtonSize,
            directionButtonSize
        )
        downButton.set(
            dpadCenterX - directionButtonSize/2,
            dpadCenterY - directionButtonSize * 1.5f,
            directionButtonSize,
            directionButtonSize
        )
        leftButton.set(
            dpadCenterX - directionButtonSize * 1.5f,
            dpadCenterY - directionButtonSize/2,
            directionButtonSize,
            directionButtonSize
        )
        rightButton.set(
            dpadCenterX + directionButtonSize/2,
            dpadCenterY - directionButtonSize/2,
            directionButtonSize,
            directionButtonSize
        )

        // Position A/B buttons on right side in staggered layout (like old consoles)
        // B button (top-left, secondary) - slightly upper and left
        // A button (bottom-right, primary) - slightly lower and right

        val actionPadding = 40f
        val actionSpacing = 30f  // Spacing between buttons

// B button (left/top in GameBoy style)
        bButton.set(
            screenWidth - actionButtonSize * 2 - actionPadding - actionSpacing,
            actionPadding + actionButtonSize * 0.5f,  // Higher position
            actionButtonSize,
            actionButtonSize
        )

// A button (right/bottom in GameBoy style)
        aButton.set(
            screenWidth - actionButtonSize - actionPadding,
            actionPadding,  // Lower position
            actionButtonSize,
            actionButtonSize
        )
    }

    fun update() {
        // Reset button states
        aPressed = false
        bPressed = false
        aJustPressed = false
        if (Gdx.input.justTouched()) {
            val touchX = Gdx.input.x.toFloat()
            val touchY = Gdx.graphics.height - Gdx.input.y.toFloat() // Переворачиваем Y

            if (aButton.contains(touchX, touchY)) {
                aPressed = true
                aJustPressed = true
                println("Кнопка A нажата!")
            }
        } else {
            aPressed = false
        }
        currentDirection = Direction.NONE
        bPressed = false

        for (i in 0 until 5) { // Check up to 5 simultaneous touches
            if (Gdx.input.isTouched(i)) {
                val touchX = Gdx.input.getX(i)
                val touchY = Gdx.graphics.height - Gdx.input.getY(i) // Convert to Y-up coordinate system

                // Check direction buttons
                when {
                    upButton.contains(touchX.toFloat(), touchY.toFloat()) -> {
                        currentDirection = Direction.UP
                        touchId = i
                    }
                    downButton.contains(touchX.toFloat(), touchY.toFloat()) -> {
                        currentDirection = Direction.DOWN
                        touchId = i
                    }
                    leftButton.contains(touchX.toFloat(), touchY.toFloat()) -> {
                        currentDirection = Direction.LEFT
                        touchId = i
                    }
                    rightButton.contains(touchX.toFloat(), touchY.toFloat()) -> {
                        currentDirection = Direction.RIGHT
                        touchId = i
                    }
                    aButton.contains(touchX.toFloat(), touchY.toFloat()) -> {
                        aPressed = true
                        touchId = i
                    }
                    bButton.contains(touchX.toFloat(), touchY.toFloat()) -> {
                        bPressed = true
                        touchId = i
                    }
                }
            }
        }

        // If the tracked touch is released, reset direction
        if (touchId != -1 && !Gdx.input.isTouched(touchId)) {
            currentDirection = Direction.NONE
            touchId = -1
        }
    }

    fun render(batch: Batch) {
        // Save original color
        val originalColor = batch.color.cpy()

        // Draw direction buttons (d-pad) - gray transparent circles
        // Draw all direction buttons
        batch.color = Color(0.3f, 0.3f, 0.3f, 0.6f)  // Base color for direction buttons
        batch.draw(directionButtonRegion, upButton.x, upButton.y, upButton.width, upButton.height)
        batch.draw(directionButtonRegion, downButton.x, downButton.y, downButton.width, downButton.height)
        batch.draw(directionButtonRegion, leftButton.x, leftButton.y, leftButton.width, leftButton.height)
        batch.draw(directionButtonRegion, rightButton.x, rightButton.y, rightButton.width, rightButton.height)

        // Highlight the currently pressed direction button
        batch.color = Color(0.5f, 0.5f, 0.5f, 0.8f)  // Lighter when pressed
        when (currentDirection) {
            Direction.UP -> drawDirectionHighlight(batch, upButton)
            Direction.DOWN -> drawDirectionHighlight(batch, downButton)
            Direction.LEFT -> drawDirectionHighlight(batch, leftButton)
            Direction.RIGHT -> drawDirectionHighlight(batch, rightButton)
            else -> {}
        }

        // Draw action buttons - gray transparent circles
        batch.color = Color(0.4f, 0.4f, 0.4f, 0.7f)  // Base color for action buttons
        batch.draw(actionButtonRegion, aButton.x, aButton.y, aButton.width, aButton.height)
        batch.draw(actionButtonRegion, bButton.x, bButton.y, bButton.width, bButton.height)

        // Highlight action buttons when pressed
        if (aPressed) {
            batch.color = Color(0.6f, 0.6f, 0.6f, 0.9f)  // Lighter when A is pressed
            batch.draw(actionButtonRegion, aButton.x, aButton.y, aButton.width, aButton.height)
        }

        if (bPressed) {
            batch.color = Color(0.6f, 0.6f, 0.6f, 0.9f)  // Lighter when B is pressed
            batch.draw(actionButtonRegion, bButton.x, bButton.y, bButton.width, bButton.height)
        }

        // Reset color
        batch.color = originalColor

        // Draw labels on buttons
        // Direction labels (U, D, L, R)
        font.color = Color.WHITE
    }

    fun isAPressed(): Boolean {
        return aJustPressed
    }

    private fun drawDirectionHighlight(batch: Batch, rect: Rectangle) {
        // Draw a highlight for direction buttons
        batch.draw(directionButtonRegion, rect.x, rect.y, rect.width, rect.height)
    }

    fun dispose() {
        directionButtonTexture.dispose()
        actionButtonTexture.dispose()
        font.dispose()
    }
}
