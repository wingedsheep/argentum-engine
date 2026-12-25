package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val FerozUlgrothasWarden = card("Feroz, Ulgrotha's Warden") {
    manaCost = "{3}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Planeswalker — Feroz"
    oracleText = "+2: Create two 1/1 blue Bird creature tokens with flying.\n" +
        "0: Draw a card. You may put a permanent card with mana value 4 or less from your hand onto the " +
        "battlefield.\n" +
        "−7: Create a Feroz's Ban token. (It's a {6} artifact with \"Creature spells cost {2} more to cast.\")\n" +
        "Feroz, Ulgrotha's Warden can be your commander."

    startingLoyalty = 5

    loyaltyAbility(2) {
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Bird"),
            colors = setOf(Color.BLUE),
            keywords = setOf(Keyword.FLYING),
        )
    }

    loyaltyAbility(0) {
        effect = Effects.DrawCards(1) then
            Patterns.Hand.putFromHand(GameObjectFilter.Permanent.manaValueAtMost(4))
    }

    loyaltyAbility(-7) {
        effect = Effects.CreatePredefinedToken("Feroz's Ban")
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Andrey Kuzinskiy"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afdb5a3e-f689-4d19-a869-1d67f3b72ed5.jpg?1792741623"
    }
}
