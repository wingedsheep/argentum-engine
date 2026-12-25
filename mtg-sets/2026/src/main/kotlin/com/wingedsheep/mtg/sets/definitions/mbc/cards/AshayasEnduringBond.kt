package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AshayasEnduringBond = card("Ashaya's Enduring Bond") {
    manaCost = "{1}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Sorcery"
    oracleText = "(You may cast a legendary sorcery only if you control a legendary creature or planeswalker.)\n" +
        "Discover X, where X is the amount of mana spent to cast this spell. (Exile cards from the top of " +
        "your library until you exile a nonland card with that mana value or less. Cast it without paying " +
        "its mana cost or put it into your hand. Put the rest on the bottom in a random order.)\n" +
        "Ashaya's Enduring Bond can be your commander."

    spell {
        effect = Effects.Discover(DynamicAmounts.totalManaSpent())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Anato Finnstark"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16b6c397-6843-4a8c-86c7-9dadaa51a1c9.jpg?1792740019"
    }
}
