package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WillowduskEssenceSeer = card("Willowdusk, Essence Seer") {
    manaCost = "{1}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Dryad Druid"
    power = 3
    toughness = 3
    oracleText = "{1}, {T}: Choose another target creature. Put a number of +1/+1 counters on it equal to the " +
        "amount of life you gained this turn or the amount of life you lost this turn, whichever is " +
        "greater. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val t = target(TargetFilter.OtherCreature)
        effect = Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE,
            DynamicAmounts.max(DynamicAmounts.lifeGainedThisTurn(), DynamicAmounts.lifeLostThisTurn()),
            t,
        )
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "6"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42a97ec1-f613-49a5-9236-7fded1a81f3b.jpg?1783927612"
    }
}
