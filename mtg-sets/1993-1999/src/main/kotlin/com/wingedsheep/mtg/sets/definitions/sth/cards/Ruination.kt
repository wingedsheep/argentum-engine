package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Ruination = card("Ruination") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy all nonbasic lands."

    spell {
        effect = Effects.DestroyAll(GameObjectFilter.NonbasicLand)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "95"
        artist = "Dermot Power"
        flavorText = "\"We have built a wall upon sand. The wall will vanish. The sand will remain.\"\n—Oracle *en*-Vec"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d45eea06-806b-4163-ac86-de6ed6d1a91e.jpg?1783946553"
    }
}
