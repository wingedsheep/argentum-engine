package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Eel Umbra
 * {1}{U}
 * Enchantment — Aura
 * Flash
 * Enchant creature
 * Enchanted creature gets +1/+1.
 * Umbra armor
 */
val EelUmbra = card("Eel Umbra") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\nEnchant creature\n" +
        "Enchanted creature gets +1/+1.\n" +
        "Umbra armor (If enchanted creature would be destroyed, instead remove all damage from it " +
        "and destroy this Aura.)"

    keywords(Keyword.FLASH, Keyword.UMBRA_ARMOR)
    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Howard Lyon"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca550605-a0fc-4392-b8b6-a4f06868d9f2.jpg"
    }
}
