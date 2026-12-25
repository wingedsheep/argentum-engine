package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

/**
 * Allosaurus Rider — Coldsnap #101 (canonical printing)
 * {5}{G}{G} · Creature — Elf Warrior
 */
val AllosaurusRider = card("Allosaurus Rider") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Warrior"
    oracleText = "You may exile two green cards from your hand rather than pay this spell's mana cost.\n" +
        "Allosaurus Rider's power and toughness are each equal to 1 plus the number of lands you control."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.ExileCards(
                count = 2,
                filter = GameObjectFilter.Any.withColor(Color.GREEN),
                fromZone = CostZone.HAND
            )
        )
    )

    dynamicStats(DynamicAmounts.landsYouControl(), powerOffset = 1, toughnessOffset = 1)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e0f3ba39-5b4d-4a7c-9215-7e349aecbeb3.jpg?1783943333"
        ruling("2006-07-15", "Paying the alternative cost doesn't change when you can cast the spell. A creature spell you cast this way, for example, can still only be cast during your main phase while the stack is empty.")
        ruling("2006-07-15", "You can't exile a card from your hand to pay for itself. At the time you would pay costs, that card is on the stack, not in your hand.")
    }
}
