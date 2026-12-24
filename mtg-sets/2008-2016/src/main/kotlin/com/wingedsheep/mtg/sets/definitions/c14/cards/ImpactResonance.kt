package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ImpactResonance = card("Impact Resonance") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Impact Resonance deals X damage divided as you choose among any number of target creatures, where " +
        "X is the greatest amount of damage dealt by a source to a permanent or player this turn."

    spell {
        val greatest = DynamicAmounts.greatestDamageDealtThisTurn()
        captureAtCast("x", greatest)
        targets(TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = greatest)
        effect = Effects.DividedDamage(total = 0, dynamicTotal = DynamicAmounts.capturedAtCast("x"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42be7ec3-4c40-43f2-b1f8-d785069d4fdc.jpg?1783938867"
        ruling("2014-11-07", "If Impact Resonance has multiple targets, and some, but not all, of them become illegal before Impact Resonance resolves, Impact Resonance will still deal damage to the remaining legal targets according to the original damage division.")
        ruling("2014-11-07", "Impact Resonance looks at the entire turn to see the greatest amount of damage dealt from a single source to a single permanent or player. For example, if the only damage dealt during the turn was Earthquake, which dealt 5 damage to each of four creatures and two players, then X is 5.")
        ruling("2014-11-07", "You determine the value for X and announce how damage will be divided as you cast Impact Resonance. Each chosen target must receive at least 1 damage. Once the value of X is determined, it won’t change, even if a source deals a greater amount of damage before Impact Resonance resolves. (Most of the time, the value of X in an effect would be determined only as the spell resolves. However, the rules state that if damage needs to be “divided,” that information is checked as the spell is put on the stack.)")
    }
}
