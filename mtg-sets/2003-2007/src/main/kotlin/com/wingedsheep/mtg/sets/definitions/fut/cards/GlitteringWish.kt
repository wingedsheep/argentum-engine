package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Glittering Wish {G}{W}
 * Sorcery
 *
 * You may reveal a multicolored card you own from outside the game and put it into your hand.
 * Exile Glittering Wish.
 *
 * The Burning Wish shape ([Patterns.Sideboard.wish] over the private sideboard zone) with a
 * multicolored filter; "Exile Glittering Wish." is [selfExile].
 */
val GlitteringWish = card("Glittering Wish") {
    manaCost = "{G}{W}"
    colorIdentity = "GW"
    typeLine = "Sorcery"
    oracleText = "You may reveal a multicolored card you own from outside the game and put it into " +
        "your hand. Exile Glittering Wish."

    spell {
        selfExile()
        effect = Patterns.Sideboard.wish(GameObjectFilter.Multicolored)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "156"
        artist = "John Donahue"
        flavorText = "She wished for gold, but not for the strength to carry it."
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec73e1ba-b543-4c64-aa89-164eef1d15d6.jpg?1783943093"
    }
}
