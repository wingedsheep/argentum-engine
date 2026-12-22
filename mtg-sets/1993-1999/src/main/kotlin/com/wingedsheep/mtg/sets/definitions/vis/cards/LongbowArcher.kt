package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val LongbowArcher = card("Longbow Archer") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier Archer"
    power = 2
    toughness = 2
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "First strike"

    keywords(Keyword.REACH, Keyword.FIRST_STRIKE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "12"
        artist = "Eric Peterson"
        flavorText = "\"If it bears wings, I will pin it to the skies over Tefemburu.\"\n—Ruya, Zhalfirin archer"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2ee185d-f5ae-4b1d-90a4-840182f87ab8.jpg?1783947006"
        ruling("2008-04-01", "This card now uses the Reach keyword ability to enable the blocking of flying creatures. This works because a creature with flying can only be blocked by creatures with flying or reach.")
    }
}
