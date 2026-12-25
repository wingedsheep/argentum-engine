package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ElementalSpectacle = card("Elemental Spectacle") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Vivid — Create a number of 5/5 red and green Elemental creature tokens equal to the number of " +
        "colors among permanents you control. Then you gain life equal to the number of creatures you " +
        "control."

    spell {
        effect = Effects.CreateToken(
            power = 5, toughness = 5, count = DynamicAmounts.colorsAmongPermanents(),
            creatureTypes = setOf("Elemental"),
            colors = setOf(Color.RED, Color.GREEN),
            imageUri = "https://cards.scryfall.io/normal/front/1/a/1ab6cab4-a3a5-4b48-832a-1d486e8094a5.jpg?1783904329"
        ) then Effects.GainLife(DynamicAmounts.creaturesYouControl())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Aldo Domínguez"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b012cbef-c9bc-41ac-8318-f1687340c5fa.jpg?1783904602"
    }
}
