package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity

/**
 * Nirkana Cutthroat
 * {2}{B}
 * Creature — Vampire Warrior
 * 3/2
 *
 * Level up {2}{B} ({2}{B}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-2 — 4/3, Deathtouch
 * LEVEL 3+ — 5/4, First strike, deathtouch
 */
val NirkanaCutthroat = card("Nirkana Cutthroat") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Warrior"
    oracleText = "Level up {2}{B} ({2}{B}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-2\n4/3\nDeathtouch\nLEVEL 3+\n5/4\nFirst strike, deathtouch"
    power = 3
    toughness = 2

    levelUp("{2}{B}")
    levelStriation(1, 2, power = 4, toughness = 3) { keywords(Keyword.DEATHTOUCH) }
    levelStriation(3, power = 5, toughness = 4) { keywords(Keyword.FIRST_STRIKE, Keyword.DEATHTOUCH) }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "119"
        artist = "Erica Yang"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/341f4ea1-8101-4e2e-b824-4b0e88ea71f1.jpg?1783941983"
    }
}
