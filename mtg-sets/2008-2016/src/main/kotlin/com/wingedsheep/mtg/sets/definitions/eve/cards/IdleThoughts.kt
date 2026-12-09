package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Idle Thoughts
 * {3}{U}
 * Enchantment
 *
 * {2}: Draw a card if you have no cards in hand.
 *
 * Unlike Fool's Tome, the ability can be activated with cards in hand; the empty-hand check
 * happens at resolution ([Effects.If] over [Conditions.EmptyHand]), not as an activation
 * restriction.
 */
val IdleThoughts = card("Idle Thoughts") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "{2}: Draw a card if you have no cards in hand."

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.If(
            condition = Conditions.EmptyHand,
            then = Effects.DrawCards(1)
        )
        description = "{2}: Draw a card if you have no cards in hand."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "Steven Belledin"
        flavorText = "Inspiration strikes the uncluttered mind."
        imageUri = "https://cards.scryfall.io/normal/front/7/9/797f80be-019d-4e44-a48d-43c6e52d2ab5.jpg?1783942690"
        ruling("2008-08-01", "You can activate the ability whether or not you have any cards in your hand. However, you'll draw a card only if your hand is empty when the ability resolves. (This card works differently than the Tempest card Fool's Tome.)")
    }
}
