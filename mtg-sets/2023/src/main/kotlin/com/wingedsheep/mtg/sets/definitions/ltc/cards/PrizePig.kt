package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PrizePig = card("Prize Pig") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Boar"
    power = 0
    toughness = 3
    oracleText = "Whenever you gain life, put that many ribbon counters on this creature. Then if there are three " +
        "or more ribbon counters on this creature, remove those counters and untap it.\n" +
        "{T}: Add one mana of any color."

    val ribbon = CounterType("RIBBON")

    triggeredAbility {
        trigger = Triggers.you.gainsLife()
        effect = Effects.AddDynamicCounters(ribbon, DynamicAmounts.triggerLifeGained(), EffectTarget.Self) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.countersOnSelf(ribbon), ComparisonOperator.GTE, 3),
                Effects.RemoveAllCountersOfType(ribbon, EffectTarget.Self) then Effects.Untap(EffectTarget.Self)
            )
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Bartłomiej Gaweł"
        flavorText = "The habit of building farmhouses and barns began among the inhabitants of the Marish down by the Brandywine."
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0b202d8-3c25-467e-86ed-6bea19bb869f.jpg?1783916025"
        ruling("2023-06-16", "If there are three or more ribbon counters on Prize Pig after you put ribbon counters on it, all of the counters will be removed. It does not matter whether or not Prize Pig is already untapped.")
    }
}
