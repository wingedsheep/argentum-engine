package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Thunderwave = card("Thunderwave") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Roll a d20.\n" +
        "1—9 | Thunderwave deals 3 damage to each creature.\n" +
        "10—19 | You may choose a creature. Thunderwave deals 3 damage to each creature not chosen this way.\n" +
        "20 | Thunderwave deals 6 damage to each creature your opponents control."

    spell {
        effect = Effects.Pipeline {
            val result = rollDiceResult(sides = 20)
            run(Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(9)), Patterns.Group.dealDamageToAll(3, GroupFilter.AllCreatures), Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(19)), Effects.Pipeline {
                    val all = gather(GameObjectFilter.Creature)
                    val (_, hit) = chooseUpToSplit(1, all, useTargetingUI = true)
                    run(Effects.ForEachInCollection(hit, Effects.DealDamage(3, EffectTarget.IterationEntity)))
                }, Patterns.Group.dealDamageToAll(6, GroupFilter.AllCreaturesOpponentsControl))))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "201"
        artist = "Durion"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9531098-63ea-4568-81e9-80e00a5f8995.jpg?1783922727"
    }
}
