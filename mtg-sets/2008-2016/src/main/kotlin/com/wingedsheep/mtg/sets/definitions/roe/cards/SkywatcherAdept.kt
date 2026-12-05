package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity

/**
 * Skywatcher Adept
 * {U}
 * Creature — Merfolk Wizard
 * 1/1
 *
 * Level up {3} ({3}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-2 — 2/2, Flying
 * LEVEL 3+ — 4/2, Flying
 */
val SkywatcherAdept = card("Skywatcher Adept") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    oracleText = "Level up {3} ({3}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-2\n2/2\nFlying\nLEVEL 3+\n4/2\nFlying"
    power = 1
    toughness = 1

    levelUp("{3}")
    levelStriation(1, 2, power = 2, toughness = 2) { keywords(Keyword.FLYING) }
    levelStriation(3, power = 4, toughness = 2) { keywords(Keyword.FLYING) }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "88"
        artist = "Tomasz Jedruszek"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be61e893-4bf5-4550-83f4-42ebe7f1e3b0.jpg?1783941991"
    }
}
