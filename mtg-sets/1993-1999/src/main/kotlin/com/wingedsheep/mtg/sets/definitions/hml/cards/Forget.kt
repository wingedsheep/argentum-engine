package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Forget = card("Forget") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target player discards two cards, then draws as many cards as they discarded this way."

    spell {
        val player = target(Targets.Player)
        effect = Patterns.Hand.discardCards(2, player) then
            Effects.DrawCards(Patterns.Hand.discarded.count, player)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Mike Kimble"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df3115a9-ad65-4213-9320-6f39c11676f3.jpg?1783947297"
    }
}
