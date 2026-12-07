package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Marisi's Twinclaws
 * {2}{R/W}{G}
 * Creature — Cat Warrior
 * 2/4
 * Double strike
 */
val MarisisTwinclaws = card("Marisi's Twinclaws") {
    manaCost = "{2}{R/W}{G}"
    colorIdentity = "GRW"
    typeLine = "Creature — Cat Warrior"
    power = 2
    toughness = 4
    oracleText = "Double strike"

    keywords(Keyword.DOUBLE_STRIKE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "140"
        artist = "Izzy"
        flavorText = "\"Looks like we're completely outnumbered.\"\n\"Lucky for us. I thought we'd be bored.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/a/cadf8cc5-ea30-46b6-99b4-e6f19eb46306.jpg"
    }
}
