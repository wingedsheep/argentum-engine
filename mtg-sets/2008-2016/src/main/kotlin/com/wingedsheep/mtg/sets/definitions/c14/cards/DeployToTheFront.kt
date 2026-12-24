package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DeployToTheFront = card("Deploy to the Front") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Create X 1/1 white Soldier creature tokens, where X is the number of creatures on the battlefield."

    spell {
        effect = Effects.CreateToken(
            count = DynamicAmounts.allCreatures(),
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Soldier"),
            imageUri = "https://cards.scryfall.io/normal/front/a/9/a9ef7318-b46c-4463-9a30-3937f57d9c71.jpg?1783938799",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Aaron Miller"
        flavorText = "\"We will descend upon you like a plague of locusts to purge you from our lands!\"\n—Hirov, commander of the Thousand Swords"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10744088-b028-43aa-8a77-cd2a430fbfb6.jpg?1783938873"
    }
}
