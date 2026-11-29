package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Kite Shield
 * {0}
 * Artifact — Equipment
 *
 * Equipped creature gets +0/+3.
 * Equip {3} ({3}: Attach to target creature you control. Equip only as a sorcery.)
 */
val KiteShield = card("Kite Shield") {
    manaCost = "{0}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +0/+3.\n" +
        "Equip {3} ({3}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = ModifyStats(0, 3, GroupFilter.attachedCreature())
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "210"
        artist = "Jim Pavelec"
        flavorText = "\"To my sword I owe my glory, but to my shield I owe my life.\"\n—Sarlena, paladin of the Northern Verge"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a00d1e1-aaa4-4f4d-a887-1e477820d2c6.jpg"
    }
}
