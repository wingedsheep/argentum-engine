package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhyrexianDevourer = card("Phyrexian Devourer") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Construct"
    power = 1
    toughness = 1
    oracleText = "When this creature's power is 7 or greater, sacrifice it.\n" +
        "Exile the top card of your library: Put X +1/+1 counters on this creature, where X is the exiled " +
        "card's mana value."

    stateTriggeredAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Any.powerAtLeast(7))
        effect = Effects.SacrificeTarget(EffectTarget.Self)
        description = "When this creature's power is 7 or greater, sacrifice it."
    }

    activatedAbility {
        cost = Costs.ExileTopOfLibrary(1)
        effect = Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE,
            DynamicAmounts.manaValueOf(EffectTarget.ExiledAsCost()),
            EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "125"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/319430fa-11e4-426e-8297-67df8474c3cc.jpg?1783947161"
        ruling("2011-09-22", "Phyrexian Devourer’s first ability continually checks its power as a state trigger. Once it triggers, it won’t trigger again as long as the ability is on the stack. If the ability is countered and the trigger condition is still true, it will immediately trigger again. If the ability resolves, you’ll have to sacrifice Phyrexian Devourer even if its power has been reduced to 6 or less by then.")
    }
}
