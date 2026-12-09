package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Savor the Moment
 * {1}{U}{U}
 * Sorcery
 *
 * Take an extra turn after this one. Skip the untap step of that turn.
 *
 * The skip is a rider on the extra turn itself ([Effects.TakeExtraTurn]'s `skipUntapStep`), so it
 * lands on exactly that turn's untap step and never on a later one if the extra turn is skipped.
 */
val SavorTheMoment = card("Savor the Moment") {
    manaCost = "{1}{U}{U}"
    typeLine = "Sorcery"
    oracleText = "Take an extra turn after this one. Skip the untap step of that turn."

    spell {
        effect = Effects.TakeExtraTurn(skipUntapStep = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Warren Mahy"
        flavorText = "The merrow took a moment for herself. She never gave it back."
        imageUri = "https://cards.scryfall.io/normal/front/9/3/93a0d9ad-31bf-4561-a5b2-f44a12a2c2c2.jpg?1783942758"
    }
}
