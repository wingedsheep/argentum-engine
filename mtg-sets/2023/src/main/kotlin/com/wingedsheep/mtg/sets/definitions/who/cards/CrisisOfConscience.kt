package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CrisisOfConscience = card("Crisis of Conscience") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Destroy all tokens.\n" +
        "• Destroy all nonland, nontoken permanents."

    spell {
        modal(chooseCount = 1) {
            mode("Destroy all tokens") {
                effect = Effects.DestroyAll(GameObjectFilter.Permanent.token())
            }
            mode("Destroy all nonland, nontoken permanents") {
                effect = Effects.DestroyAll(GameObjectFilter.NonlandPermanent.nontoken())
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Borja Pindado"
        flavorText = "\"Just touch these two strands together and the Daleks are finished. Have I that right?\""
        imageUri = "https://cards.scryfall.io/normal/front/3/0/308d9672-58a7-4ec8-a20d-7054d76fde37.jpg?1783914680"
    }
}
