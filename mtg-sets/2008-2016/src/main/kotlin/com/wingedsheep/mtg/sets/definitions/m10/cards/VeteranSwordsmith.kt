package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Veteran Swordsmith
 * {2}{W}
 * Creature — Human Soldier
 * 3/2
 * Other Soldier creatures you control get +1/+0.
 */
val VeteranSwordsmith = card("Veteran Swordsmith") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 3
    toughness = 2
    oracleText = "Other Soldier creatures you control get +1/+0."

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 0,
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SOLDIER).youControl(), excludeSelf = true)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "39"
        artist = "Michael Komarck"
        flavorText = "\"Truth is a straight, keen edge. There are no soft angles or rounded edges. To fight for truth, we must forge in steel.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c50e0950-e1ef-4c5c-b758-e707ef026d54.jpg"
    }
}
