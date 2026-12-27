package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity


/**
 * Compulsion
 * {1}{U}
 * Enchantment
 * {1}{U}, Discard a card: Draw a card.
 * {1}{U}, Sacrifice this enchantment: Draw a card.
 */
val Compulsion = card("Compulsion") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "{1}{U}, Discard a card: Draw a card.\n{1}{U}, Sacrifice this enchantment: Draw a card."
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{U}"), Costs.DiscardCard)
        effect = Effects.DrawCards(1)
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{U}"), Costs.SacrificeSelf)
        effect = Effects.DrawCards(1)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d1f56e8-55cb-4b81-9946-9f0f813e3d4a.jpg"
    }
}
