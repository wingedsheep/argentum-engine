package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DugganPrivateDetective = card("Duggan, Private Detective") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Human Detective"
    oracleText = "Duggan's power and toughness are each equal to the number of cards in your hand.\n" +
        "Whenever Duggan enters or attacks, investigate.\n" +
        "The Most Important Punch in History — {1}{G}, {T}: Duggan deals damage equal to twice its power " +
        "to another target creature. Activate only once."

    dynamicStats(DynamicAmounts.cardsInYourHand())

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.Investigate()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{G}"), Costs.Tap)
        val t = target(TargetFilter.Creature.other())
        effect = Effects.DealDamage(DynamicAmounts.powerOf(EffectTarget.Self) * 2, t)
        restrictions = listOf(ActivationRestriction.Once)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "123"
        artist = "Craig J Spearing"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad21aafe-c093-40db-830e-da4c87055254.jpg?1783914635"
        ruling("2023-10-13", "Duggan, Private Detective's last ability can be activated only once during the game. However, if Duggan leaves and later returns to the battlefield, he's considered a new permanent (with a new set of abilities) and it can be activated again.")
    }
}
