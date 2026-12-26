package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val HaazdaShieldMate = card("Haazda Shield Mate") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 1
    oracleText = "At the beginning of your upkeep, sacrifice this creature unless you pay {W}{W}.\n" +
        "{W}: The next time a source of your choice would deal damage to you this turn, prevent that damage."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{W}{W}"),
            suffer = SacrificeSelfEffect
        )
    }

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.PreventDamage(
            sources = PreventionSourceFilter.Chosen(),
            nextInstanceOnly = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Ron Spears"
        flavorText = "The Haazda shield is broad, protecting both the free and the guilded."
        imageUri = "https://cards.scryfall.io/normal/front/8/9/8940e8c6-1423-4dbf-89c8-9055bf15d4ec.jpg?1783943445"
    }
}
