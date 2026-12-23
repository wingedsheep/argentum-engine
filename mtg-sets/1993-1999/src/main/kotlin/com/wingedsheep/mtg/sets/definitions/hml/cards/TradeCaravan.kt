package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TradeCaravan = card("Trade Caravan") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Nomad"
    power = 1
    toughness = 1
    oracleText = "At the beginning of your upkeep, put a currency counter on this creature.\n" +
        "Remove two currency counters from this creature: Untap target basic land. Activate only during an " +
        "opponent's upkeep."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.CURRENCY, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.CURRENCY, 2)
        val land = target(TargetFilter(GameObjectFilter.BasicLand))
        effect = Effects.Untap(land)
        restrictions = listOf(
            ActivationRestriction.DuringStep(Step.UPKEEP),
            ActivationRestriction.OnlyIfCondition(Conditions.IsOpponentsTurn)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "19a"
        artist = "Kaja Foglio"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fdcc821b-8125-4585-ba44-4bf8c1873fbf.jpg?1783947300"
    }
}
