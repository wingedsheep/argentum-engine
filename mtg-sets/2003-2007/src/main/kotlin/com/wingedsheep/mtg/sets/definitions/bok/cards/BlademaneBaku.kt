package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlademaneBaku = card("Blademane Baku") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "Whenever you cast a Spirit or Arcane spell, you may put a ki counter on this creature.\n" +
        "{1}, Remove X ki counters from this creature: For each counter removed, this creature gets +2/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Effects.May(Effects.AddCounters(CounterType.KI, 1, EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}"),
            Costs.RemoveXCounters(counterType = CounterType.KI, self = true)
        )
        effect = Effects.ModifyStats(DynamicAmounts.xValue() * 2, DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "95"
        artist = "Edward P. Beard, Jr."
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78bfd388-3648-4bc3-8c10-d6b3b79a9479.jpg?1783944192"
    }
}
