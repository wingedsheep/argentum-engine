package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity

val ArcticNishoba = card("Arctic Nishoba") {
    manaCost = "{5}{G}"
    colorIdentity = "GW"
    typeLine = "Creature — Cat Warrior"
    oracleText = "Trample\n" +
        "Cumulative upkeep {G} or {W} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "When this creature dies, you gain 2 life for each age counter on it."
    power = 6
    toughness = 6

    keywords(Keyword.TRAMPLE)

    cumulativeUpkeep(ManaCost.parse("{G/W}"), costText = "{G} or {W}")

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.GainLife(DynamicAmounts.lastKnownSourceCounters(CounterType.AGE) * 2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "102"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8da62ada-b7cd-4110-a213-281f00fca3e7.jpg?1783943333"
        ruling(
            "2008-10-01",
            "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep " +
                "is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if a " +
                "permanent with “cumulative upkeep {1}” has three age counters on it when its cumulative upkeep " +
                "ability triggers, it gets another age counter and then its controller chooses to either pay {4} or " +
                "sacrifice the permanent."
        )
    }
}
