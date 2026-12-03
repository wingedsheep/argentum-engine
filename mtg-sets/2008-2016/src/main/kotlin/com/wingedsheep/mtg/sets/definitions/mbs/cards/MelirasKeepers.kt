package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantReceiveCounters
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Melira's Keepers — Mirrodin Besieged #83
 * {4}{G} · Creature — Human Warrior · 4/4
 *
 * This creature can't have counters put on it.
 *
 * Every kind is barred, so infect and wither damage (which arrives as -1/-1 counters) does
 * nothing to it, and +1/+1 counters, proliferate and the like are refused too.
 */
val MelirasKeepers = card("Melira's Keepers") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Warrior"
    power = 4
    toughness = 4
    oracleText = "This creature can't have counters put on it."

    staticAbility {
        ability = CantReceiveCounters(GroupFilter.source())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "83"
        artist = "Eric Deschamps"
        flavorText = "Her warriors are the last defense against the coming storm."
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9a935b4-347c-46d9-a7c5-8c5079948959.jpg?1783941374"
    }
}
