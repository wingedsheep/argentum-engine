package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val OgreEnforcer = card("Ogre Enforcer") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre"
    power = 4
    toughness = 4
    oracleText = "This creature can't be destroyed by lethal damage unless lethal damage dealt by a single source " +
        "is marked on it."

    flags(AbilityFlag.LETHAL_DAMAGE_FROM_SINGLE_SOURCE)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Pete Venters"
        flavorText = "\"Ate up all of his siblings in the first week. A good beginning for one destined to command.\"\n—Suka, ogre matron"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0f072d6-7489-4eb0-8c53-1fa42ad806a4.jpg?1783946987"
        ruling("2004-10-04", "If its toughness falls to zero or less and it is undamaged, it will still be put into the graveyard.")
        ruling("2004-10-04", "The check for nonlethal damage is done on a per-source basis. So each source’s damage is checked independently and it is not possible to team up sources (such as creatures) in order to kill it.")
    }
}
