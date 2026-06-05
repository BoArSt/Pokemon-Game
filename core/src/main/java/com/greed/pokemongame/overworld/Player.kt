package com.greed.pokemongame.overworld

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Animation
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.greed.pokemongame.ui.VirtualController

class Player(private val controller: VirtualController) {

    companion object {
        const val TILE_SIZE = 16f
        const val FRAME_WIDTH = 14
        const val FRAME_HEIGHT = 21
        const val SCALE = 1f
        const val MOVE_DURATION = 0.2f
    }

    private val spriteSheet = Texture("sprites/player.png").apply {
        setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
    }

    enum class Direction { DOWN, LEFT, RIGHT, UP }
    var direction = Direction.DOWN

    // Movement state
    private var isMoving = false
    private var stateTime = 0f
    private var moveTime = 0f
    private val startPos = Vector2()
    private val targetPos = Vector2()

    // Input handling
    private var inputCooldown = 0f
    private val INPUT_COOLDOWN = 0.1f

    // Player position
    val position = Vector2(0f, 0f)

    // Frames (same as before)
    private fun frame(x: Int, y: Int): TextureRegion =
        TextureRegion(spriteSheet, x, y, FRAME_WIDTH, FRAME_HEIGHT)

    private val downFrames = arrayOf(frame(0, 0), frame(0, 23), frame(0, 45))
    private val leftFrames = arrayOf(frame(30, 0), frame(30, 23), frame(30, 45))
    private val upFrames = arrayOf(frame(15, 0), frame(15, 23), frame(15, 45))
    private val rightFrames = leftFrames.map { flipped(it) }.toTypedArray()

    private val walkDown = Animation(0.1f, *downFrames).apply { playMode = Animation.PlayMode.LOOP }
    private val walkLeft = Animation(0.1f, *leftFrames).apply { playMode = Animation.PlayMode.LOOP }
    private val walkRight = Animation(0.1f, *rightFrames).apply { playMode = Animation.PlayMode.LOOP }
    private val walkUp = Animation(0.1f, *upFrames).apply { playMode = Animation.PlayMode.LOOP }

    private fun flipped(region: TextureRegion): TextureRegion {
        val r = TextureRegion(region)
        r.flip(true, false)
        return r
    }

    private val _collisionBounds = Rectangle(0f, 0f, TILE_SIZE - 4f, TILE_SIZE - 4f)
    val collisionBounds: Rectangle get() {
        _collisionBounds.setPosition(position.x - TILE_SIZE / 2f + 2f, position.y - TILE_SIZE + 2f)
        return _collisionBounds
    }

    // Action states (for A/B buttons)
    var isInteracting = false
    var isRunning = false
    private var interactionCooldown = 0f
    private val INTERACTION_COOLDOWN = 0.5f

    fun update(delta: Float) {
        // Update input cooldown
        if (inputCooldown > 0) {
            inputCooldown -= delta
        }

        // Update interaction cooldown
        if (interactionCooldown > 0) {
            interactionCooldown -= delta
            if (interactionCooldown <= 0) {
                isInteracting = false
            }
        }

        // Handle movement interpolation
        if (isMoving) {
            moveTime += delta
            val progress = (moveTime / MOVE_DURATION).coerceAtMost(1f)

            // Smooth interpolation (ease out)
            val t = smoothStep(progress)

            position.x = startPos.x + (targetPos.x - startPos.x) * t
            position.y = startPos.y + (targetPos.y - startPos.y) * t

            stateTime += delta

            // Check if movement completed
            if (progress >= 1f) {
                // Snap to exact tile position
                position.set(targetPos)
                isMoving = false
                moveTime = 0f
                inputCooldown = 0f
            }
            return
        }

        // Only process new input if not in cooldown
        if (inputCooldown > 0) return

        // Check for movement input from virtual controller
        var moveX = 0
        var moveY = 0

        when (controller.currentDirection) {
            VirtualController.Direction.LEFT -> {
                moveX = -1
                direction = Direction.LEFT
            }
            VirtualController.Direction.RIGHT -> {
                moveX = 1
                direction = Direction.RIGHT
            }
            VirtualController.Direction.UP -> {
                moveY = 1
                direction = Direction.UP
            }
            VirtualController.Direction.DOWN -> {
                moveY = -1
                direction = Direction.DOWN
            }
            VirtualController.Direction.NONE -> {
                // No direction pressed
            }
        }

        // Alternatively, keep keyboard support for testing
        if (moveX == 0 && moveY == 0) {
            if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
                moveX = -1
                direction = Direction.LEFT
            } else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
                moveX = 1
                direction = Direction.RIGHT
            } else if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
                moveY = 1
                direction = Direction.UP
            } else if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
                moveY = -1
                direction = Direction.DOWN
            }
        }

        // Start movement if any direction is pressed
        if (moveX != 0 || moveY != 0) {
            startPos.set(position)
            targetPos.set(
                startPos.x + moveX * TILE_SIZE,  // Теперь 16 пикселей за шаг
                startPos.y + moveY * TILE_SIZE   // Теперь 16 пикселей за шаг
            )

            isMoving = true
            moveTime = 0f
            stateTime = 0f
            inputCooldown = INPUT_COOLDOWN
        }

        // Handle A/B button actions
        if (controller.aPressed && interactionCooldown <= 0) {
            isInteracting = true
            interactionCooldown = INTERACTION_COOLDOWN
            // You can trigger interaction logic here
            println("A button pressed - Interact!")
        }

        if (controller.bPressed) {
            isRunning = true
            // You can implement running speed here
            // println("B button pressed - Run!")
        } else {
            isRunning = false
        }
    }

    // Smooth step function (same as before)
    private fun smoothStep(t: Float): Float {
        return t * t * (3f - 2f * t)
    }

    fun render(batch: Batch) {
        val frame = if (isMoving) {
            when (direction) {
                Direction.DOWN -> walkDown.getKeyFrame(stateTime, true)
                Direction.LEFT -> walkLeft.getKeyFrame(stateTime, true)
                Direction.RIGHT -> walkRight.getKeyFrame(stateTime, true)
                Direction.UP -> walkUp.getKeyFrame(stateTime, true)
            }
        } else {
            when (direction) {
                Direction.DOWN -> downFrames[0]
                Direction.LEFT -> leftFrames[0]
                Direction.RIGHT -> rightFrames[0]
                Direction.UP -> upFrames[0]
            }
        }

        val drawWidth = FRAME_WIDTH * SCALE
        val drawHeight = FRAME_HEIGHT * SCALE
        batch.draw(frame, position.x - drawWidth / 2f, position.y - drawHeight, drawWidth, drawHeight)
    }

    private val _tilePosition = Vector2()
    fun getTilePosition(): Vector2 {
        return _tilePosition.set(position.x / TILE_SIZE, position.y / TILE_SIZE)
    }

    fun setTilePosition(tileX: Int, tileY: Int) {
        position.set(
            tileX * TILE_SIZE + TILE_SIZE / 2f,
            tileY * TILE_SIZE + TILE_SIZE / 2f
        )
        isMoving = false
        moveTime = 0f
        stateTime = 0f
        inputCooldown = 0f
        startPos.set(position)
        targetPos.set(position)
    }

    fun dispose() {
        spriteSheet.dispose()
    }
}
