package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MyrkulsEdict = card("Myrkul's Edict") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Roll a d20.\n" +
        "1—9 | Choose an opponent. That player sacrifices a creature of their choice.\n" +
        "10—19 | Each opponent sacrifices a creature of their choice.\n" +
        "20 | Each opponent sacrifices a creature with the greatest power among creatures that player " +
        "controls."

    spell {
        effect = Effects.Pipeline {
            val result = rollDiceResult(sides = 20)
            run(Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(9)), Effects.ChooseOpponent() then Effects.Sacrifice(GameObjectFilter.Creature, 1, EffectTarget.PlayerRef(Player.ChosenOpponent)), Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(19)), Effects.Sacrifice(GameObjectFilter.Creature, 1, EffectTarget.PlayerRef(Player.EachOpponent)), Effects.Sacrifice(GameObjectFilter.Creature.hasGreatestPower(), 1, EffectTarget.PlayerRef(Player.EachOpponent)))))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "135"
        artist = "SUZHIHUI"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/adc7c427-aa31-4077-8397-74a9a3802ee7.jpg?1783922758"
    }
}
