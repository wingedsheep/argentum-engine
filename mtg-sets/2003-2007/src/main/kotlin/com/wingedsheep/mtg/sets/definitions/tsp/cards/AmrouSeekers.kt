package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Amrou Seekers — Time Spiral #2
 * {2}{W}
 * Creature — Kithkin Rebel
 * 2/2
 * This creature can't be blocked except by artifact creatures and/or white creatures.
 */
val AmrouSeekers = card("Amrou Seekers") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Rebel"
    power = 2
    toughness = 2
    oracleText = "This creature can't be blocked except by artifact creatures and/or white creatures."

    staticAbility {
        ability = CantBeBlockedExceptBy(
            blockerFilter = GameObjectFilter.ArtifactCreature or
                GameObjectFilter.Creature.withColor(Color.WHITE)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "Quinton Hoover"
        flavorText = "The paradise of Amrou Haven had become a field of cinders. Its people struggled to " +
            "survive, hoping to see visions of its past in the strange storms that quickly passed."
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8bc2a06d-54f7-436f-b32a-4a8daa199fb8.jpg?1783943258"
    }
}
