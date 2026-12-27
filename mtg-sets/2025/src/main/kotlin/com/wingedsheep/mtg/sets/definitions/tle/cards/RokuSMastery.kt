package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RokuSMastery = card("Roku's Mastery") {
    manaCost = "{X}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Roku's Mastery deals X damage to target creature. If X is 4 or more, scry 2. (Look at the top two " +
        "cards of your library, then put any number of them on the bottom and the rest on top in any order.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.xValue(), t) then
            Effects.If(Conditions.CompareAmounts(DynamicAmounts.xValue(), ComparisonOperator.GTE, 4), Effects.Scry(2))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "243"
        artist = "Jo Cordisco"
        flavorText = "Though Avatar Roku mastered all four elements, nothing seemed to quell a brewing conflict like a sun-sized ball of fire."
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c6d9145b-cef7-4e39-8f62-0e5a6a1f08a3.jpg?1783904777"
    }
}
