package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Phyrexian Crusader — Mirrodin Besieged #50
 * {1}{B}{B} · Creature — Phyrexian Zombie Knight · 2/2
 *
 * First strike, protection from red and from white
 * Infect
 */
val PhyrexianCrusader = card("Phyrexian Crusader") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Zombie Knight"
    power = 2
    toughness = 2
    oracleText = "First strike, protection from red and from white\n" +
        "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    keywords(Keyword.FIRST_STRIKE, Keyword.INFECT)
    keywordAbility(KeywordAbility.protectionFrom(Color.RED))
    keywordAbility(KeywordAbility.protectionFrom(Color.WHITE))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Eric Deschamps"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32aaa8b9-987b-4809-8a54-aa29bdc18805.jpg?1783941382"
    }
}
