package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ForgeOfHeroes = card("Forge of Heroes") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{T}: Choose target commander that entered this turn. Put a +1/+1 counter on it if it's a creature " +
        "and a loyalty counter on it if it's a planeswalker."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter(GameObjectFilter.Permanent.commander().enteredThisTurn()))
        effect = Effects.If(
            Conditions.TargetMatchesFilter(GameObjectFilter.Creature, t),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t),
        ) then Effects.If(
            Conditions.TargetMatchesFilter(GameObjectFilter.Planeswalker, t),
            Effects.AddCounters(CounterType.LOYALTY, 1, t),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Titus Lunter"
        flavorText = "History is not delicately woven. It is hammered with fire."
        imageUri = "https://cards.scryfall.io/normal/front/8/2/826ff8c2-8a1d-45f5-a7e2-d8bf826fcadc.jpg?1783934322"
        ruling("2018-07-13", "If the target commander is somehow neither a creature nor a planeswalker (such as Arixmethes, Slumbering Isle may be), it receives no counters.")
        ruling("2018-07-13", "If the target commander is somehow a creature and a planeswalker, most likely because it's Gideon, it receives both kinds of counters.")
    }
}
