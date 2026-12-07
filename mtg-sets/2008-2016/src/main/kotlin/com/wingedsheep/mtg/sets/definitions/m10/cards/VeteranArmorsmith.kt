package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Veteran Armorsmith
 * {W}{W}
 * Creature — Human Soldier
 * 2/3
 * Other Soldier creatures you control get +0/+1.
 */
val VeteranArmorsmith = card("Veteran Armorsmith") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 3
    oracleText = "Other Soldier creatures you control get +0/+1."

    staticAbility {
        ability = ModifyStats(
            powerBonus = 0,
            toughnessBonus = 1,
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SOLDIER).youControl(), excludeSelf = true)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "38"
        artist = "Michael Komarck"
        flavorText = "\"Courage is a proud and gleaming shield. It does not bend or hide from sight. To fight with courage, we must forge in steel.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42f506b5-2e24-47fd-a41e-1e834ce48cd1.jpg"
    }
}
