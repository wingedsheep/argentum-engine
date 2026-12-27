package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MagmaHellion = card("Magma Hellion") {
    manaCost = "{6}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Hellion"
    power = 5
    toughness = 4
    oracleText = "Assist (Another player can pay up to {6} of this spell's cost.)\n" +
        "Trample, haste"

    keywords(Keyword.ASSIST, Keyword.TRAMPLE, Keyword.HASTE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "61"
        artist = "Jason Felix"
        flavorText = "The stadium is well-stocked with hazards to force the action if combatants show too much caution."
        imageUri = "https://cards.scryfall.io/normal/front/e/f/ef9d02dc-4cb2-4ae1-84c3-e70aeb3c29ff.jpg?1783934857"
        ruling("2018-06-08", "Only the generic mana portion of a spell’s cost can be paid with assist. Any colored mana costs must be paid by the spell’s controller, even if the assisting player paid mana of that color.")
        ruling("2018-06-08", "You may reveal a card with assist and discuss how to pay for it before you begin to cast the spell. Targets are chosen for that spell before you choose another player to help you pay for it and before that player has committed any mana to doing so.")
        ruling("2018-06-08", "Assist allows another player to pay for any amount of generic mana. If an effect changes the cost of the spell, the amount that player may pay will be more or less than the amount in the spell’s reminder text.")
        ruling("2018-06-08", "If an effect allows a player to cast a spell spending mana “as though it were mana of any color” or “of any type,” that player must still pay for the colored mana in that spell’s total cost. That cost doesn’t become generic.")
    }
}
