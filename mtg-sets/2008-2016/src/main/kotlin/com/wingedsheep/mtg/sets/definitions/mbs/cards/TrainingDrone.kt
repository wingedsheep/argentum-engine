package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.CantBlockUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

/**
 * Training Drone
 * {3}
 * Artifact Creature — Drone
 * 4/4
 *
 * This creature can't attack or block unless it's equipped.
 *
 * "Equipped" is the controller-agnostic IsEquipped predicate (any Equipment attached counts),
 * checked on the source for both the attack and the block restriction.
 */
val TrainingDrone = card("Training Drone") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Drone"
    power = 4
    toughness = 4
    oracleText = "This creature can't attack or block unless it's equipped."

    staticAbility {
        ability = CantAttackUnless(
            Conditions.SourceMatches(GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEquipped))
        )
    }

    staticAbility {
        ability = CantBlockUnless(
            Conditions.SourceMatches(GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEquipped))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "142"
        artist = "Matt Cavotta"
        flavorText = "\"Vulshok flail, Viridian shield, loxodon blade . . . Tazzir, bring the Moriok hook and assemble the rookies.\"\n—Vy Covalt, Neurok agent"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b7e986f-5b28-46d2-8ec2-ee719b07dbfd.jpg?1783941361"
        ruling("2011-06-01", "If Training Drone has been declared as an attacking or blocking creature, and it stops being equipped later in combat, it won't stop attacking or blocking.")
    }
}
