package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DinaEssenceBrewer = card("Dina, Essence Brewer") {
    manaCost = "{1}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Dryad Druid"
    power = 2
    toughness = 3
    oracleText = "Whenever you sacrifice a creature, draw a card. This ability triggers only once each turn.\n" +
        "{2}, {T}, Sacrifice another creature: You gain X life and put X +1/+1 counters on target creature " +
        "you control, where X is the sacrificed creature's power."

    triggeredAbility {
        trigger = Triggers.you.sacrifices(GameObjectFilter.Creature)
        oncePerTurn = true
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeAnother(GameObjectFilter.Creature))
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.GainLife(DynamicAmounts.sacrificedPower()) then
            Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.sacrificedPower(), t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Pauline Voss"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9fe237b8-c02c-41ea-9fc4-b771b91d2157.jpg?1783903869"
        ruling("2026-03-20", "Use the power of the sacrificed creature as it last existed on the battlefield to determine the value of X.")
    }
}
