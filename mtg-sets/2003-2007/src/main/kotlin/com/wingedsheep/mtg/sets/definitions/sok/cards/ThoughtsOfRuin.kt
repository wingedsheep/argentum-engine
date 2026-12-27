package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThoughtsOfRuin = card("Thoughts of Ruin") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each player sacrifices a land of their choice for each card in your hand."

    spell {
        effect = Effects.Sacrifice(
            GameObjectFilter.Land, DynamicAmounts.cardsInYourHand(), EffectTarget.PlayerRef(Player.Each)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "118"
        artist = "John Avon"
        flavorText = "\"In our war with the kami, we annihilate what is our own. Do they too suffer ruination in their hidden world?\"\n—Diary of Azusa"
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a0f2db3-41a6-4283-9812-46b6ae6d1df6.jpg?1783944143"
    }
}
