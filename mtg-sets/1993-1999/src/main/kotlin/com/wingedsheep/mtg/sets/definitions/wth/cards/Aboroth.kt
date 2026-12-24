package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Aboroth = card("Aboroth") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    power = 9
    toughness = 9
    oracleText = "Cumulative upkeep—Put a -1/-1 counter on this creature. (At the beginning of your upkeep, put an " +
        "age counter on this permanent, then sacrifice it unless you pay its upkeep cost for each age " +
        "counter on it.)"

    val age = DynamicAmounts.countersOnSelf(CounterType.AGE)
    cumulativeUpkeep(
        // Solemnity can leave an existing age count in place but prevent payment.
        // With no age counters the cost is zero and the creature can stay.
        cost = Effects.If(
            Conditions.CompareAmounts(age, ComparisonOperator.GT, 0),
            Effects.IfYouDo(
                action = Effects.AddDynamicCounters(CounterType.MINUS_ONE_MINUS_ONE, age, EffectTarget.Self),
                then = Effects.Nothing,
                otherwise = Effects.SacrificeTarget(EffectTarget.Self),
                successCriterion = SuccessCriterion.CountersAdded
            )
        ),
        costText = "Put a -1/-1 counter on this creature"
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Brom"
        flavorText = "The *Weatherlight* banked sharply as the colossal beast rose up to crush the lone rider. \"My bet's on the dirt,\" Gerrard said flatly."
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c72ac67-e4fb-49a1-b1e5-cd2e414bec28.jpg?1783946722"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it's not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can't be made. For example, if a permanent with \"cumulative upkeep {1}\" has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
    }
}
