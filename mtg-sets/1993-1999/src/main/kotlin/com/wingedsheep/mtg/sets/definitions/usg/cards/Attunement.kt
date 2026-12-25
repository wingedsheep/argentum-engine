package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Attunement = card("Attunement") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Return this enchantment to its owner's hand: Draw three cards, then discard four cards."

    activatedAbility {
        cost = Costs.ReturnSelfToHand
        effect = Effects.DrawCards(3) then Patterns.Hand.discardCards(4)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Randy Gallegos"
        flavorText = "\"The solution can hide for only so long.\"\n—Urza"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6723528-8b2c-4beb-a465-800300faf158.jpg?1783946364"
        ruling("2004-10-04", "If you have less than 4 cards, discard all you have.")
    }
}
