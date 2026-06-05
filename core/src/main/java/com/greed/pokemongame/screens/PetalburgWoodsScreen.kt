package com.greed.pokemongame.screens

import com.greed.pokemongame.PokemonGame
import com.greed.pokemongame.overworld.Player

class PetalburgWoodsScreen(
    game: PokemonGame,
    router: ScreenRouter,
    params: ScreenParams = ScreenParams(
        mapName = "maps/PetalburgWoods.tmx",
        spawnTileX = 16,
        spawnTileY = 38,
        spawnDirection = Direction.UP
    )
) : OverworldScreen(game, router, params) {

    override fun setupActiveZone() {
        val activeZoneMinTileX = 0
        val activeZoneMaxTileX = 47
        val activeZoneMinTileY = 0
        val activeZoneMaxTileY = 43

        // Преобразуем в пиксели
        activeZoneMinXPixels = activeZoneMinTileX * Player.TILE_SIZE
        activeZoneMaxXPixels = (activeZoneMaxTileX + 1) * Player.TILE_SIZE

        val activeZoneLibgdxMinY = mapHeightInTiles - activeZoneMaxTileY - 1
        val activeZoneLibgdxMaxY = mapHeightInTiles - activeZoneMinTileY - 1

        activeZoneMinYPixels = activeZoneLibgdxMinY * Player.TILE_SIZE
        activeZoneMaxYPixels = (activeZoneLibgdxMaxY + 1) * Player.TILE_SIZE

        println("Активная зона PetalburgWoods:")
        println("  Tiled: X[$activeZoneMinTileX-$activeZoneMaxTileX], Y[$activeZoneMinTileY-$activeZoneMaxTileY]")
        println("  Пиксели: X[$activeZoneMinXPixels-$activeZoneMaxXPixels], Y[$activeZoneMinYPixels-$activeZoneMaxYPixels]")
    }

    override fun setupAdditionalLayers() {
        // Ничего не делаем - просто заглушка
        println("Дополнительные слои для PetalburgWoods (нет)")
    }
}
