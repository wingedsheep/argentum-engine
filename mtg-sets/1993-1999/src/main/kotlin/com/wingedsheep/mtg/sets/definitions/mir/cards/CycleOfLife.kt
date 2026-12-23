package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CycleOfLife = card("Cycle of Life") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Return this enchantment to its owner's hand: Target creature you cast this turn has base power " +
        "and toughness 0/1 until your next upkeep. At the beginning of your next upkeep, put a +1/+1 " +
        "counter on that creature."

    activatedAbility {
        cost = Costs.ReturnSelfToHand
        val creature = target(TargetFilter(GameObjectFilter.Creature.youCastThisTurn()))
        effect = Effects.SetBasePowerAndToughness(0, 1, creature, Duration.UntilYourNextUpkeep) then
            Effects.CreateDelayedTrigger(
                step = Step.UPKEEP,
                fireOnPlayer = EffectTarget.PlayerRef(Player.You),
                effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature)
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "211"
        artist = "Chippy"
        flavorText = "Thus does nature assert herself."
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49b53861-97aa-4fff-9526-7d496d1717a4.jpg?1783947067"
        ruling("2004-10-04", "This does not work on creatures which are put onto the battlefield by an effect instead of by being cast.")
    }
}
