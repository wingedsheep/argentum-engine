package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction

/**
 * Emberwilde Augur
 * {1}{R}
 * Creature — Goblin Shaman
 * 2/1
 *
 * Sacrifice this creature: It deals 3 damage to target player or planeswalker. Activate only during your upkeep.
 */
val EmberwildeAugur = card("Emberwilde Augur") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Shaman"
    power = 2
    toughness = 1
    oracleText = "Sacrifice this creature: It deals 3 damage to target player or planeswalker. Activate only during your upkeep."

    activatedAbility {
        cost = Costs.SacrificeSelf
        restrictions = listOf(
            ActivationRestriction.All(
                ActivationRestriction.OnlyDuringYourTurn,
                ActivationRestriction.DuringStep(Step.UPKEEP)
            )
        )
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(3, victim)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "97"
        artist = "Brandon Kitkouski"
        flavorText = "Legends say a djinn gave the goblins a gift they could never hope to master."
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc78dbef-315c-4f9b-8a1a-76a62a941182.jpg"
    }
}
