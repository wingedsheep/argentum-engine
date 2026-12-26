package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val RustingGolem = card("Rusting Golem") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    oracleText = "Fading 5 (This creature enters with five fade counters on it. At the beginning of your upkeep, " +
        "remove a fade counter from it. If you can't, sacrifice it.)\n" +
        "Rusting Golem's power and toughness are each equal to the number of fade counters on it."

    keywordAbility(KeywordAbility.fading(5))

    dynamicStats(DynamicAmounts.countersOnSelf(CounterType.FADE))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "138"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c2605448-8e0d-492b-a635-468923c64625.jpg?1783945807"
    }
}
