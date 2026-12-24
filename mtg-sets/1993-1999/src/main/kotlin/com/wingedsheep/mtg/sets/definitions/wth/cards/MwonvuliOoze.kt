package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MwonvuliOoze = card("Mwonvuli Ooze") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ooze"
    oracleText = "Cumulative upkeep {2} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay {2} for each age counter on it.)\n" +
        "Mwonvuli Ooze's power and toughness are each equal to 1 plus twice the number of age counters on it."

    cumulativeUpkeep(ManaCost.parse("{2}"))

    dynamicStats(
        source = DynamicAmounts.countersOn(EffectTarget.Self, CounterType.AGE) * 2,
        powerOffset = 1,
        toughnessOffset = 1
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "135"
        artist = "Zina Saunders"
        flavorText = "\"Ewww!\""
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa9c6f65-93a1-4913-87e7-a17ebfcc7780.jpg?1783946719"
        ruling("2008-04-01", "If you choose not to pay Mwonvuli Ooze’s cumulative upkeep, it will still get an age counter before being sacrificed. Its power and toughness will momentarily increase before being put into the graveyard, which might matter to certain other cards (such as Proper Burial).")
        ruling("2004-10-04", "Its power/toughness changes when the cumulative upkeep resolves, not when it triggers.")
    }
}
