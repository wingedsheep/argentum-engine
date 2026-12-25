package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DeathWish = card("Death Wish") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "You may put a card you own from outside the game into your hand. You lose half your life, rounded up. Exile Death Wish."

    spell {
        selfExile()
        effect = Patterns.Sideboard.wish(revealed = false) then Effects.LoseHalfLife(roundUp = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Jeff Easley"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bf134c9-a50d-4eff-a5a8-7cfe6a010080.jpg"
        ruling("2007-05-01", "You still lose half your life, rounded up, even if you take no card.")
        ruling("2009-10-01", "In sanctioned play, you can choose only from your sideboard. Exiled cards are still in the game.")
    }
}
