package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RikalaHomaridKing = card("Rikala, Homarid King") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Lobster Noble"
    power = 0
    toughness = 4
    oracleText = "At the beginning of your upkeep, put a tide counter on Rikala. Then if there are four or more " +
        "tide counters on Rikala, remove them.\n" +
        "Creatures you control get +1/+0 for each tide counter on Rikala.\n" +
        "Whenever you tap an Island for mana, if there are three or more tide counters on Rikala, add an " +
        "additional {U}."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.TIDE, 1, EffectTarget.Self) then
            Effects.If(Conditions.SourceCounterCountAtLeast(CounterType.TIDE, 4), Effects.RemoveAllCountersOfType(CounterType.TIDE, EffectTarget.Self))
    }

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.AllCreaturesYouControl,
            powerBonus = DynamicAmounts.countersOnSelf(CounterType.TIDE),
            toughnessBonus = DynamicAmounts.fixed(0)
        )
    }

    // A triggered mana ability (CR 605.1b): it never uses the stack.
    staticAbility {
        ability = AdditionalManaOnSourceTap(
            sourceFilter = GameObjectFilter.Land.withSubtype("Island").youControl(),
            color = Color.BLUE,
            amount = DynamicAmounts.conditional(Conditions.SourceCounterCountAtLeast(CounterType.TIDE, 3), 1, 0)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Christopher Burdett"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01f1ab6c-446d-4a38-b40d-39ea04f5977d.jpg?1796744337"
    }
}
