package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val RecruitmentDrive = card("Recruitment Drive") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Roll a d20.\n" +
        "1—9 | Create two 1/1 white Soldier creature tokens.\n" +
        "10—19 | Create two 2/2 white Knight creature tokens.\n" +
        "20 | Create three 2/2 white Knight creature tokens."

    spell {
        effect = Effects.Pipeline {
            val result = rollDiceResult(sides = 20)
            run(Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(9)), Effects.CreateToken(
                    power = 1, toughness = 1, count = 2,
                    creatureTypes = setOf("Soldier"),
                    colors = setOf(Color.WHITE),
                imageUri = "https://cards.scryfall.io/normal/front/b/5/b5000cf8-2104-4d85-95df-29efa92256f6.jpg?1783922324"
            ), Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(19)), Effects.CreateToken(
                    power = 2, toughness = 2, count = 2,
                    creatureTypes = setOf("Knight"),
                    colors = setOf(Color.WHITE),
                    imageUri = "https://cards.scryfall.io/normal/front/5/0/50633bba-9402-4d8c-a277-c370f25bd01f.jpg?1783922325"
                ), Effects.CreateToken(
                    power = 2, toughness = 2, count = 3,
                    creatureTypes = setOf("Knight"),
                    colors = setOf(Color.WHITE),
                    imageUri = "https://cards.scryfall.io/normal/front/5/0/50633bba-9402-4d8c-a277-c370f25bd01f.jpg?1783922325"
                ))))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "38"
        artist = "Diego Gisbert"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afbd2822-d161-41df-9f48-abecd5da19c4.jpg?1783922807"
    }
}
