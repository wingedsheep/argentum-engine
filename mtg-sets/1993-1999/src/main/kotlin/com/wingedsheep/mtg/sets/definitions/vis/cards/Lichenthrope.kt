package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ReplaceDamageWith
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Lichenthrope = card("Lichenthrope") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Plant Fungus"
    power = 5
    toughness = 5
    oracleText = "If damage would be dealt to this creature, put that many -1/-1 counters on it instead.\n" +
        "At the beginning of your upkeep, remove a -1/-1 counter from this creature."

    replacementEffect(
        ReplaceDamageWith(
            Effects.AddDynamicCounters(CounterType.MINUS_ONE_MINUS_ONE, DynamicAmounts.wouldBeDamage(), EffectTarget.Self)
        )
    )

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.RemoveCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "112"
        artist = "Bob Eggleton"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76f0c356-a81d-41d4-a8b7-8c159146a8b8.jpg?1783946982"
        ruling("2004-10-04", "This card’s effect replaces damage with placement of -1/-1 counters, so side-effects of damage to it will not trigger.")
    }
}
