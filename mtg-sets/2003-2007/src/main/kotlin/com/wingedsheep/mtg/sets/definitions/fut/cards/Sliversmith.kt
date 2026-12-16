package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Sliversmith
 * {2}
 * Artifact Creature — Spellshaper
 * 1/1
 * {1}, {T}, Discard a card: Create a 1/1 colorless Sliver artifact creature token named Metallic Sliver.
 *
 * The token copies only what the text says, not the printed Metallic Sliver card, so it has no mana
 * cost. Future Sight has no token set on Scryfall; the token uses its Time Spiral Remastered (`ttsr`) art.
 */
val Sliversmith = card("Sliversmith") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{1}, {T}, Discard a card: Create a 1/1 colorless Sliver artifact creature token named Metallic Sliver."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.DiscardCard)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            creatureTypes = setOf("Sliver"),
            name = "Metallic Sliver",
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/2/c/2c7e0d67-b627-4cf7-8f56-e1f0bd75cd5c.jpg?1783927689",
        )
        description = "{1}, {T}, Discard a card: Create a 1/1 colorless Sliver artifact creature token named Metallic Sliver."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "163"
        artist = "John Avon"
        flavorText = "After centuries of labor, its creations outnumber those they were to mimic."
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b242b7dd-a632-4024-a69a-179a63fb93a8.jpg?1783943091"
        ruling("2021-03-19", "Unlike the card Metallic Sliver, the token has no mana cost. Its mana value is 0.")
    }
}
