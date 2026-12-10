package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gloomlance — Shadowmoor #67 (canonical printing)
 * {3}{B}{B} · Sorcery
 *
 * Destroy target creature. If that creature was green or white, its controller discards a card.
 *
 * "Was green or white" is the creature as it last existed on the battlefield, so the colour check
 * is stored before the destroy (as Death's Caress does). "Its controller" is the destroyed
 * creature's last-known controller (CR 608.2h), who picks the discard from their own hand.
 */
val Gloomlance = card("Gloomlance") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target creature. If that creature was green or white, its controller discards a card."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val wasGreenOrWhite = storeNumber(
                DynamicAmounts.conditional(
                    Conditions.TargetMatchesFilter(
                        GameObjectFilter.Creature.withAnyColor(Color.GREEN, Color.WHITE),
                        creature
                    ),
                    DynamicAmounts.fixed(1),
                    DynamicAmounts.fixed(0)
                )
            )
            run(Effects.Destroy(creature))
            ifThen(Conditions.CompareAmounts(wasGreenOrWhite.amount, ComparisonOperator.GTE, 1)) {
                run(Effects.Discard(1, EffectTarget.TargetController))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "67"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "Death stings the victim only once, but those left behind feel the pain of loss with every passing memory."
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b45bfb2-7c48-4da5-a0fd-29d353221814.jpg?1783942755"
    }
}
