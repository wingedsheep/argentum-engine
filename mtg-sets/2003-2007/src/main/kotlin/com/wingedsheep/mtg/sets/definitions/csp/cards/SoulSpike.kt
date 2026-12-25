package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

/**
 * Soul Spike — Coldsnap #70 (canonical printing)
 * {5}{B}{B} · Instant
 */
val SoulSpike = card("Soul Spike") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "You may exile two black cards from your hand rather than pay this spell's mana cost.\n" +
        "Soul Spike deals 4 damage to any target and you gain 4 life."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.ExileCards(
                count = 2,
                filter = GameObjectFilter.Any.withColor(Color.BLACK),
                fromZone = CostZone.HAND
            )
        )
    )

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(4, t) then Effects.GainLife(4)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b14b97d-122b-453a-9e5f-129404f96440.jpg?1783943346"
        ruling("2006-07-15", "You can't exile a card from your hand to pay for itself. At the time you would pay costs, that card is on the stack, not in your hand.")
    }
}
