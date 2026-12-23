package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VishKalBloodArbiter = card("Vish Kal, Blood Arbiter") {
    manaCost = "{4}{W}{B}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Vampire"
    power = 5
    toughness = 5
    oracleText = "Flying, lifelink\n" +
        "Sacrifice a creature: Put X +1/+1 counters on Vish Kal, where X is the sacrificed creature's power.\n" +
        "Remove all +1/+1 counters from Vish Kal: Target creature gets -1/-1 until end of turn for each " +
        "+1/+1 counter removed this way."

    keywords(Keyword.FLYING, Keyword.LIFELINK)
    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Creature)
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.sacrificedPower(), EffectTarget.Self)
    }
    activatedAbility {
        cost = Costs.RemoveAllCountersFromSelf(CounterType.PLUS_ONE_PLUS_ONE)
        val creature = target(TargetFilter.Creature)
        val penalty = -DynamicAmounts.countersRemovedAsCost()
        effect = Effects.ModifyStats(penalty, penalty, creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "234"
        artist = "Michael C. Hayes"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a5b7d724-531c-4f2f-913d-542e4034dca2.jpg?1783941165"
        ruling("2020-08-07", "Use the sacrificed creature's power as it last existed on the battlefield to determine how many +1/+1 counters to put on Vish Kal.")
        ruling("2020-08-07", "Vish Kal's last ability doesn't deal damage. It doesn't cause you to gain any life from its lifelink ability.")
    }
}
