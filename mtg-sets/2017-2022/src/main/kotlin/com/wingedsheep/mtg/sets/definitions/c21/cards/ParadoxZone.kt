package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ParadoxZone = card("Paradox Zone") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "This enchantment enters with a growth counter on it.\n" +
        "At the beginning of your end step, double the number of growth counters on this enchantment. Then " +
        "create a 0/0 green and blue Fractal creature token. Put X +1/+1 counters on it, where X is the " +
        "number of growth counters on this enchantment."

    replacementEffect(EntersWithCounters(CounterType.GROWTH, 1, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.DoubleCounters(CounterType.GROWTH, EffectTarget.Self) then
            Effects.CreateToken(
                power = 0,
                toughness = 0,
                colors = setOf(Color.GREEN, Color.BLUE),
                creatureTypes = setOf("Fractal"),
                imageUri = "https://cards.scryfall.io/normal/front/9/1/910f48ab-b04e-4874-b31d-a86a7bc5af14.jpg?1783927192",
            ) then Effects.AddCountersToCollection(
                CollectionSlot.CreatedTokens,
                CounterType.PLUS_ONE_PLUS_ONE,
                DynamicAmounts.countersOnSelf(CounterType.GROWTH),
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Ryan Yee"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1116eb3-4d16-4404-b29d-7d96d7eaa703.jpg?1783927589"
    }
}
