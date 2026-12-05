package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity

/**
 * Transcendent Master
 * {1}{W}{W}
 * Creature — Human Cleric Avatar
 * 3/3
 *
 * Level up {1} ({1}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 6-11 — 6/6, Lifelink
 * LEVEL 12+ — 9/9, Lifelink, indestructible
 */
val TranscendentMaster = card("Transcendent Master") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric Avatar"
    oracleText = "Level up {1} ({1}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 6-11\n6/6\nLifelink\nLEVEL 12+\n9/9\nLifelink, indestructible"
    power = 3
    toughness = 3

    levelUp("{1}")
    levelStriation(6, 11, power = 6, toughness = 6) { keywords(Keyword.LIFELINK) }
    levelStriation(12, power = 9, toughness = 9) { keywords(Keyword.LIFELINK, Keyword.INDESTRUCTIBLE) }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "51"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b007f42-9ec2-466b-8d6b-1d55c516080b.jpg?1783942000"
    }
}
