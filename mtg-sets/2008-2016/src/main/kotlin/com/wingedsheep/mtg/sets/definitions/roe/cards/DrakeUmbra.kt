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
 * Drake Umbra
 * {4}{U}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature gets +3/+3 and has flying.
 * Umbra armor
 */
val DrakeUmbra = card("Drake Umbra") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nEnchanted creature gets +3/+3 and has flying.\n" +
        "Umbra armor (If enchanted creature would be destroyed, instead remove all damage from it " +
        "and destroy this Aura.)"

    keywords(Keyword.UMBRA_ARMOR)
    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(3, 3, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "63"
        artist = "Howard Lyon"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e1f7334-658d-44da-a81c-26b258e44c26.jpg"
    }
}
