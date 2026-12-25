package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkeletonScavengers = card("Skeleton Scavengers") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Skeleton"
    power = 0
    toughness = 0
    oracleText = "This creature enters with a +1/+1 counter on it.\n" +
        "Pay {1} for each +1/+1 counter on this creature: Regenerate this creature. When it regenerates " +
        "this way, put a +1/+1 counter on it."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, selfOnly = true))

    activatedAbility {
        cost = Costs.Mana("{X}")
        effect = Effects.Regenerate(
            EffectTarget.Self,
            whenRegenerated = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity)
        )
        xDefinedAs = DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57af1b3f-661a-4b02-be08-0ec721d7cab8.jpg?1783946559"
    }
}
