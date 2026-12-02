package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Razor Swine
 * {2}{R}
 * Creature — Phyrexian Boar
 * 2/1
 *
 * First strike
 * Infect
 */
val RazorSwine = card("Razor Swine") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phyrexian Boar"
    power = 2
    toughness = 1
    oracleText = "First strike\n" +
        "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    keywords(Keyword.FIRST_STRIKE, Keyword.INFECT)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "92"
        artist = "Dave Allsop"
        flavorText = "\"They aren't helping the forges. Send them to the surface.\"\n—Furnace boss, sector 12"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2fb022a3-5f9e-491e-8340-087e33f927d6.jpg?1783941306"
    }
}
