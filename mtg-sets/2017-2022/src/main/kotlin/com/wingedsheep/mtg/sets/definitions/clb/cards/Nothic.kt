package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Nothic = card("Nothic") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 4
    toughness = 3
    oracleText = "Weird Insight — When this creature dies, roll a d20.\n" +
        "1—9 | You draw a card and you lose 1 life.\n" +
        "10—19 | You draw two cards and you lose 2 life.\n" +
        "20 | You draw seven cards and you lose 7 life."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Pipeline {
            val result = rollDiceResult(sides = 20)
            run(Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(9)), Effects.DrawCards(1) then Effects.LoseLife(1, EffectTarget.Controller), Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(19)), Effects.DrawCards(2) then Effects.LoseLife(2, EffectTarget.Controller), Effects.DrawCards(7) then Effects.LoseLife(7, EffectTarget.Controller))))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "138"
        artist = "Piotr Foksowicz"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f9fd859-577f-4836-b785-1cf11808b892.jpg?1783922758"
    }
}
