package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Spider Umbra
 * {G}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature gets +1/+1 and has reach.
 * Umbra armor
 */
val SpiderUmbra = card("Spider Umbra") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nEnchanted creature gets +1/+1 and has reach. (It can block creatures with flying.)\n" +
        "Umbra armor (If enchanted creature would be destroyed, instead remove all damage from it " +
        "and destroy this Aura.)"

    keywords(Keyword.UMBRA_ARMOR)
    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.REACH, GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "208"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e593a5b-0de6-4df2-bbda-54195400dc69.jpg"
    }
}
