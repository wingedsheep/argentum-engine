package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Ovinomancer = card("Ovinomancer") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 0
    toughness = 1
    oracleText = "When this creature enters, sacrifice it unless you return three basic lands you control to their " +
        "owner's hand.\n" +
        "{T}, Return this creature to its owner's hand: Destroy target creature. It can't be regenerated. " +
        "That creature's controller creates a 0/1 green Sheep creature token."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.ReturnToHand(GameObjectFilter.BasicLand, count = 3),
            suffer = SacrificeSelfEffect
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.ReturnSelfToHand)
        val creature = target(TargetFilter.Creature)
        effect = Effects.Destroy(creature, noRegenerate = true) then Effects.CreateToken(
            power = 0,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Sheep"),
            controller = EffectTarget.TargetController
        )
        description = "{T}, Return this creature to its owner's hand: Destroy target creature. " +
            "It can't be regenerated. That creature's controller creates a 0/1 green Sheep creature token."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae4f0988-4194-4481-a6b7-27753261174a.jpg?1783946998"
        ruling("2022-12-08", "Ovinomancer is a legal target for its own ability. Activating that ability will cause Ovinomancer to return to its owner’s hand, so the ability will have an illegal target. It won’t resolve, and no one will create a Sheep token.")
    }
}
