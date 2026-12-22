package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity

val FirestormHellkite = card("Firestorm Hellkite") {
    manaCost = "{4}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Dragon"
    power = 6
    toughness = 6
    oracleText = "Flying, trample\n" +
        "Cumulative upkeep {U}{R} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)"

    keywords(Keyword.FLYING, Keyword.TRAMPLE)
    cumulativeUpkeep(ManaCost.parse("{U}{R}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "130"
        artist = "Pete Venters"
        flavorText = "\"If it can scar the sky with fire, do not share its destination.\"\n—Mwani, Mtenda herder"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/def23574-4a41-4323-84d9-49f58b2ca322.jpg?1783946977"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if a permanent with “cumulative upkeep {1}” has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
    }
}
