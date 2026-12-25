package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BrinkOfMadness = card("Brink of Madness") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if you have no cards in hand, sacrifice this enchantment and " +
        "target opponent discards their hand."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CardsInHandAtMost(0)
        val t = target(Targets.Opponent)
        effect = Effects.SacrificeTarget(EffectTarget.Self) then Patterns.Hand.discardHand(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Donato Giancola"
        flavorText = "\"The fools thought me dead. But I built an empire inside my tomb.\"\n—Kerrick, sleeper agent"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ff5391d8-b546-4159-955e-16bb58052311.jpg?1783946243"
        ruling("2010-06-15", "The ability only triggers if you have no cards in your hand as your upkeep step begins.")
        ruling("2010-06-15", "You must sacrifice Brink of Madness if possible, but the opponent discards their hand even if you can’t sacrifice it for some reason (for example, if it were returned to its owner’s hand before the ability resolved).")
    }
}
