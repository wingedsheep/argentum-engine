package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Bloodshot Trainee
 * {3}{R}
 * Creature — Goblin Warrior
 * 2/3
 *
 * {T}: This creature deals 4 damage to target creature. Activate only if this creature's power
 * is 4 or greater.
 *
 * The power check is an activation restriction only (the Greenhilt Trainee shape): once
 * activated, the ability resolves even if the Trainee's power has dropped below 4.
 */
val BloodshotTrainee = card("Bloodshot Trainee") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 2
    toughness = 3
    oracleText = "{T}: This creature deals 4 damage to target creature. Activate only if this creature's power is 4 or greater."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(4, creature)
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.CompareAmounts(
                    left = DynamicAmounts.sourcePower(),
                    operator = ComparisonOperator.GTE,
                    right = 4
                )
            )
        )
        description = "{T}: Deal 4 damage to target creature. Activate only if this creature's power is 4 or greater."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "110"
        artist = "Lucio Parrillo"
        flavorText = "\"Hrrngh! Someday I'm going to hurl this . . . er . . . roll this . . . hrrngh . . . nudge this boulder right down a cliff.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b930b146-d132-454f-b35d-4a247c14c054.jpg?1783943106"
        ruling("2020-08-07", "Once Bloodshot Trainee's ability has been activated, it will deal damage even if Bloodshot Trainee's power is less than 4 by the time the ability resolves.")
    }
}
