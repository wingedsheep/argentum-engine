package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val CircuitsAct = card("Circuits Act") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Roll three six-sided dice. For each different result, create a 1/1 white Clown Robot artifact creature token."

    spell {
        effect = Effects.RollDice(count = DynamicAmounts.fixed(3), storeDistinctAs = "different") then
            Effects.CreateToken(
                count = DynamicAmounts.storedNumber("different"),
                power = 1, toughness = 1, colors = setOf(Color.WHITE),
                creatureTypes = setOf("Clown", "Robot"), artifactToken = true
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103"
        artist = "Jakub Kasper"
        flavorText = "Another day, another item Pietra has to add to the \"do not juggle\" database."
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f21045d6-638e-4267-b353-c2c11db8d965.jpg?1783920571"
        ruling("2022-10-07", "For example, if you rolled 1, 4, and 4, you'd create two Clown Robots. If you rolled triples, you'd create one Clown Robot.")
    }
}
