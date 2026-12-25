package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

/**
 * Sunscour — Coldsnap #19 (canonical printing)
 * {5}{W}{W} · Sorcery
 */
val Sunscour = card("Sunscour") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "You may exile two white cards from your hand rather than pay this spell's mana cost.\n" +
        "Destroy all creatures."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.ExileCards(
                count = 2,
                filter = GameObjectFilter.Any.withColor(Color.WHITE),
                fromZone = CostZone.HAND
            )
        )
    )

    spell {
        effect = Effects.DestroyAll(GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Jim Murray"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44c726db-a30a-4e76-9fbf-ec6d5cd7a1ba.jpg?1783943367"
        ruling("2006-07-15", "Paying the alternative cost doesn't change when you can cast the spell. A creature spell you cast this way, for example, can still only be cast during your main phase while the stack is empty.")
        ruling("2006-07-15", "You can't exile a card from your hand to pay for itself. At the time you would pay costs, that card is on the stack, not in your hand.")
    }
}
