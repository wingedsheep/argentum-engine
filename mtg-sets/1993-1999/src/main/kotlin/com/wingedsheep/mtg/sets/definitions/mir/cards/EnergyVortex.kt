package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EnergyVortex = card("Energy Vortex") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose an opponent.\n" +
        "At the beginning of your upkeep, remove all vortex counters from this enchantment.\n" +
        "At the beginning of the chosen player's upkeep, this enchantment deals 3 damage to that player " +
        "unless they pay {1} for each vortex counter on this enchantment.\n" +
        "{X}: Put X vortex counters on this enchantment. Activate only during your upkeep."

    replacementEffect(EntersWithChoice(ChoiceType.OPPONENT))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.RemoveAllCountersOfType(CounterType.VORTEX, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.chosenOpponent.beginningOf(Step.UPKEEP)
        val chosen = EffectTarget.PlayerRef(Player.ChosenOpponent)
        effect = Effects.MayPay(
            cost = Effects.PayDynamicMana(DynamicAmounts.countersOnSelf(CounterType.VORTEX), payer = Player.ChosenOpponent),
            decisionMaker = chosen,
            then = Effects.Nothing,
            otherwise = Effects.DealDamage(3, chosen)
        )
    }

    activatedAbility {
        cost = Costs.Mana("{X}")
        restrictions = listOf(ActivationRestriction.DuringStep(Step.UPKEEP), ActivationRestriction.OnlyDuringYourTurn)
        effect = Effects.AddDynamicCounters(CounterType.VORTEX, DynamicAmounts.xValue(), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Tom Wänerstrand"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87e060d7-42ed-49ab-bc5c-2f3210cbd0d1.jpg?1783947111"
        ruling("2004-10-04", "Does a flat 3 damage, not 3 damage per counter.")
    }
}
