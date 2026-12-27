package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WitchMawNephilim = card("Witch-Maw Nephilim") {
    manaCost = "{G}{W}{U}{B}"
    colorIdentity = "WUBG"
    typeLine = "Creature — Nephilim"
    power = 1
    toughness = 1
    oracleText = "Whenever you cast a spell, you may put two +1/+1 counters on this creature.\n" +
        "Whenever this creature attacks, it gains trample until end of turn if its power is 10 or greater."

    triggeredAbility {
        trigger = Triggers.you.casts()
        effect = Effects.May(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.If(
            condition = Conditions.CompareAmounts(DynamicAmounts.sourcePower(), ComparisonOperator.GTE, 10),
            then = Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.Self),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "138"
        artist = "Greg Staples"
        flavorText = "When it awoke, it shattered the hillsides to make way for its passage."
        imageUri = "https://cards.scryfall.io/normal/front/1/8/185d56ab-b7f2-4eb2-9540-db8f2dc9b436.jpg"
    }
}
