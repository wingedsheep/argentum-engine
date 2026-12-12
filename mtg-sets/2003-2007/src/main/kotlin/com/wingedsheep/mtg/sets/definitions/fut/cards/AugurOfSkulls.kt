package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Augur of Skulls
 * {1}{B}
 * Creature — Skeleton Wizard
 * 1/1
 *
 * {1}{B}: Regenerate this creature.
 * Sacrifice this creature: Target player discards two cards. Activate only during your upkeep.
 */
val AugurOfSkulls = card("Augur of Skulls") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Skeleton Wizard"
    power = 1
    toughness = 1
    oracleText = "{1}{B}: Regenerate this creature.\n" +
        "Sacrifice this creature: Target player discards two cards. Activate only during your upkeep."

    activatedAbility {
        cost = Costs.Mana("{1}{B}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        restrictions = listOf(
            ActivationRestriction.All(
                ActivationRestriction.OnlyDuringYourTurn,
                ActivationRestriction.DuringStep(Step.UPKEEP)
            )
        )
        val player = target(Targets.Player)
        effect = Effects.Discard(2, player)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63"
        artist = "Chippy"
        flavorText = "Within each empty skull, it seeks ways to preserve its own failing undeath."
        imageUri = "https://cards.scryfall.io/normal/front/9/4/945404d5-9e44-45e7-84fd-5f8c893e7d27.jpg"
    }
}
