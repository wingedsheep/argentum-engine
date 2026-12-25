package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Hexavus = card("Hexavus") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 0
    toughness = 0
    oracleText = "Flying\n" +
        "This creature enters with six +1/+1 counters on it.\n" +
        "{1}, Remove a +1/+1 counter from this creature: Put a flying counter on another target creature.\n" +
        "{1}, Remove a counter from another creature you control: Put a +1/+1 counter on this creature."

    keywords(Keyword.FLYING)

    replacementEffect(EntersWithCounters(count = 6, selfOnly = true))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        val t = target(TargetFilter.Creature.other())
        effect = Effects.AddCounters(CounterType.FLYING, 1, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.RemoveCounters(filter = GameObjectFilter.Creature.notSourceItself()))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b599064e-1c44-4df0-ac7d-d2eb0ba44b16.jpg?1783919721"
    }
}
