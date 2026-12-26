package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CategoryPickPurpose

val Simplify = card("Simplify") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Each player sacrifices an enchantment of their choice."

    spell {
        effect = Effects.Pipeline {
            val chosen = chooseOnePerCategory(
                gather(GameObjectFilter.Enchantment),
                listOf(GameObjectFilter.Enchantment),
                purpose = CategoryPickPurpose.SACRIFICE
            )
            sacrifice(chosen)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "269"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        flavorText = "A blossom's petals close inward to shut out the frost.\n—Nantuko teaching"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a43fd3e-1e08-400c-b22b-e22da82bcdee.jpg?1783945211"
    }
}
