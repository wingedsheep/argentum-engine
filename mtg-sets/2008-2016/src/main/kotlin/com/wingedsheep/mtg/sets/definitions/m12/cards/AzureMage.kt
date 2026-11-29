package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Azure Mage
 * {1}{U}
 * Creature — Human Wizard
 * 2 / 1
 *
 * {3}{U}: Draw a card.
 */
val AzureMage = card("Azure Mage") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    oracleText = "{3}{U}: Draw a card."
    power = 2
    toughness = 1

    activatedAbility {
        cost = Costs.Mana("{3}{U}")
        effect = Effects.DrawCards(1)
        description = "{3}{U}: Draw a card."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "45"
        artist = "Izzy"
        flavorText = "\"We draw our power from the infinite ocean of the mind, where all manner of things can be conceived.\"\n—Azure creed"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a473897f-49eb-4e0f-a5b6-ea75e10be91a.jpg"
    }
}
