package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ContrabandLivestock = card("Contraband Livestock") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Exile target creature, then roll a d20.\n" +
        "1—9 | Its controller creates a 4/4 green Ox creature token.\n" +
        "10—19 | Its controller creates a 2/2 green Boar creature token.\n" +
        "20 | Its controller creates a 0/1 white Goat creature token."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Exile(t) then Effects.Pipeline {
            val result = rollDiceResult(sides = 20)
            run(Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(9)), Effects.CreateToken(
                    power = 4, toughness = 4, count = 1,
                    creatureTypes = setOf("Ox"),
                    colors = setOf(Color.GREEN),
                    controller = EffectTarget.TargetController,
                imageUri = "https://cards.scryfall.io/normal/front/6/6/6655f22c-963f-42d6-b45c-8ea5fb256785.jpg?1783922319"
            ), Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(19)), Effects.CreateToken(
                    power = 2, toughness = 2, count = 1,
                    creatureTypes = setOf("Boar"),
                    colors = setOf(Color.GREEN),
                    controller = EffectTarget.TargetController,
                    imageUri = "https://cards.scryfall.io/normal/front/a/f/afb796a0-4eb0-4fc5-bf84-92a71bec4466.jpg?1783922319"
                ), Effects.CreateToken(
                    power = 0, toughness = 1, count = 1,
                    creatureTypes = setOf("Goat"),
                    colors = setOf(Color.WHITE),
                    controller = EffectTarget.TargetController,
                    imageUri = "https://cards.scryfall.io/normal/front/5/c/5ce4f2b0-d63e-4f65-8261-ae61a8c9f591.jpg?1783922326"
                ))))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "12"
        artist = "Mark Behm"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d59299b0-91d9-4131-b8d9-614088e1ccaf.jpg?1783922817"
    }
}
