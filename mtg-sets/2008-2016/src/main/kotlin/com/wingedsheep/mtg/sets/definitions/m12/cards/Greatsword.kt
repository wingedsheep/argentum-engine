package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Greatsword
 * {3}
 * Artifact — Equipment
 *
 * Equipped creature gets +3/+0.
 * Equip {3} ({3}: Attach to target creature you control. Equip only as a sorcery.)
 */
val Greatsword = card("Greatsword") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +3/+0.\n" +
        "Equip {3} ({3}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = ModifyStats(3, 0, GroupFilter.attachedCreature())
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "209"
        artist = "Nic Klein"
        flavorText = "The only blow that matters is the killing blow."
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63b4041d-7c95-4cb9-a18b-6568db05942b.jpg"
    }
}
