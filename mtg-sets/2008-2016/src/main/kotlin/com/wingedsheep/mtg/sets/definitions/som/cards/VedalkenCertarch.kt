package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

/**
 * Vedalken Certarch — Scars of Mirrodin #52
 * {U} · Creature — Vedalken Wizard 1/1
 *
 * Metalcraft — {T}: Tap target artifact, creature, or land. Activate only if you control three or
 * more artifacts.
 *
 * Metalcraft gates activation only; losing artifacts afterwards doesn't counter the ability.
 */
val VedalkenCertarch = card("Vedalken Certarch") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Wizard"
    power = 1
    toughness = 1
    oracleText = "Metalcraft — {T}: Tap target artifact, creature, or land. Activate only if you control three or more artifacts."

    activatedAbility {
        cost = Costs.Tap
        val t = target(
            TargetFilter(
                GameObjectFilter(
                    cardPredicates = listOf(
                        CardPredicate.Or(listOf(CardPredicate.IsArtifact, CardPredicate.IsCreature, CardPredicate.IsLand))
                    )
                )
            )
        )
        effect = Effects.Tap(t)
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact)
            )
        )
        description = "Metalcraft — {T}: Tap target artifact, creature, or land. Activate only if you control three or more artifacts."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Karl Kopinski"
        flavorText = "\"An appropriately detailed model is indistinguishable from reality, and much easier to control.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ffbc2a26-32f1-4d9c-8ee7-74698f64dce0.jpg?1783941734"
    }
}
