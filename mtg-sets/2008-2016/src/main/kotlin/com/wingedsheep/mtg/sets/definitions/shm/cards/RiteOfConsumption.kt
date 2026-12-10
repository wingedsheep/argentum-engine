package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Rite of Consumption
 * {1}{B}
 * Sorcery
 * As an additional cost to cast this spell, sacrifice a creature.
 * Rite of Consumption deals damage equal to the sacrificed creature's power to target player or
 * planeswalker. You gain life equal to the damage dealt this way.
 *
 * The power is the sacrificed creature's last-known power (Fling's `sacrificedPower`); the life
 * gained reads the damage actually dealt (Corrupt's `damageDealtVariable`), so prevention shrinks it.
 */
val RiteOfConsumption = card("Rite of Consumption") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice a creature.\n" +
        "Rite of Consumption deals damage equal to the sacrificed creature's power to target player or planeswalker. " +
        "You gain life equal to the damage dealt this way."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))

    spell {
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.Pipeline {
            val dealt = runStoringNumber {
                Effects.DealDamage(
                    DynamicAmounts.sacrificedPower(),
                    victim,
                    damageDealtVariable = it,
                )
            }
            run(Effects.GainLife(dealt.amount))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "76"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f62d999c-c81e-4bea-aefd-0d12251dcdd1.jpg?1783942752"
        ruling("2013-04-15", "You must sacrifice exactly one creature to cast this spell; you cannot cast it without sacrificing a creature, and you cannot sacrifice additional creatures.")
        ruling("2013-04-15", "Players can only respond once this spell has been cast and all its costs have been paid. No one can try to destroy the creature you sacrificed to prevent you from casting this spell.")
    }
}
