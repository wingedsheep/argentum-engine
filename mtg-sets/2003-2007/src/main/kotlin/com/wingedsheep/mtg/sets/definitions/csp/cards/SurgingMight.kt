package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ripple
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Surging Might
 * {2}{G}
 * Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature gets +2/+2.
 * Ripple 4
 */
val SurgingMight = card("Surging Might") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+2.\n" +
        "Ripple 4 (When you cast this spell, you may reveal the top four cards of your library. " +
        "You may cast spells with the same name as this spell from among those cards without paying their " +
        "mana costs. Put the rest on the bottom of your library.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 2)
    }

    ripple(4)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "125"
        artist = "Luca Zontini"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa51adee-b343-4a03-8fa0-0d86244db5b7.jpg?1783943324"
    }
}
