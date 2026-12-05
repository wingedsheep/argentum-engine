package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Broodwarden
 * {3}{G}{G}
 * Creature — Eldrazi Drone
 * 4/4
 * Eldrazi Spawn creatures you control get +2/+1.
 */
val Broodwarden = card("Broodwarden") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Eldrazi Drone"
    power = 4
    toughness = 4
    oracleText = "Eldrazi Spawn creatures you control get +2/+1."

    staticAbility {
        ability = ModifyStats(
            powerBonus = 2,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withSubtype("Eldrazi").withSubtype("Spawn").youControl()
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "181"
        artist = "Izzy"
        flavorText = "\"The least of gods shall tower over the mightiest of mortals, and death shall reign over all.\"\n—Crypt of Agadeem inscription"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3a1ca42-0fb1-4962-8663-39fc07443aef.jpg?1783941966"
    }
}
