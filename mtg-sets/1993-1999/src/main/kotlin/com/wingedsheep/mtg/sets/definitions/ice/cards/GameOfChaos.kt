package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GameOfChaos = card("Game of Chaos") {
    manaCost = "{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Flip a coin. If you win the flip, you gain 1 life and target opponent loses 1 life, and you " +
        "decide whether to flip again. If you lose the flip, you lose 1 life and that opponent gains 1 " +
        "life, and that player decides whether to flip again. Double the life stakes with each flip."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val stake = storeNumber(DynamicAmounts.fixed(1))
            val again = storeNumber(DynamicAmounts.fixed(0))
            fun outcome(winner: EffectTarget, loser: EffectTarget) =
                Effects.GainLife(stake.amount, winner) then Effects.LoseLife(stake.amount, loser) then
                    Effects.May(
                        effect = again.nextIteration(DynamicAmounts.fixed(1)),
                        otherwise = again.nextIteration(DynamicAmounts.fixed(0)),
                        prompt = "Flip again for double the life?",
                        decisionMaker = winner
                    )

            repeatProcess {
                run(Effects.FlipCoin(
                    wonEffect = outcome(EffectTarget.Controller, t),
                    lostEffect = outcome(t, EffectTarget.Controller)
                ))
                run(stake.nextIteration(stake.amount * 2))
                RepeatCondition.WhileCondition(Conditions.CompareAmounts(again.amount, ComparisonOperator.GTE, 1))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "186"
        artist = "Drew Tucker"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08265332-2c0e-4c42-8c51-83ac20462eed.jpg?1783947490"
        ruling("2004-10-04", "To “double the life stakes” means to double the amount of life lost or gained.")
    }
}
