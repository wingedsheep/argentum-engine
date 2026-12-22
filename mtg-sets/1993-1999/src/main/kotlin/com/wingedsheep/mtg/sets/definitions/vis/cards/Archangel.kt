package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity


/**
 * Archangel
 * {5}{W}{W}
 * Creature — Angel
 * 5/5
 * Flying, vigilance
 */
val Archangel = card("Archangel") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    oracleText = "Flying, vigilance"
    power = 5
    toughness = 5
    keywords(Keyword.FLYING, Keyword.VIGILANCE)
    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Christopher Rush"
        flavorText = "\"My mother once told me angels sing their swords' names with each strike.\"\n—Sisay, Captain of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/368144bf-d415-48ab-a957-9d7ac1ceb353.jpg"
    }
}
