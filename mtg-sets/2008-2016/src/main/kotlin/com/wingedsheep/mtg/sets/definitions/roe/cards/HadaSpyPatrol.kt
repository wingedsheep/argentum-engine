package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked

/**
 * Hada Spy Patrol
 * {1}{U}
 * Creature — Human Rogue
 * 1/1
 *
 * Level up {2}{U} ({2}{U}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-2 — 2/2, This creature can't be blocked.
 * LEVEL 3+ — 3/3, Shroud, This creature can't be blocked.
 */
val HadaSpyPatrol = card("Hada Spy Patrol") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Rogue"
    oracleText = "Level up {2}{U} ({2}{U}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-2\n2/2\nThis creature can't be blocked.\nLEVEL 3+\n3/3\n" +
        "Shroud (This creature can't be the target of spells or abilities.)\nThis creature can't be blocked."
    power = 1
    toughness = 1

    levelUp("{2}{U}")
    levelStriation(1, 2, power = 2, toughness = 2) { staticAbility(CantBeBlocked()) }
    levelStriation(3, power = 3, toughness = 3) {
        keywords(Keyword.SHROUD)
        staticAbility(CantBeBlocked())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "71"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3aeb6af-1727-4fa9-938f-13962efadd74.jpg?1783941996"
    }
}
