package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Rhox Charger — Shards of Alara #145 (canonical printing)
 * {3}{G} · Creature — Rhino Soldier · 3/3
 *
 * Trample
 * Exalted
 */
val RhoxCharger = card("Rhox Charger") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Rhino Soldier"
    oracleText = "Trample\nExalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of turn.)"
    power = 3
    toughness = 3

    keywords(Keyword.TRAMPLE, Keyword.EXALTED)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "145"
        artist = "Chris Rahn"
        flavorText = "\"Momentum is a great ally.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8aaae6a3-ae3c-4b7e-82e8-69147f61ee18.jpg?1783942551"
    }
}
