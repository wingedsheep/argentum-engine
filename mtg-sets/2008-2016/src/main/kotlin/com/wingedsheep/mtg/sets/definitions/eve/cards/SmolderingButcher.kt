package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Smoldering Butcher
 * {3}{B}
 * Creature — Elemental Warrior
 * 4/2
 * Wither
 */
val SmolderingButcher = card("Smoldering Butcher") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Elemental Warrior"
    power = 4
    toughness = 2
    oracleText = "Wither (This deals damage to creatures in the form of -1/-1 counters.)"

    keywords(Keyword.WITHER)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "42"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "A cinder's axe bears no marks from parrying a foe's blade."
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f764936-fceb-4a3d-ac32-15397d7ce664.jpg"
    }
}
