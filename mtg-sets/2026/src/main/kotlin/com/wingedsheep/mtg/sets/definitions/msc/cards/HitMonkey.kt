package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val HitMonkey = card("Hit-Monkey") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Monkey Assassin"
    power = 3
    toughness = 3
    oracleText = "This spell can't be countered.\n" +
        "Reach, vigilance, deathtouch, hexproof, haste"

    cantBeCountered = true

    keywords(Keyword.REACH, Keyword.VIGILANCE, Keyword.DEATHTOUCH, Keyword.HEXPROOF, Keyword.HASTE)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "723"
        artist = "Peter Scanlan"
        flavorText = "\"He's a hitman. Who's a monkey. You don't believe me. Look around you, dude—he's real!\"\n—Deadpool, Wade Wilson"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a253dc9-1593-4914-90ca-309aa3aed53d.jpg?1783903038"
    }
}
