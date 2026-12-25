package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KjeldoranJavelineer = card("Kjeldoran Javelineer") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, then " +
        "sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "{T}: This creature deals damage equal to the number of age counters on it to target attacking or " +
        "blocking creature."
    power = 1
    toughness = 2

    cumulativeUpkeep(ManaCost.parse("{1}"))

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.AttackingOrBlockingCreature)
        effect = Effects.DealDamage(DynamicAmounts.countersOnSelf(CounterType.AGE), t)
        description = "{T}: This creature deals damage equal to the number of age counters on it to target " +
            "attacking or blocking creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "11"
        artist = "Dave Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48b0776b-d1ed-4b0d-9684-99978e3e3b46.jpg?1783943370"
        ruling(
            "2008-10-01",
            "Paying cumulative upkeep is always optional. If it's not paid, the permanent with cumulative upkeep " +
                "is sacrificed. Partial payments of the total cumulative upkeep cost can't be made. For example, if a " +
                "permanent with \"cumulative upkeep {1}\" has three age counters on it when its cumulative upkeep " +
                "ability triggers, it gets another age counter and then its controller chooses to either pay {4} or " +
                "sacrifice the permanent."
        )
    }
}
