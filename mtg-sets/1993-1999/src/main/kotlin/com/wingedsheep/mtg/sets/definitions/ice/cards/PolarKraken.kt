package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PolarKraken = card("Polar Kraken") {
    manaCost = "{8}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Kraken"
    power = 11
    toughness = 11
    oracleText = "Trample\n" +
        "This creature enters tapped.\n" +
        "Cumulative upkeep—Sacrifice a land. (At the beginning of your upkeep, put an age counter on this " +
        "permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)"

    keywords(Keyword.TRAMPLE)
    replacementEffect(EntersTapped())

    val age = DynamicAmounts.countersOnSelf(CounterType.AGE)
    cumulativeUpkeep(
        cost = Effects.Sacrifice(GameObjectFilter.Land, age, EffectTarget.Controller),
        costText = "Sacrifice a land",
        canPay = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land).count(),
            ComparisonOperator.GTE,
            age
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Mark Tedin"
        flavorText = "\"It was big. Really, really, big. No, bigger than that. It was *big!*\"\n—Arna Kennerüd, Skyknight"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/aee01e9c-0445-4228-a73a-3e5744844ed3.jpg?1783947510"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it's not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can't be made. For example, if a permanent with \"cumulative upkeep {1}\" has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
    }
}
