package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Changeling Sentinel — Morningtide #6
 * {3}{W} · Creature — Shapeshifter · 3/2
 *
 * Changeling (This card is every creature type.)
 * Vigilance
 */
val ChangelingSentinel = card("Changeling Sentinel") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Shapeshifter"
    power = 3
    toughness = 2
    oracleText = "Changeling (This card is every creature type.)\nVigilance"

    keywords(Keyword.CHANGELING, Keyword.VIGILANCE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "Chuck Lukacs"
        flavorText = "There's nothing more unsettling than locking blades with something that looks just like you."
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe7e0c9f-000d-494d-86f6-95e8d2b59ac7.jpg"
    }
}
