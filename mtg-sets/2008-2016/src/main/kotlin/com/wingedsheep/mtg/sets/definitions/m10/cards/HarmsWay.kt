package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Harm's Way — Magic 2010 #14 (canonical printing)
 * {W}
 * Instant
 * The next 2 damage that a source of your choice would deal to you and/or permanents you control
 * this turn is dealt to any target instead.
 *
 * The recipient is targeted on cast; the source is chosen on resolution. The shield is a 2-point
 * pool spent only by the chosen source's damage to you or anything you control, across instances
 * for the rest of the turn; simultaneous damage over it is split as you choose.
 */
val HarmsWay = card("Harm's Way") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "The next 2 damage that a source of your choice would deal to you and/or permanents you " +
        "control this turn is dealt to any target instead."

    spell {
        val victim = target(Targets.Any)
        effect = Effects.RedirectDamageFromChosenSource(
            protectedTarget = EffectTarget.Controller,
            redirectTo = victim,
            amount = DynamicAmounts.fixed(2),
            protectedFilter = GameObjectFilter.Permanent.youControl(),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "14"
        artist = "Dan Murayama Scott"
        flavorText = "Even when fate is already written, there's always time to change the names."
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d7e8a22d-a94e-4dfa-86a3-edb80a03d82a.jpg?1783942402"
        ruling(
            "2009-10-01",
            "As you cast Harm's Way, you target that the redirected damage will be dealt to. As Harm's Way " +
                "resolves, you choose a source of damage. You never choose the original recipient of the damage; " +
                "Harm's Way will apply to whatever the chosen source tries to deal damage to, as long as it's you " +
                "or a permanent you control."
        )
        ruling(
            "2009-10-01",
            "If the chosen source would deal just 1 damage to you or a permanent you control, Harm's Way's " +
                "effect will redirect that damage and still have a \"shield\" left for another 1 damage from that " +
                "source later in the turn."
        )
        ruling(
            "2009-10-01",
            "If the chosen source would simultaneously deal damage to multiple permanents you control (like " +
                "Pyroclasm could) or to you and at least one permanent you control (like Earthquake could), Harm's " +
                "Way will redirect just 2 of that damage. It won't redirect the next 2 damage that would be dealt " +
                "to each recipient. You choose which 2 damage is redirected. If you like, you can choose to " +
                "redirect 1 damage that would be dealt by the chosen source to each of two different recipients."
        )
        ruling(
            "2009-10-01",
            "After Harm's Way resolves, it no longer checks to see if the target is a legal target. However, if " +
                "that permanent or player can't be dealt damage at the time the chosen source would deal damage " +
                "(perhaps because the creature is no longer on the battlefield or is no longer a creature, or " +
                "because the player is no longer in the game), the damage can't be redirected. It's dealt to the " +
                "original recipient."
        )
        ruling("2009-10-01", "Harm's Way has no effect on damage that's already been dealt.")
    }
}
