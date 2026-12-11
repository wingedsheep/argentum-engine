package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PermanentsEnterTapped

/**
 * Root Maze
 * {G}
 * Enchantment
 *
 * Artifacts and lands enter tapped.
 *
 * Same shape as Kismet, minus the controller restriction: one [PermanentsEnterTapped] replacement
 * per card type, applying to every player's permanents (Root Maze's controller included). An
 * artifact land matches both and simply enters tapped once.
 */
val RootMaze = card("Root Maze") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Artifacts and lands enter tapped."

    // Artifacts enter tapped.
    replacementEffect(
        PermanentsEnterTapped(
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Artifact,
                to = Zone.BATTLEFIELD,
            )
        )
    )

    // Lands enter tapped.
    replacementEffect(
        PermanentsEnterTapped(
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Land,
                to = Zone.BATTLEFIELD,
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "250"
        artist = "Rebecca Guay"
        flavorText = "\"We should step up repairs. I think the forest has plans for us.\"\n—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/99a12b74-f191-4362-81ab-77590ae5e68f.jpg?1783946612"
    }
}
