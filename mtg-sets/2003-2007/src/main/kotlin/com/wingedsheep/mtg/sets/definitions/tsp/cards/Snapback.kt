package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Snapback — Time Spiral #78 (canonical printing)
 * {1}{U} · Instant · Common
 *
 * You may exile a blue card from your hand rather than pay this spell's mana cost.
 * Return target creature to its owner's hand.
 *
 * The pitch cost is Commandeer's [SelfAlternativeCost] shape with one blue card: {0} plus one
 * blue card exiled from hand. Mana value stays 2 whichever cost is paid (ruling).
 */
val Snapback = card("Snapback") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "You may exile a blue card from your hand rather than pay this spell's mana cost.\n" +
        "Return target creature to its owner's hand."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.ExileCards(
                count = 1,
                filter = GameObjectFilter.Any.withColor(Color.BLUE),
                fromZone = CostZone.HAND
            )
        )
    )

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ReturnToHand(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Alan Pollack"
        flavorText = "\"If it returns years hence, our knowledge of how to combat it will be that much greater.\"\n" +
            "—Andorel, Tolarian sentinel"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de9135ba-9b6a-4443-a1c4-882f9bfae626.jpg?1783943240"
        ruling("2021-03-19", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as the alternative cost of Snapback), add any cost increases, then apply any cost reductions. The mana value of the spell is determined by only its mana cost, no matter what the total cost to cast that spell was.")
    }
}
