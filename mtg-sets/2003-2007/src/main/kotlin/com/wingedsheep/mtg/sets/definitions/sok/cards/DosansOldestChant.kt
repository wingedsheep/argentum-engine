package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DosansOldestChant = card("Dosan's Oldest Chant") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "You gain 6 life.\n" +
        "Draw a card."

    spell {
        effect = Effects.GainLife(6) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "127"
        artist = "Greg Hildebrandt"
        flavorText = "As Dosan's chant grew in volume, a second, deeper voice rose up in harmony behind it, strong enough to shake the earth and yet vibrant enough to fill the spirit."
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b525f824-fcce-48cc-887d-98d4058b1d31.jpg?1783944141"
    }
}
