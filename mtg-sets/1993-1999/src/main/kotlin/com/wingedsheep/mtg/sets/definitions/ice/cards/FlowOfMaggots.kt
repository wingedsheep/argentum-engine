package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter

val FlowOfMaggots = card("Flow of Maggots") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Insect"
    power = 2
    toughness = 2
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "This creature can't be blocked by non-Wall creatures."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.notSubtype(Subtype.WALL))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "125"
        artist = "Ron Spencer"
        flavorText = "\"The very earth seemed alive and made a sound like the writhing of the damned.\"\n—Lucilde Fiksdotter, Leader of the Order of the White Shield"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/6880a4d3-5cbc-4a01-9190-3565617efcc9.jpg?1783947503"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it's not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can't be made. For example, if a permanent with \"cumulative upkeep {1}\" has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
    }
}
