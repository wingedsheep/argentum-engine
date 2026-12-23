package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val HallsOfMist = card("Halls of Mist") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "Creatures that attacked during their controller's last turn can't attack."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    staticAbility {
        ability = CantAttack(GroupFilter(GameObjectFilter.Creature.attackedLastTurn()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "354"
        artist = "Mark Poole"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b926a189-90b6-47bb-b5d6-b033e57007b4.jpg?1783947452"
    }
}
