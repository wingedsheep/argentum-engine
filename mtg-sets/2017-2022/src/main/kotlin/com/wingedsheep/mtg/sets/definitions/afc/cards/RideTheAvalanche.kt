package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RideTheAvalanche = card("Ride the Avalanche") {
    manaCost = "{G}{U}"
    colorIdentity = "UG"
    typeLine = "Instant"
    oracleText = "The next spell you cast this turn can be cast as though it had flash. When you next cast a spell " +
        "this turn, put X +1/+1 counters on up to one target creature, where X is the mana value of that " +
        "spell."

    spell {
        effect = Effects.GrantFlashToNextSpell() then Effects.CreateDelayedTrigger(
            trigger = Triggers.you.casts(), fireOnce = true
        ) {
            val creature = target(TargetFilter.Creature, optional = true)
            effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.triggeringSpellManaValue(), creature)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Andrew Mar"
        flavorText = "The mountain will build your cairn of snow and ice and stone."
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e32eded-f9a2-4512-b82e-64445f8df8a3.jpg?1783926238"
        ruling("2021-07-23", "Casting Ride the Avalanche doesn't require a target. As you put the delayed triggered ability on the stack after casting your next spell, you choose the target creature, if any.")
    }
}
