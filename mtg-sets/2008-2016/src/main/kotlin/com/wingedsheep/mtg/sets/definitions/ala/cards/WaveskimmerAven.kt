package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Waveskimmer Aven — Shards of Alara #207 (canonical printing)
 * {2}{G}{W}{U} · Creature — Bird Soldier · 2/4
 *
 * Flying
 * Exalted
 */
val WaveskimmerAven = card("Waveskimmer Aven") {
    manaCost = "{2}{G}{W}{U}"
    colorIdentity = "GWU"
    typeLine = "Creature — Bird Soldier"
    oracleText = "Flying\n" +
        "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of turn.)"
    power = 2
    toughness = 4

    keywords(Keyword.FLYING, Keyword.EXALTED)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "207"
        artist = "Mark Zug"
        flavorText = "The greatest gift you can give a sea aven is solitude."
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e75ebcb4-5db8-4c72-9f65-8ee8f2c893ea.jpg?1783942536"
    }
}
