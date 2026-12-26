package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CategoryPickPurpose

val Tremble = card("Tremble") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each player sacrifices a land of their choice."

    spell {
        effect = Effects.Pipeline {
            val chosen = chooseOnePerCategory(
                gather(GameObjectFilter.Land),
                listOf(GameObjectFilter.Land),
                purpose = CategoryPickPurpose.SACRIFICE
            )
            sacrifice(chosen)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "225"
        artist = "Ciruelo"
        flavorText = "Otaria's frequent tremors are the last stages of Dominaria's recovery from the Phyrexian war."
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e1dc36f-3fdd-42cf-9d3a-695f4bf60c68.jpg?1783945222"
    }
}
