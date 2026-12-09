package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Stalker Hag
 * {B/G}{B/G}{B/G}
 * Creature — Hag
 * 3/2
 * Swampwalk, forestwalk
 */
val StalkerHag = card("Stalker Hag") {
    manaCost = "{B/G}{B/G}{B/G}"
    colorIdentity = "BG"
    typeLine = "Creature — Hag"
    power = 3
    toughness = 2
    oracleText = "Swampwalk, forestwalk (This creature can't be blocked as long as defending player " +
        "controls a Swamp or a Forest.)"

    keywords(Keyword.SWAMPWALK, Keyword.FORESTWALK)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "129"
        artist = "Dave Kendall"
        flavorText = "Her hunt is silent until a bone snaps or flesh tears. Her victims never know to scream."
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c0eed33-553a-4865-9b22-30c33fbd1c51.jpg"
    }
}
