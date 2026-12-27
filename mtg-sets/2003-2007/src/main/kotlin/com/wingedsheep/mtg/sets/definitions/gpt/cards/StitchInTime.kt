package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val StitchInTime = card("Stitch in Time") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Sorcery"
    oracleText = "Flip a coin. If you win the flip, take an extra turn after this one."

    spell {
        effect = Effects.FlipCoin(wonEffect = Effects.TakeExtraTurn())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "Jon Foster"
        flavorText = "Quyzl was told by his mentor to \"make more time\" for his studies."
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80ee9c0d-c0ac-4c75-b254-77329dc42366.jpg"
    }
}
