package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GeometricNexus = card("Geometric Nexus") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever a player casts an instant or sorcery spell, put a number of charge counters on this " +
        "artifact equal to that spell's mana value.\n" +
        "{6}, {T}, Remove all charge counters from this artifact: Create a 0/0 green and blue Fractal " +
        "creature token. Put X +1/+1 counters on it, where X is the number of charge counters removed this " +
        "way."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.InstantOrSorcery)
        effect = Effects.AddDynamicCounters(CounterType.CHARGE, DynamicAmounts.triggeringSpellManaValue(), EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{6}"), Costs.Tap, Costs.RemoveAllCountersFromSelf(CounterType.CHARGE))
        effect = Effects.CreateToken(
            power = 0,
            toughness = 0,
            colors = setOf(Color.GREEN, Color.BLUE),
            creatureTypes = setOf("Fractal"),
            imageUri = "https://cards.scryfall.io/normal/front/9/1/910f48ab-b04e-4874-b31d-a86a7bc5af14.jpg?1783927192",
        ) then Effects.AddCountersToCollection(
            CollectionSlot.CreatedTokens,
            CounterType.PLUS_ONE_PLUS_ONE,
            DynamicAmounts.countersRemovedAsCost(),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Jonas De Ro"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f200a52-ecf6-4890-9307-e9296080ff9a.jpg?1783927583"
    }
}
