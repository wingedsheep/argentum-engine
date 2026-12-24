package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SerratedBiskelion = card("Serrated Biskelion") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 2
    toughness = 2
    oracleText = "{T}: Put a -1/-1 counter on this creature and a -1/-1 counter on target creature."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self) then
            Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "156"
        artist = "Ron Spencer"
        flavorText = "\"Whereas I was created to protect, the biskelion was created to destroy.\"\n—Karn, silver golem"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c449126c-ac01-4a90-b967-8c3ad112091b.jpg?1783946712"
        ruling("2008-04-01", "If Serrated Biskelion leaves the battlefield before its ability resolves, you’ll still put a -1/-1 counter on the targeted creature. If the target leaves the battlefield or otherwise becomes an illegal target before the ability resolves, the ability doesn’t resolve and you won’t put a -1/-1 counter on Serrated Biskelion.")
    }
}
