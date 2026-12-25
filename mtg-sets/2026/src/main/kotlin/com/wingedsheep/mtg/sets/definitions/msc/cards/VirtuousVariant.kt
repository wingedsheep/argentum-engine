package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VirtuousVariant = card("Virtuous Variant") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spider Human Hero"
    power = 1
    toughness = 2
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "When this creature enters, put a +1/+1 counter on target creature you control."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "758"
        artist = "Tyler Walpole"
        flavorText = "\"I'm a Spider-Man from the future. No time to explain, but I'm here to save the world.\"\n—Spider-Man, Max Borne"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87c73b0e-6df9-46db-a14f-f4f5ccc30d91.jpg?1783903026"
    }
}
