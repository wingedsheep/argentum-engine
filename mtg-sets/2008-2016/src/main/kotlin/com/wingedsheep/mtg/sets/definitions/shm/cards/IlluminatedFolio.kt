package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Illuminated Folio
 * {5}
 * Artifact — Book
 *
 * {1}, {T}, Reveal two cards from your hand that share a color: Draw a card.
 *
 * - The reveal is `Costs.RevealFromHand(2, sharedColor = true)`: the two cards stay in hand
 *   (CR 701.20b), must have a color in common, and a colorless card shares a color with nothing.
 *   With no two same-colored cards in hand the ability can't be activated.
 */
val IlluminatedFolio = card("Illuminated Folio") {
    manaCost = "{5}"
    typeLine = "Artifact — Book"
    oracleText = "{1}, {T}, Reveal two cards from your hand that share a color: Draw a card."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.RevealFromHand(2, sharedColor = true))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "254"
        artist = "Jim Pavelec"
        flavorText = "Most such relics remain clasped shut for fear of what ominous truths might be carved into the diptych inside."
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73d473d9-f52e-4357-b25a-e8bdcc833f09.jpg?1783942711"
    }
}
