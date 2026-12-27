package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val StudyTheClassics = card("Study the Classics") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Put a +1/+1 counter on target creature, then double the number of +1/+1 counters on it. You gain life equal to the number of +1/+1 counters on that creature."

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t) then
            Effects.DoubleCounters(CounterType.PLUS_ONE_PLUS_ONE, t) then
            Effects.GainLife(DynamicAmounts.countersOn(t, CounterType.PLUS_ONE_PLUS_ONE))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "128"
        artist = "Leonardo Santanna"
        flavorText = "\"Well, this is *like* meditating . . .\"\n—Michelangelo"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c609e1a6-3976-4d54-889d-e95ba4f25c1f.jpg?1783904133"
        ruling("2026-01-27", "To double the number of +1/+1 counters on a creature, put a number of +1/+1 counters on it equal to the number it already has. Other cards that interact with putting counters on it will interact with this effect accordingly.")
    }
}
