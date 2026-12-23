package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SacredBoon = card("Sacred Boon") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent the next 3 damage that would be dealt to target creature this turn. At the beginning of " +
        "the next end step, put a +0/+1 counter on that creature for each 1 damage prevented this way."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.PreventDamage(
            target = creature,
            amount = DynamicAmounts.fixed(3),
            onPrevented = Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.AddDynamicCounters(
                    CounterType.PLUS_ZERO_PLUS_ONE,
                    DynamicAmounts.preventedDamage(),
                    creature
                )
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "50"
        artist = "Mike Raabe"
        flavorText = "\"Divine gifts are granted to those who are worthy.\"\n—Halvor Arenson, Kjeldoran Priest"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d721569d-9cf2-4c3c-b11c-4c46c258a0d2.jpg?1783947520"
    }
}
