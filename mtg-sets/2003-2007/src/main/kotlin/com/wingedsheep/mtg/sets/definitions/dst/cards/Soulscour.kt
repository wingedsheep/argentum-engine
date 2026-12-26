package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter


/**
 * Soulscour
 * {7}{W}{W}{W}
 * Sorcery
 * Destroy all nonartifact permanents.
 */
val Soulscour = card("Soulscour") {
    manaCost = "{7}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Destroy all nonartifact permanents."
    spell {
        effect = Effects.DestroyAll(GameObjectFilter.Nonartifact)
    }
    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Kev Walker"
        flavorText = "\"I have seen the end of times, a future in which all our kind are torn from this world.\"\n—Ushanti, leonin shaman"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b431711-ac9d-4f05-af66-44f1ca5fabf1.jpg"
    }
}
