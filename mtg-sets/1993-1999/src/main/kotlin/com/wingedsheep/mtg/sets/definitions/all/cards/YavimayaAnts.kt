package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity

val YavimayaAnts = card("Yavimaya Ants") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect"
    power = 5
    toughness = 1
    oracleText = "Trample, haste\n" +
        "Cumulative upkeep {G}{G} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)"

    keywords(Keyword.TRAMPLE, Keyword.HASTE)
    cumulativeUpkeep(ManaCost.parse("{G}{G}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "105"
        artist = "Pat Lewis"
        flavorText = "\"Few natural forces are as devastating as hunger.\"\n—Kaysa, Elder Druid of the Juniper Order"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5ded1c83-a289-4951-b72a-477a041610d3.jpg?1783947167"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if a permanent with “cumulative upkeep {1}” has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
    }
}
