package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EshkiTemursRoar = card("Eshki, Temur's Roar") {
    manaCost = "{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast a creature spell, put a +1/+1 counter on Eshki. If that spell's power is 4 or " +
        "greater, draw a card. If that spell's power is 6 or greater, Eshki deals damage equal to Eshki's " +
        "power to each opponent."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.triggeringPower(), ComparisonOperator.GTE, 4),
                Effects.DrawCards(1)
            ) then Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.triggeringPower(), ComparisonOperator.GTE, 6),
                Effects.DealDamage(DynamicAmounts.sourcePower(), EffectTarget.PlayerRef(Player.EachOpponent))
            )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Billy Christian"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ff9aa863-8773-452d-946c-ae334c632e11.jpg?1790528795"
    }
}
