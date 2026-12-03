package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Viridian Betrayers
 * {1}{G}{G}
 * Creature — Phyrexian Elf Warrior
 * 3/1
 *
 * This creature has infect as long as an opponent is poisoned.
 *
 * Ruling (2011-06-01): if it deals combat damage at the same time as a creature with infect,
 * it doesn't gain infect from that simultaneous damage — each source's infect is read before the
 * step's damage.
 */
val ViridianBetrayers = card("Viridian Betrayers") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Elf Warrior"
    power = 3
    toughness = 1
    oracleText = "This creature has infect as long as an opponent is poisoned. (It deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.INFECT, GroupFilter.source()),
            condition = Conditions.AnOpponentHasPoisonCountersAtLeast(1),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "124"
        artist = "Karl Kopinski"
        flavorText = "To secure a place in Phyrexia's ranks, they hunted their surviving kin."
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc6ea52f-4b24-45ff-99e1-4d0e1bd42875.jpg?1783941299"
    }
}
