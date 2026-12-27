package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DeliriumSkeins = card("Delirium Skeins") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each player discards three cards."

    spell {
        effect = Effects.EachPlayerDiscards(3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "41"
        artist = "Aleksi Briclot"
        flavorText = "There came a rush, a sudden fire in the mind. Then the two saw only the sooty fog of madness, " +
            "heard only the crackling of their last thoughts burning away."
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a480f1d-1959-4318-bf66-680266fcefd0.jpg?1783943430"
        ruling(
            "2017-03-14",
            "When Delirium Skeins resolves, first the player whose turn it is chooses three cards to discard, then " +
                "each other player in turn order chooses three cards to discard, then all of those cards are " +
                "discarded simultaneously. No one sees what the other players are discarding before deciding " +
                "which cards to discard."
        )
    }
}
