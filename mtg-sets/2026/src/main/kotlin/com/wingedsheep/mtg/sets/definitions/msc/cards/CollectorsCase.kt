package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CollectorsCase = card("Collector's Case") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Artifact"
    oracleText = "When this artifact enters, tap up to one target creature and put two stun counters on it. (If a " +
        "permanent with a stun counter would become untapped, remove one from it instead.)\n" +
        "{3}{U}, {T}: Tap target creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.Tap(t) then Effects.AddCounters(CounterType.STUN, 2, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{U}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "617"
        artist = "Dan Brereton"
        flavorText = "\"Hardly the jewel of my collection. Yet even the most absurd of specimens has its place.\"\n—The Collector"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/3449300f-c09d-48b7-8aec-08dd518ddc26.jpg?1783903075"
    }
}
