package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val DiamondKaleidoscope = card("Diamond Kaleidoscope") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Create a 0/1 colorless Prism artifact creature token.\n" +
        "Sacrifice a Prism token: Add one mana of any color."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 0,
            toughness = 1,
            creatureTypes = setOf("Prism"),
            artifactToken = true
        )
        description = "{3}, {T}: Create a 0/1 colorless Prism artifact creature token."
    }

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Token.withSubtype("Prism"))
        manaAbility = true
        effect = Effects.AddAnyColorMana()
        description = "Sacrifice a Prism token: Add one mana of any color."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Ron Spencer"
        flavorText = "\"A pretty toy. Now show me its tactical applications.\"\n—Telim'Tor"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/548ff852-274d-4068-818d-58a883e74a5f.jpg?1783946975"
    }
}
