package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Mindculling
 * {5}{U}
 * Sorcery
 * You draw two cards and target opponent discards two cards.
 */
val Mindculling = card("Mindculling") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "You draw two cards and target opponent discards two cards."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.DrawCards(2) then Effects.Discard(2, opponent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Cos Koniotis"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6faf4372-6fb5-48aa-9b94-b0e77c867116.jpg?1783941319"
    }
}
