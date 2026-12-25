package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity

val PhobianPhantasm = card("Phobian Phantasm") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Illusion"
    oracleText = "Flying; fear (This creature can't be blocked except by artifact creatures and/or black creatures.)\n" +
        "Cumulative upkeep {B} (At the beginning of your upkeep, put an age counter on this permanent, then " +
        "sacrifice it unless you pay its upkeep cost for each age counter on it.)"
    power = 3
    toughness = 3

    keywords(Keyword.FLYING, Keyword.FEAR)

    cumulativeUpkeep(ManaCost.parse("{B}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "66"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a14802be-f9d4-4984-86e0-537467f37fd7.jpg?1783943347"
        ruling(
            "2008-10-01",
            "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep " +
                "is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if a " +
                "permanent with “cumulative upkeep {1}” has three age counters on it when its cumulative upkeep " +
                "ability triggers, it gets another age counter and then its controller chooses to either pay {4} or " +
                "sacrifice the permanent."
        )
    }
}
