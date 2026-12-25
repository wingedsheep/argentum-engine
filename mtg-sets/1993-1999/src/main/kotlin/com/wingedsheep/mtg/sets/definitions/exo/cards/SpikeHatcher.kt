package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SpikeHatcher = card("Spike Hatcher") {
    manaCost = "{6}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spike"
    power = 0
    toughness = 0
    oracleText = "This creature enters with six +1/+1 counters on it.\n" +
        "{2}, Remove a +1/+1 counter from this creature: Put a +1/+1 counter on target creature.\n" +
        "{1}, Remove a +1/+1 counter from this creature: Regenerate this creature."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 6, selfOnly = true))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "Stephen Daniele"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f79fb79-37a0-483f-ba19-853cbfffc73d.jpg?1783946502"
    }
}
