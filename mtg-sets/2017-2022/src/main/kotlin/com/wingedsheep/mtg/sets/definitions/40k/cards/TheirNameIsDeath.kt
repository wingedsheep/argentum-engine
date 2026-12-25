package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TheirNameIsDeath = card("Their Name Is Death") {
    manaCost = "{3}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy all nonartifact creatures."

    spell {
        effect = Effects.DestroyAll(GameObjectFilter.Creature.nonartifact())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62★"
        artist = "Evan Shipard"
        flavorText = "\"When the Silent King saw what had been done, he knew at last the true nature of the C'tan, and the doom they had wrought in his name.\"\n—*The Book of Mournful Night*"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9ea57442-b2ff-4799-b147-d683c0583236.jpg?1783920902"
    }
}
