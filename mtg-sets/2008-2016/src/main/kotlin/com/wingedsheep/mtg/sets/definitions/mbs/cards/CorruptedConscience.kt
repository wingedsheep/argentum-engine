package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Corrupted Conscience — Mirrodin Besieged #22
 * {3}{U}{U} · Enchantment — Aura
 * Enchant creature
 * You control enchanted creature.
 * Enchanted creature has infect.
 */
val CorruptedConscience = card("Corrupted Conscience") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "You control enchanted creature.\n" +
        "Enchanted creature has infect. (It deals damage to creatures in the form of -1/-1 counters " +
        "and to players in the form of poison counters.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ControlEnchantedPermanent
    }

    staticAbility {
        ability = GrantKeyword(Keyword.INFECT)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "22"
        artist = "Jason Chan"
        flavorText = "Karn's creation is now his master."
        imageUri = "https://cards.scryfall.io/normal/front/7/2/7276c584-76ed-4c20-a5ea-627c8f7751e6.jpg?1783941389"
        ruling("2011-06-01", "Multiple instances of infect on the same creature are redundant.")
    }
}
