package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhyrexianSoulgorger = card("Phyrexian Soulgorger") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Snow Artifact Creature — Phyrexian Construct"
    oracleText = "Cumulative upkeep—Sacrifice a creature. (At the beginning of your upkeep, put an age counter on this permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)"
    power = 8
    toughness = 8

    val age = DynamicAmounts.countersOnSelf(CounterType.AGE)
    cumulativeUpkeep(
        cost = Effects.Sacrifice(GameObjectFilter.Creature, age, EffectTarget.Controller),
        costText = "Sacrifice a creature",
        // Counts itself: it may be sacrificed as part of its own upkeep payment.
        canPay = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count(),
            ComparisonOperator.GTE,
            age
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141"
        artist = "Brian Snõddy"
        flavorText = "The Phyrexian minds that constructed it did not live past its awakening."
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d4325ea-2e84-4871-a8d6-a42b1d3d6765.jpg?1783943318"
        ruling("2006-07-15", "When Phyrexian Soulgorger’s cumulative upkeep ability resolves, you must either sacrifice a different creature for each age counter on Phyrexian Soulgorger or sacrifice it. You may also sacrifice it as part of its own upkeep payment.")
    }
}
