package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CoralReef = card("Coral Reef") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "This enchantment enters with four polyp counters on it.\n" +
        "Sacrifice an Island: Put two polyp counters on this enchantment.\n" +
        "{U}, Tap an untapped blue creature you control, Remove a polyp counter from this enchantment: Put " +
        "a +0/+1 counter on target creature."

    replacementEffect(EntersWithCounters(counterType = CounterType.POLYP, count = 4, selfOnly = true))

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Land.withSubtype(Subtype.ISLAND))
        effect = Effects.AddCounters(CounterType.POLYP, 2, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{U}"),
            Costs.TapPermanents(1, GameObjectFilter.Creature.withColor(Color.BLUE)),
            Costs.RemoveCounterFromSelf(CounterType.POLYP)
        )
        val creature = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ZERO_PLUS_ONE, 1, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "Amy Weber"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42fe2280-a996-4072-b5bf-f4fd56607a51.jpg?1783947298"
    }
}
