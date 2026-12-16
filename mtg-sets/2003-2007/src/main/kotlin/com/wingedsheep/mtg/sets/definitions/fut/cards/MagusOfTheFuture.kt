package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.PlayFromTopOfLibrary

/**
 * Magus of the Future
 * {2}{U}{U}{U}
 * Creature — Human Wizard
 * 2/3
 *
 * Play with the top card of your library revealed.
 * You may play lands and cast spells from the top of your library.
 *
 * The creature version of Future Sight; same static ability.
 */
val MagusOfTheFuture = card("Magus of the Future") {
    manaCost = "{2}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 3
    oracleText = "Play with the top card of your library revealed.\n" +
        "You may play lands and cast spells from the top of your library."

    staticAbility {
        ability = PlayFromTopOfLibrary
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Anthony Francisco"
        flavorText = "Those gifted with the sight have one eye in the present and the other in the future."
        imageUri = "https://cards.scryfall.io/normal/front/7/0/7025e614-7d08-4915-a985-3b876f1bdd1c.jpg?1783943120"
        ruling("2021-03-19", "You must follow the normal timing permissions and restrictions of the spells you cast from your library.")
        ruling("2021-03-19", "You still pay all costs for a spell you cast from your library, including additional costs. You may also pay alternative costs.")
        ruling("2021-03-19", "Magus of the Future doesn't change when you can play lands. You can do so only during your main phase when you have priority and the stack is empty.")
        ruling("2021-03-19", "Playing a land from the top of your library counts as your land play for the turn.")
    }
}
