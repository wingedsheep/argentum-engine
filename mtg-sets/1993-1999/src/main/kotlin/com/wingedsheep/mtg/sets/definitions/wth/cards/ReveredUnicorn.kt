package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity

val ReveredUnicorn = card("Revered Unicorn") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Unicorn"
    power = 2
    toughness = 3
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "When this creature leaves the battlefield, you gain life equal to the number of age counters on it."

    cumulativeUpkeep(ManaCost.parse("{1}"))
    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.GainLife(DynamicAmounts.lastKnownSourceCounters(CounterType.AGE))
        description = "When this creature leaves the battlefield, you gain life equal to the number of age counters on it."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "David A. Cherry"
        flavorText = "\"I felt unworthy even to dream of it.\"\n—Hanna, *Weatherlight* navigator"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c642dd2-1a3e-4b08-917e-6e8aed358b72.jpg?1783946745"
        ruling("2008-04-01", "Revered Unicorn’s leaves-the-battlefield ability triggers no matter how it leaves the battlefield, not just when you don’t pay its cumulative upkeep.")
        ruling("2008-04-01", "If you choose not to pay Revered Unicorn’s cumulative upkeep, it will still get an age counter before being sacrificed, which impacts the amount of life you gain.")
    }
}
