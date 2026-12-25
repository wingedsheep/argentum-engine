package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EarthenGoo = card("Earthen Goo") {
    manaCost = "{2}{R}"
    colorIdentity = "GR"
    typeLine = "Creature — Ooze"
    oracleText = "Trample\n" +
        "Cumulative upkeep {R} or {G} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "This creature gets +1/+1 for each age counter on it."
    power = 2
    toughness = 2

    keywords(Keyword.TRAMPLE)

    cumulativeUpkeep(ManaCost.parse("{R/G}"), costText = "{R} or {G}")

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = DynamicAmounts.countersOnSelf(CounterType.AGE),
            toughnessBonus = DynamicAmounts.countersOnSelf(CounterType.AGE),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "80"
        artist = "Nick Percival"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b347f1bf-6167-4c59-bfa6-3e921874ab9a.jpg?1783943341"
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
