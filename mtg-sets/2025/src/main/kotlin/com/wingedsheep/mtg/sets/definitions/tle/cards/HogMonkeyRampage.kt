package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HogMonkeyRampage = card("Hog-Monkey Rampage") {
    manaCost = "{1}{R/G}"
    colorIdentity = "RG"
    typeLine = "Instant"
    oracleText = "Choose target creature you control and target creature an opponent controls. Put a +1/+1 counter " +
        "on the creature you control if it has power 4 or greater. Then those creatures fight each other. " +
        "(Each deals damage equal to its power to the other.)"

    spell {
        val mine = target(TargetFilter.CreatureYouControl)
        val theirs = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.If(Conditions.TargetMatchesFilter(GameObjectFilter.Creature.powerAtLeast(4), mine), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, mine)) then
            Effects.Fight(mine, theirs)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "255"
        artist = "Daniel Romanovsky"
        flavorText = "Nothing's wilder than a hog-monkey."
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97c41057-cf06-4f78-8c68-870fb763cfa6.jpg?1783904773"
    }
}
