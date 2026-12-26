package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val SkyshroudRidgeback = card("Skyshroud Ridgeback") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 3
    oracleText = "Fading 2 (This creature enters with two fade counters on it. At the beginning of your upkeep, " +
        "remove a fade counter from it. If you can't, sacrifice it.)"

    keywordAbility(KeywordAbility.fading(2))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "120"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/410896ab-d3dc-478c-bfd1-c0cad5b1180a.jpg?1783945812"
    }
}
