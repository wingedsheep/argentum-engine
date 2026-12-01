package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Quicksilver Amulet
 * {4}
 * Artifact
 * {4}, {T}: You may put a creature card from your hand onto the battlefield.
 */
val QuicksilverAmulet = card("Quicksilver Amulet") {
    manaCost = "{4}"
    typeLine = "Artifact"
    oracleText = "{4}, {T}: You may put a creature card from your hand onto the battlefield."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = Patterns.Hand.putFromHand(filter = GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "130"
        artist = "Douglas Shuler"
        flavorText = "\"Wonderful! You got a lion on your first try. Now put it back.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ecfdebbe-6432-426f-ac2a-5a9af3047813.jpg?1783946221"
    }
}
