package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Apocalypse = card("Apocalypse") {
    manaCost = "{2}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Exile all permanents. You discard your hand."

    spell {
        effect = Effects.Pipeline {
            val permanents = gather(GameObjectFilter.Permanent)
            exile(permanents)
            run(Patterns.Hand.discardHand())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "162"
        artist = "Allen Williams"
        flavorText = "\"There is a future in which I can see only mist and a single shadow.\"\n—Oracle *en*-Vec"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7ff23780-d183-4cca-ad0c-448ef325bf36.jpg?1783946633"
    }
}
