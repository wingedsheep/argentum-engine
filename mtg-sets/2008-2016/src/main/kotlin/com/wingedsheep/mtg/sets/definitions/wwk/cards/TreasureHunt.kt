package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Treasure Hunt
 * {1}{U}
 * Sorcery
 * Reveal cards from the top of your library until you reveal a nonland card, then put all cards
 * revealed this way into your hand.
 *
 * Explosive Revelation's reveal-until-nonland pipeline, with the whole revealed pile (the lands and
 * the nonland stopper) going to hand. If the library holds only lands, every card is revealed and
 * all of them go to hand.
 */
val TreasureHunt = card("Treasure Hunt") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Reveal cards from the top of your library until you reveal a nonland card, " +
        "then put all cards revealed this way into your hand."

    spell {
        effect = Effects.Pipeline {
            val (_, revealed) = gatherUntilMatch(GameObjectFilter.Nonland)
            reveal(revealed)
            toHand(revealed)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "42"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce73b174-2448-4914-bca3-70564191da16.jpg?1783942059"
    }
}
