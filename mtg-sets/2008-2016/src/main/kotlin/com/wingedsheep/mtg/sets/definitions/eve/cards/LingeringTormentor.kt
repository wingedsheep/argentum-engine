package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Lingering Tormentor
 * {3}{B}
 * Creature — Spirit
 * 2/2
 * Fear (This creature can't be blocked except by artifact creatures and/or black creatures.)
 * Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the battlefield
 * under its owner's control with a -1/-1 counter on it.)
 */
val LingeringTormentor = card("Lingering Tormentor") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "Fear (This creature can't be blocked except by artifact creatures and/or black creatures.)\n" +
        "Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the " +
        "battlefield under its owner's control with a -1/-1 counter on it.)"

    keywords(Keyword.FEAR, Keyword.PERSIST)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "36"
        artist = "Joshua Hagler"
        flavorText = "The bogeyman doesn't disappear when you close your eyes."
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5165880-9727-4f52-9633-fd5cecce7f01.jpg"
    }
}
