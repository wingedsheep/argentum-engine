package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Tyrannize
 * {3}{B/R}{B/R}
 * Sorcery
 *
 * Target player discards their hand unless they pay 7 life.
 *
 * The targeted player is the payer (`PayOrSuffer.player`), the same punisher shape as Wand of Ith;
 * the engine only offers the payment while their life total is at least 7 (CR 119.4).
 */
val Tyrannize = card("Tyrannize") {
    manaCost = "{3}{B/R}{B/R}"
    typeLine = "Sorcery"
    oracleText = "Target player discards their hand unless they pay 7 life."

    spell {
        val victim = target(Targets.Player)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.PayLife(7),
            suffer = Patterns.Hand.discardHand(victim),
            player = victim,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "201"
        artist = "Mark Tedin"
        flavorText = "\"I can stab you where it hurts, or where you will feel absolutely nothing.\"\n—Illulia of Nighthearth"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69b7428b-8fff-4839-8b59-b268af0699c2.jpg?1783942723"
    }
}
