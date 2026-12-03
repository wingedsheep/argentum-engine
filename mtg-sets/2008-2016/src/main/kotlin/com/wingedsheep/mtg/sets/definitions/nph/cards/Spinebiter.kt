package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked

/**
 * Spinebiter
 * {4}{G}{G}
 * Creature — Phyrexian Beast
 * 3/4
 *
 * Infect
 * You may have this creature assign its combat damage as though it weren't blocked.
 */
val Spinebiter = card("Spinebiter") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Beast"
    power = 3
    toughness = 4
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "You may have this creature assign its combat damage as though it weren't blocked."

    keywords(Keyword.INFECT)

    staticAbility {
        ability = AssignCombatDamageAsUnblocked()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "121"
        artist = "Jaime Jones"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cfc79ac6-ffc6-4506-9dea-e20176f960ea.jpg?1783941299"
    }
}
