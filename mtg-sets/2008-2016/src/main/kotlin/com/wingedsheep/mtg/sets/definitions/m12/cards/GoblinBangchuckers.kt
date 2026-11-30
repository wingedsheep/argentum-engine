package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Goblin Bangchuckers
 * {2}{R}{R}
 * Creature — Goblin Warrior
 * 2/2
 * {T}: Flip a coin. If you win the flip, this creature deals 2 damage to any target. If you lose
 * the flip, this creature deals 2 damage to itself.
 *
 * The target is chosen on activation; an illegal target fizzles the whole ability, so no coin is
 * flipped and no damage is dealt either way.
 */
val GoblinBangchuckers = card("Goblin Bangchuckers") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    oracleText = "{T}: Flip a coin. If you win the flip, this creature deals 2 damage to any target. " +
        "If you lose the flip, this creature deals 2 damage to itself."
    power = 2
    toughness = 2

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.Any)
        effect = Effects.FlipCoin(
            wonEffect = Effects.DealDamage(2, t),
            lostEffect = Effects.DealDamage(2, EffectTarget.Self),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "137"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b56ddad0-23ea-4139-a200-c76c9c46e8c5.jpg?1783941070"
        ruling(
            "2011-09-22",
            "You choose the target when you activate the ability. You don't flip the coin until the ability " +
                "resolves. Players may respond to the ability, but they won't know the results of the coin flip.",
        )
        ruling(
            "2011-09-22",
            "If the permanent or player is an illegal target when Goblin Bangchuckers' ability tries to " +
                "resolve, it won't resolve and none of its effects will happen. You won't flip a coin and no " +
                "damage will be dealt.",
        )
    }
}
