package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ThatSRoughBuddy = card("That's Rough Buddy") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant — Lesson"
    oracleText = "Put a +1/+1 counter on target creature. Put two +1/+1 counters on that creature instead if a " +
        "creature left the battlefield under your control this turn.\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.If(Conditions.CompareAmounts(DynamicAmounts.creaturesLeftBattlefieldThisTurn(), ComparisonOperator.GT, 0), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, t), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)) then
            Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "87"
        artist = "Kazeto"
        flavorText = "\"My first girlfriend turned into the moon.\"\n—Sokka"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d08fbd18-faee-4f87-b4d4-1f43b2d73e56.jpg?1783904831"
    }
}
