package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity

val UktabiEfreet = card("Uktabi Efreet") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Efreet"
    power = 5
    toughness = 4
    oracleText = "Cumulative upkeep {G} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)"

    cumulativeUpkeep(ManaCost.parse("{G}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "143"
        artist = "Alan Rabinowitz"
        flavorText = "\"The Uktabi efreet and I have something in common: both of our mothers wanted to give us back.\"\n—Mirri of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/3678a224-d314-4108-8a39-de0c1b635b5c.jpg?1783946716"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if a permanent with “cumulative upkeep {1}” has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
    }
}
