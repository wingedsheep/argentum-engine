package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SandbarCrocodile = card("Sandbar Crocodile") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Crocodile"
    power = 6
    toughness = 5
    oracleText = "Phasing (This phases in or out before you untap during each of your untap steps. While it's " +
        "phased out, it's treated as though it doesn't exist.)"

    keywords(Keyword.PHASING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "88"
        artist = "Una Fricker"
        flavorText = "\"We've run aground sandbars before, but today, a sandbar ran aground us.\"\n—Kipkemboi, Kukemssa pirate"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/450b79d9-5ab8-4699-8052-a278c316a5c3.jpg?1783947103"
    }
}
