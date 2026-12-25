package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SoldierOn = card("Soldier On") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Put two +1/+1 counters on target creature. Untap it."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, t) then Effects.Untap(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "843"
        artist = "Lie Setiawan"
        flavorText = "\"Everything I've endured, everything I've trained for, has brought me here. You think I'll give up now?\""
        imageUri = "https://cards.scryfall.io/normal/front/9/6/9692fd8c-9eb0-459b-bd65-cd1018927d14.jpg?1783902995"
    }
}
