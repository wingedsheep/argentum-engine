package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.freerunning
import com.wingedsheep.sdk.model.Rarity

val EagleVision = card("Eagle Vision") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Freerunning {1}{U} (You may cast this spell for its freerunning cost if you dealt combat damage to a player this turn with an Assassin or commander.)\n" +
        "Draw three cards."

    freerunning("{1}{U}")

    spell {
        effect = Effects.DrawCards(3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Kim Sokol"
        flavorText = "No mark remains hidden and no secret can be kept from an Assassin possessed of this unique gift."
        imageUri = "https://cards.scryfall.io/normal/front/5/1/5197e8d6-cbfe-4469-95e1-f17eeb4715f1.jpg?1783910987"
        ruling("2024-07-05", "Once an Assassin creature or commander you control deals combat damage to a player in a turn, you can cast spells for their freerunning costs for the rest of that turn. It doesn’t matter what happens to that Assassin or commander after that.")
    }
}
