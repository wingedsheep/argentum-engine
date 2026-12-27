package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forecast
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PaladinOfPrahv = card("Paladin of Prahv") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 3
    toughness = 4
    oracleText = "Whenever this creature deals damage, you gain that much life.\n" +
        "Forecast — {1}{W}, Reveal this card from your hand: Whenever target creature deals damage this turn, " +
        "you gain that much life. (Activate only during your upkeep and only once each turn.)"

    triggeredAbility {
        trigger = Triggers.self.dealsDamage()
        effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
    }

    forecast("{1}{W}") {
        val creature = target(TargetFilter.Creature)
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.self.dealsDamage(),
            watchedTarget = creature,
            effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
        )
        description = "Forecast — {1}{W}, Reveal this card from your hand: Whenever target creature deals " +
            "damage this turn, you gain that much life."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "14"
        artist = "William Simpson"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/9797c1dc-e676-4c24-93b0-db2aae663ea2.jpg?1783943448"
    }
}
