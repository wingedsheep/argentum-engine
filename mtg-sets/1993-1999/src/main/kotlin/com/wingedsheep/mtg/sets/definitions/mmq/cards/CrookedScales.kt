package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CrookedScales = card("Crooked Scales") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{4}, {T}: Flip a coin. If you win the flip, destroy target creature an opponent controls. If you " +
        "lose the flip, destroy target creature you control unless you pay {3} and repeat this process."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        val theirs = target(TargetFilter(GameObjectFilter.Creature.opponentControls()))
        val ours = target(TargetFilter.CreatureYouControl)
        effect = Effects.Pipeline {
            val again = storeNumber(DynamicAmounts.fixed(0))
            repeatProcess {
                val stop = again.nextIteration(DynamicAmounts.fixed(0))
                run(Effects.FlipCoin(
                    wonEffect = Effects.Destroy(theirs) then stop,
                    lostEffect = Effects.MayPay(
                        cost = Effects.PayMana("{3}"),
                        then = again.nextIteration(DynamicAmounts.fixed(1)),
                        otherwise = Effects.Destroy(ours) then stop
                    )
                ))
                RepeatCondition.WhileCondition(Conditions.CompareAmounts(again.amount, ComparisonOperator.EQ, 1))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "291"
        artist = "Ron Spears"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd7084ba-cca6-4fb9-b21b-b79e7d74c5c0.jpg?1783945914"
        ruling("2004-10-04", "If you pay the {3}, you do not choose a new pair of targets when it repeats. This means that if you lose the flip, you have the choice of having your creature destroyed or paying {3} to try again to win the flip. If you lose again, you get the same choice, and so on. You can keep trying to destroy your opponent’s creature as long as you have mana to pay.")
        ruling("2004-10-04", "You choose both targets on activation, so you can only activate this when you can legally choose both targets.")
    }
}
