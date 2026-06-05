package com.greed.pokemongame.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.maps.tiled.TiledMap
import com.badlogic.gdx.maps.tiled.TmxMapLoader
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer.Cell
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer
import com.badlogic.gdx.math.Rectangle
import com.greed.pokemongame.PokemonGame
import com.greed.pokemongame.overworld.Player
import com.greed.pokemongame.ui.VirtualController

enum class Direction {
    UP, DOWN, LEFT, RIGHT
}

data class ScreenParams(
    val mapName: String = "maps/littleroot.tmx",
    val spawnTileX: Int = 15,
    val spawnTileY: Int = 10,
    val spawnDirection: Direction = Direction.DOWN
)

abstract class OverworldScreen(
    protected val game: PokemonGame,
    protected val router: ScreenRouter,
    protected val params: ScreenParams = ScreenParams()
) : Screen {

    protected lateinit var camera: OrthographicCamera
    protected lateinit var uiCamera: OrthographicCamera
    protected lateinit var map: TiledMap
    protected lateinit var renderer: OrthogonalTiledMapRenderer
    protected lateinit var player: Player
    protected lateinit var controller: VirtualController
    protected lateinit var batch: Batch
    protected var shapeRenderer: ShapeRenderer? = null  // Делаем nullable

    protected var collisionLayer: TiledMapTileLayer? = null
    protected var transitionLayer: TiledMapTileLayer? = null

    protected var bagLayer: TiledMapTileLayer? = null

    protected val viewportWidth = 256f
    protected val viewportHeight = 192f

    // Активная зона в пикселях (будет задаваться в подклассах)
    protected var activeZoneMinXPixels: Float = 0f
    protected var activeZoneMaxXPixels: Float = 0f
    protected var activeZoneMinYPixels: Float = 0f
    protected var activeZoneMaxYPixels: Float = 0f

    protected var frameCount = 0
    protected var mapHeightInTiles: Int = 0
    protected var mapWidthInTiles: Int = 0

    // Флаг для отложенного перехода
    protected var pendingTransition: ScreenParams? = null

    // Параметры анимации затухания
    private var fadeAlpha: Float = 0f
    private var isFadingOut: Boolean = false
    private var isFadingIn: Boolean = true
    private val fadeSpeed: Float = 2.0f

    private val fadeColor = Color(0f, 0f, 0f, 0f)

    private val tileRect = Rectangle(0f, 0f, Player.TILE_SIZE, Player.TILE_SIZE)

    // Абстрактные методы, которые нужно реализовать в подклассах
    abstract fun setupActiveZone()
    abstract fun setupAdditionalLayers()

    override fun show() {
        map = TmxMapLoader(InternalFileHandleResolver()).load(params.mapName)
        renderer = OrthogonalTiledMapRenderer(map, 1f)

        camera = OrthographicCamera()
        camera.setToOrtho(false, viewportWidth, viewportHeight)

        uiCamera = OrthographicCamera()
        uiCamera.setToOrtho(false, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        uiCamera.update()

        controller = VirtualController()
        player = Player(controller).apply {
            when (params.spawnDirection) {
                Direction.UP -> direction = Player.Direction.UP
                Direction.DOWN -> direction = Player.Direction.DOWN
                Direction.LEFT -> direction = Player.Direction.LEFT
                Direction.RIGHT -> direction = Player.Direction.RIGHT
            }
        }

        batch = SpriteBatch()
        shapeRenderer = ShapeRenderer()  // Инициализируем здесь

        val groundLayer = map.layers.get("Ground") as? TiledMapTileLayer
            ?: map.layers.get(0) as? TiledMapTileLayer

        if (groundLayer != null) {
            mapHeightInTiles = groundLayer.height
            mapWidthInTiles = groundLayer.width

            setupActiveZone()

            val libgdxTileY = mapHeightInTiles - params.spawnTileY - 1
            player.setTilePosition(params.spawnTileX, libgdxTileY)

            println("=== ЗАГРУЗКА КАРТЫ ===")
            println("Карта: ${params.mapName}")
            println("Размер карты: ${mapWidthInTiles}x${mapHeightInTiles} тайлов")
            println("Спавн Tiled: (${params.spawnTileX}, ${params.spawnTileY})")
            println("Спавн LibGDX: (${params.spawnTileX}, $libgdxTileY)")
            println("Направление: ${params.spawnDirection}")
            println("Позиция игрока: (${player.position.x}, ${player.position.y})")
        } else {
            player.setTilePosition(15, 10)
            println("Предупреждение: не удалось получить слой Ground")
        }

        collisionLayer = map.layers.get("Collision") as? TiledMapTileLayer
        transitionLayer = map.layers.get("Transitions") as? TiledMapTileLayer

        setupAdditionalLayers()

        if (transitionLayer != null) {
            println("Слой переходов найден: ${transitionLayer!!.width}x${transitionLayer!!.height}")
        }

        bagLayer = map.layers.get("Bag") as? TiledMapTileLayer

        if (bagLayer != null) {
            println("Слой Bag найден: ${bagLayer!!.width}x${bagLayer!!.height}")
        }

        Gdx.input.inputProcessor = null

        camera.position.set(player.position.x, player.position.y, 0f)
        camera.update()

        // Начинаем с полного черного экрана и делаем fade in
        fadeAlpha = 1f
        isFadingIn = true
        isFadingOut = false
        pendingTransition = null
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        // Если идет переход, только рендерим затемнение и выходим
        if (isFadingOut && fadeAlpha >= 0.99f) {
            renderFadeOverlay()
            return
        }

        val oldPos = player.position.cpy()

        controller.update()
        player.update(delta)

        if (collisionLayer != null && checkCollision()) {
            player.position.set(oldPos)
        }

        if (!isFadingOut && !isFadingIn) {
            checkBagInteraction()
        }

        // Проверяем переходы (только если нет анимации затухания)
        if (!isFadingOut && !isFadingIn) {
            checkMapTransitions()
        }

        // Обновляем камеру
        updateCameraPosition()
        camera.update()

        // Рендерим
        renderer.setView(camera)
        renderer.render()

        renderer.batch.begin()
        player.render(renderer.batch)
        renderer.batch.end()

        batch.begin()
        batch.projectionMatrix = uiCamera.combined
        controller.render(batch)
        batch.end()

        // Обновляем анимацию затухания
        updateFadeAnimation(delta)

        // Рендерим затемнение поверх всего
        if (fadeAlpha > 0f) {
            renderFadeOverlay()
        }
    }
    private fun checkBagInteraction() {
        if (controller.isAPressed()) {
            val frontTile = getFrontTilePosition()
            if (isBagTileAt(frontTile.first, frontTile.second)) {
                startChooseStarter()
            }
        }
    }

    private fun getFrontTilePosition(): Pair<Int, Int> {
        val playerTileX = (player.position.x / Player.TILE_SIZE).toInt()
        val playerTileY = (player.position.y / Player.TILE_SIZE).toInt()

        return when (player.direction) {
            Player.Direction.UP -> Pair(playerTileX, playerTileY + 1)
            Player.Direction.DOWN -> Pair(playerTileX, playerTileY - 1)
            Player.Direction.LEFT -> Pair(playerTileX - 1, playerTileY)
            Player.Direction.RIGHT -> Pair(playerTileX + 1, playerTileY)
        }
    }

    private fun isBagTileAt(tileX: Int, tileY: Int): Boolean {
        val layer = bagLayer ?: return false

        // Преобразуем координаты LibGDX в Tiled координаты
        val tiledY = mapHeightInTiles - tileY - 1

        if (tileX in 0 until layer.width && tiledY in 0 until layer.height) {
            val cell = layer.getCell(tileX, tiledY)
            return cell != null
        }
        return false
    }

    open fun startChooseStarter() {
        println("Базовый метод ChooseStarter")
        showMessage("Найден предмет для взаимодействия!")
    }

    // Временная функция для отображения сообщения
    private fun showMessage(text: String) {
        println("Сообщение: $text")
        // Здесь можно добавить всплывающее окно или диалог
    }

    private fun updateFadeAnimation(delta: Float) {
        // Fade in (при загрузке экрана)
        if (isFadingIn) {
            fadeAlpha -= delta * fadeSpeed
            if (fadeAlpha <= 0f) {
                fadeAlpha = 0f
                isFadingIn = false
                println("Fade in завершен")
            }
        }

        // Fade out (перед переходом)
        if (isFadingOut) {
            fadeAlpha += delta * fadeSpeed
            if (fadeAlpha >= 1f) {
                fadeAlpha = 1f
                isFadingOut = false
                println("Fade out завершен, выполняем переход")
                // Когда экран полностью черный, выполняем переход
                executePendingTransition()
            }
        }
    }

    private fun renderFadeOverlay() {
        val sr = shapeRenderer ?: return  // Безопасный доступ

        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        sr.projectionMatrix = uiCamera.combined
        sr.begin(ShapeRenderer.ShapeType.Filled)
        fadeColor.a = fadeAlpha
        sr.color = fadeColor
        sr.rect(0f, 0f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        sr.end()

        Gdx.gl.glDisable(GL20.GL_BLEND)
    }

    private fun startFadeOut() {
        println("Начинаем fade out для перехода")
        isFadingOut = true
        fadeAlpha = 0f
    }

    private fun executePendingTransition() {
        pendingTransition?.let {
            println("Выполняем переход на карту: ${it.mapName}")
            // Создаем новый экран
            val newScreen = createNewScreen(it)
            // Освобождаем ресурсы ТОЛЬКО ПОСЛЕ создания нового экрана
            disposeResources()
            // Устанавливаем новый экран
            game.setScreen(newScreen)
        }
    }

    // Отдельный метод для освобождения ресурсов
    private fun disposeResources() {
        map.dispose()
        renderer.dispose()
        player.dispose()
        controller.dispose()
        batch.dispose()
        shapeRenderer?.dispose()
        shapeRenderer = null  // Важно: обнуляем ссылку
        println("Ресурсы экрана освобождены")
    }

    open fun executeTransition(newParams: ScreenParams) {
        println("Обнаружен переход, начинаем анимацию...")
        pendingTransition = newParams
        startFadeOut()
    }

    open fun createNewScreen(params: ScreenParams): Screen {
        return when {
            params.mapName.contains("littleroot") -> LittlerootScreen(game, router, params)
            params.mapName.contains("PetalburgWoods") -> PetalburgWoodsScreen(game, router, params)
            else -> LittlerootScreen(game, router, params)
        }
    }

    protected fun checkMapTransitions() {
        if (pendingTransition != null || isFadingOut) {
            return
        }

        val transitionLayer = transitionLayer ?: return

        val playerTileX = (player.position.x / Player.TILE_SIZE).toInt()
        val playerTileY = (player.position.y / Player.TILE_SIZE).toInt()
        val tiledY = mapHeightInTiles - playerTileY - 1

        // ТЕСТ: Жестко заданный переход из littleroot в PetalburgWoods
        if (params.mapName.contains("littleroot") && playerTileX == 15 && tiledY == 1) {
            println("!!! ТЕСТОВЫЙ ПЕРЕХОД: Из littleroot (15,1) в PetalburgWoods (16,38) !!!")

            executeTransition(ScreenParams(
                mapName = "maps/PetalburgWoods.tmx",
                spawnTileX = 16,
                spawnTileY = 38,
                spawnDirection = Direction.UP
            ))
            return
        }

        // Проверка через слой переходов
        if (playerTileX in 0 until transitionLayer.width &&
            tiledY in 0 until transitionLayer.height) {

            val cell = transitionLayer.getCell(playerTileX, tiledY)

            if (cell != null) {
                val tile = cell.tile
                if (tile != null) {
                    val properties = tile.properties

                    val targetMap = properties.get("targetMap", String::class.java)
                    val targetTileX = properties.get("targetTileX", Int::class.java)
                    val targetTileY = properties.get("targetTileY", Int::class.java)
                    val directionStr = properties.get("direction", String::class.java) ?: "DOWN"

                    if (targetMap != null && targetTileX != null && targetTileY != null) {
                        val direction = when (directionStr.uppercase()) {
                            "UP" -> Direction.UP
                            "DOWN" -> Direction.DOWN
                            "LEFT" -> Direction.LEFT
                            "RIGHT" -> Direction.RIGHT
                            else -> Direction.DOWN
                        }

                        executeTransition(ScreenParams(
                            mapName = targetMap,
                            spawnTileX = targetTileX,
                            spawnTileY = targetTileY,
                            spawnDirection = direction
                        ))
                    }
                }
            }
        }
    }

    protected fun updateCameraPosition() {
        val halfViewportWidth = camera.viewportWidth / 2
        val halfViewportHeight = camera.viewportHeight / 2

        val playerX = player.position.x
        val playerY = player.position.y

        var targetCameraX = playerX
        var targetCameraY = playerY

        val activeZoneWidth = activeZoneMaxXPixels - activeZoneMinXPixels
        val activeZoneHeight = activeZoneMaxYPixels - activeZoneMinYPixels

        val canMoveHorizontally = activeZoneWidth > camera.viewportWidth
        val canMoveVertically = activeZoneHeight > camera.viewportHeight

        if (canMoveHorizontally) {
            val minCameraX = activeZoneMinXPixels + halfViewportWidth
            val maxCameraX = activeZoneMaxXPixels - halfViewportWidth
            if (minCameraX < maxCameraX) {
                targetCameraX = targetCameraX.coerceIn(minCameraX, maxCameraX)
            } else {
                targetCameraX = (activeZoneMinXPixels + activeZoneMaxXPixels) / 2
            }
        } else {
            targetCameraX = (activeZoneMinXPixels + activeZoneMaxXPixels) / 2
        }

        if (canMoveVertically) {
            val minCameraY = activeZoneMinYPixels + halfViewportHeight
            val maxCameraY = activeZoneMaxYPixels - halfViewportHeight
            if (minCameraY < maxCameraY) {
                targetCameraY = targetCameraY.coerceIn(minCameraY, maxCameraY)
            } else {
                targetCameraY = (activeZoneMinYPixels + activeZoneMaxYPixels) / 2
            }
        } else {
            targetCameraY = (activeZoneMinYPixels + activeZoneMaxYPixels) / 2
        }

        camera.position.set(targetCameraX, targetCameraY, 0f)
    }

    protected open fun checkCollision(): Boolean {
        val bounds = player.collisionBounds
        val layer = collisionLayer ?: return false

        // Проверяем обычные коллизии
        val startX = (bounds.x / Player.TILE_SIZE).toInt()
        val startY = (bounds.y / Player.TILE_SIZE).toInt()
        val endX = ((bounds.x + bounds.width - 0.1f) / Player.TILE_SIZE).toInt()
        val endY = ((bounds.y + bounds.height - 0.1f) / Player.TILE_SIZE).toInt()

        for (x in startX..endX) {
            for (y in startY..endY) {
                if (x in 0 until layer.width && y in 0 until layer.height) {
                    val cell = layer.getCell(x, y)
                    if (cell != null) {
                        tileRect.setPosition(x * Player.TILE_SIZE, y * Player.TILE_SIZE)
                        if (bounds.overlaps(tileRect)) return true
                    }
                }
            }
        }

        // Проверяем коллизии со слоем Bag
        return checkBagCollision(bounds)
    }

    private fun checkBagCollision(bounds: Rectangle): Boolean {
        val layer = bagLayer ?: return false

        val startX = (bounds.x / Player.TILE_SIZE).toInt()
        val startY = (bounds.y / Player.TILE_SIZE).toInt()
        val endX = ((bounds.x + bounds.width - 0.1f) / Player.TILE_SIZE).toInt()
        val endY = ((bounds.y + bounds.height - 0.1f) / Player.TILE_SIZE).toInt()

        for (x in startX..endX) {
            for (y in startY..endY) {
                if (x in 0 until layer.width && y in 0 until layer.height) {
                    val cell = layer.getCell(x, y)
                    if (cell != null) {
                        val tileRect = Rectangle(
                            x * Player.TILE_SIZE,
                            y * Player.TILE_SIZE,
                            Player.TILE_SIZE,
                            Player.TILE_SIZE
                        )
                        if (bounds.overlaps(tileRect)) return true
                    }
                }
            }
        }
        return false
    }

    override fun resize(width: Int, height: Int) {
        uiCamera.setToOrtho(false, width.toFloat(), height.toFloat())
        uiCamera.update()

        val targetAspectRatio = viewportWidth / viewportHeight
        val screenAspectRatio = width.toFloat() / height.toFloat()

        if (screenAspectRatio > targetAspectRatio) {
            camera.viewportHeight = viewportHeight
            camera.viewportWidth = viewportHeight * screenAspectRatio
        } else {
            camera.viewportWidth = viewportWidth
            camera.viewportHeight = viewportWidth / screenAspectRatio
        }

        camera.update()
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}

    override fun dispose() {
        disposeResources()
    }
}
