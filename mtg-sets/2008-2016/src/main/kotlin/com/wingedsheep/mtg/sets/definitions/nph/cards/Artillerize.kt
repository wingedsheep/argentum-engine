package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Artillerize
 * {3}{R}
 * Instant
 * As an additional cost to cast this spell, sacrifice an artifact or creature.
 * Artillerize deals 5 damage to any target.
 */
val Artillerize = card("Artillerize") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, sacrifice an artifact or creature.\n" +
        "Artillerize deals 5 damage to any target."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Artifact or GameObjectFilter.Creature))

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(5, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "Johann Bodin"
        imageUri = "https://cards.scryfall.io/normal/front/0/3/034522ae-f531-44d9-b186-ada046ce0abc.jpg?1783941310"
    }
}
