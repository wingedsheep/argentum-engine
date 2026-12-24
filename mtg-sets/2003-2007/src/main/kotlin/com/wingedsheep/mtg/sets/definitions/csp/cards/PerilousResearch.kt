package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val PerilousResearch = card("Perilous Research") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Draw two cards, then sacrifice a permanent."

    spell {
        effect = Effects.DrawCards(2) then Effects.SacrificeOwn(GameObjectFilter.Permanent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "41"
        artist = "Dany Orizio"
        flavorText = "When the School of the Unseen fell, so many magical treasures lay abandoned that no amount of death could deter the stream of thieves and desperate scholars."
        imageUri = "https://cards.scryfall.io/normal/front/0/6/0669285c-5560-4f49-8d0a-44b8c33e23d0.jpg?1783943357"
    }
}
