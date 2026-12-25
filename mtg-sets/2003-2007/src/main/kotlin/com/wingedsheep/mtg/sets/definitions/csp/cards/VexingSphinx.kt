package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val VexingSphinx = card("Vexing Sphinx") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sphinx"
    oracleText = "Flying\n" +
        "Cumulative upkeep—Discard a card. (At the beginning of your upkeep, put an age counter on this permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "When this creature dies, draw a card for each age counter on it."
    power = 4
    toughness = 4

    keywords(Keyword.FLYING)

    val age = DynamicAmounts.countersOnSelf(CounterType.AGE)
    cumulativeUpkeep(
        cost = Effects.Discard(age),
        costText = "Discard a card",
        canPay = Conditions.CompareAmounts(DynamicAmounts.cardsInYourHand(), ComparisonOperator.GTE, age),
    )

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.DrawCards(DynamicAmounts.lastKnownSourceCounters(CounterType.AGE))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81cc1248-85c8-428f-ba08-96d188167eaa.jpg?1783943353"
        ruling("2022-12-08", "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if Vexing Sphinx has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either discard four cards or sacrifice it.")
    }
}
