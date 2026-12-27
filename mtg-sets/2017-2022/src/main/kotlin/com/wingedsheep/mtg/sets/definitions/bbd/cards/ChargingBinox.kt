package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ChargingBinox = card("Charging Binox") {
    manaCost = "{7}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 7
    toughness = 5
    oracleText = "Assist (Another player can pay up to {7} of this spell's cost.)\n" +
        "Trample"

    keywords(Keyword.ASSIST, Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "66"
        artist = "Jason Felix"
        flavorText = "Arena beasts are bred for flashiness and foul temper. An extra head addresses both requirements."
        imageUri = "https://cards.scryfall.io/normal/front/6/8/68222ab7-7b9c-43e5-b80e-db643d80a6d9.jpg?1783934855"
        ruling("2018-06-08", "Only the generic mana portion of a spell’s cost can be paid with assist. Any colored mana costs must be paid by the spell’s controller, even if the assisting player paid mana of that color.")
        ruling("2018-06-08", "You may reveal a card with assist and discuss how to pay for it before you begin to cast the spell. Targets are chosen for that spell before you choose another player to help you pay for it and before that player has committed any mana to doing so.")
        ruling("2018-06-08", "Assist allows another player to pay for any amount of generic mana. If an effect changes the cost of the spell, the amount that player may pay will be more or less than the amount in the spell’s reminder text.")
        ruling("2018-06-08", "If an effect allows a player to cast a spell spending mana “as though it were mana of any color” or “of any type,” that player must still pay for the colored mana in that spell’s total cost. That cost doesn’t become generic.")
    }
}
