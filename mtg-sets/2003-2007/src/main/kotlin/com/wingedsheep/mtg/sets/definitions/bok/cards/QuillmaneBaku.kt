package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val QuillmaneBaku = card("Quillmane Baku") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "Whenever you cast a Spirit or Arcane spell, you may put a ki counter on this creature.\n" +
        "{1}, {T}, Remove X ki counters from this creature: Return target creature with mana value X or less to its owner's hand."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Effects.May(Effects.AddCounters(CounterType.KI, 1, EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}"),
            Costs.Tap,
            Costs.RemoveXCounters(counterType = CounterType.KI, self = true)
        )
        val t = target(TargetFilter.Creature.manaValueAtMostX())
        effect = Effects.ReturnToHand(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "48"
        artist = "David Martin"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe9140fc-9d50-4e63-aae6-1ba2974a25a3.jpg?1783944204"
    }
}
