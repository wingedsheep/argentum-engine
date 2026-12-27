package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LylaHolographicAssistant = card("Lyla, Holographic Assistant") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Artifact Creature — Illusion Advisor"
    power = 2
    toughness = 2
    oracleText = "Whenever you draw a card, put a +1/+1 counter on target creature."

    triggeredAbility {
        trigger = Triggers.you.draws()
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "Nereida"
        flavorText = "\"I'm a 22nd century Lyrate Life-form Approximation. I already know what you need before you do.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/6/26ea86d7-34f8-4358-8fdf-a18e53397755.jpg?1783905375"
    }
}
