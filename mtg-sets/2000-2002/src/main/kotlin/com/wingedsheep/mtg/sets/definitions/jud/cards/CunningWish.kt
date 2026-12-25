package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val CunningWish = card("Cunning Wish") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "You may reveal an instant card you own from outside the game and put it into your hand. Exile Cunning Wish."

    spell {
        selfExile()
        effect = Patterns.Sideboard.wish(Filters.Instant)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca097675-5e82-493d-beab-9fc11efd7492.jpg"
        ruling("2009-10-01", "In sanctioned play, you can choose only from your sideboard. Exiled cards are still in the game.")
    }
}
