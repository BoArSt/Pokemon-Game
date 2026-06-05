package com.greed.pokemongame.screens

import com.greed.pokemongame.PokemonGame
import com.greed.pokemongame.overworld.Player
import com.greed.pokemongame.starter.ChooseStarter

class LittlerootScreen(
    game: PokemonGame,
    router: ScreenRouter,
    params: ScreenParams = ScreenParams(
        mapName = "maps/littleroot.tmx",
        spawnTileX = 15,
        spawnTileY = 10,
        spawnDirection = Direction.DOWN
    )
) : OverworldScreen(game, router, params) {

    private val chooseStarter = ChooseStarter(game, router)

    override fun setupActiveZone() {
        // Для Littleroot активная зона: (0,0) до (29,25) в Tiled координатах
        val activeZoneMinTileX = 0
        val activeZoneMaxTileX = 29
        val activeZoneMinTileY = 0
        val activeZoneMaxTileY = 25

        activeZoneMinXPixels = activeZoneMinTileX * Player.TILE_SIZE
        activeZoneMaxXPixels = (activeZoneMaxTileX + 1) * Player.TILE_SIZE

        val activeZoneLibgdxMinY = mapHeightInTiles - activeZoneMaxTileY - 1
        val activeZoneLibgdxMaxY = mapHeightInTiles - activeZoneMinTileY - 1

        activeZoneMinYPixels = activeZoneLibgdxMinY * Player.TILE_SIZE
        activeZoneMaxYPixels = (activeZoneLibgdxMaxY + 1) * Player.TILE_SIZE

        println("Активная зона Littleroot: X[$activeZoneMinXPixels-$activeZoneMaxXPixels], Y[$activeZoneMinYPixels-$activeZoneMaxYPixels]")
    }

    override fun startChooseStarter() {
        println("Запуск ChooseStarter из LittlerootScreen")
        chooseStarter.startSelection()
    }
    override fun setupAdditionalLayers() {
        // Для Littleroot дополнительных слоев нет (или добавьте свои)
        println("Дополнительные слои для Littleroot загружены")
    }
}
