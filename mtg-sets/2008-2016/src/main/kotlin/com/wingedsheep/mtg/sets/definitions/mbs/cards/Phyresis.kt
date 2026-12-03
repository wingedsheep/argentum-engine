package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Phyresis — Mirrodin Besieged #49
 * {1}{B} · Enchantment — Aura
 * Enchant creature
 * Enchanted creature has infect.
 */
val Phyresis = card("Phyresis") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has infect. (It deals damage to creatures in the form of -1/-1 counters " +
        "and to players in the form of poison counters.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(Keyword.INFECT)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "49"
        artist = "Izzy"
        flavorText = "\"Perfection is at hand. You have been freed of weakness and made *compleat*.\"\n" +
            "—Sheoldred, Whispering One"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/0059d21b-0725-4806-8691-2451db36787f.jpg?1783941382"
        ruling("2011-06-01", "Multiple instances of infect on the same creature are redundant.")
    }
}
