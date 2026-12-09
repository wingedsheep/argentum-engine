package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Nobilis of War
 * {R/W}{R/W}{R/W}{R/W}{R/W}
 * Creature — Spirit Avatar
 * 3/4
 * Flying
 * Attacking creatures you control get +2/+0.
 */
val NobilisOfWar = card("Nobilis of War") {
    manaCost = "{R/W}{R/W}{R/W}{R/W}{R/W}"
    colorIdentity = "RW"
    typeLine = "Creature — Spirit Avatar"
    power = 3
    toughness = 4
    oracleText = "Flying\nAttacking creatures you control get +2/+0."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifyStats(
            powerBonus = 2,
            toughnessBonus = 0,
            filter = GroupFilter(GameObjectFilter.Creature.attacking().youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "144"
        artist = "Christopher Moeller"
        flavorText = "\"A great siege is a banquet to him; a long and terrible battle, the most exquisite " +
            "delicacy.\"\n—*The Seer's Parables*"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d54ab6e-dd56-40fe-abab-a1e67b024744.jpg"
    }
}
