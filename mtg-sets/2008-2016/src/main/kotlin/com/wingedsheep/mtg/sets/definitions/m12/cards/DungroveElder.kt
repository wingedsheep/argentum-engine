package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Dungrove Elder
 * {2}{G}
 * Creature — Treefolk
 * * / *
 *
 * Hexproof (This creature can't be the target of spells or abilities your opponents control.)
 * Dungrove Elder's power and toughness are each equal to the number of Forests you control.
 */
val DungroveElder = card("Dungrove Elder") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk"
    oracleText = "Hexproof (This creature can't be the target of spells or abilities your opponents control.)\n" +
        "Dungrove Elder's power and toughness are each equal to the number of Forests you control."

    keywords(Keyword.HEXPROOF)

    dynamicStats(DynamicAmounts.landsWithSubtype(Subtype.FOREST))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "171"
        artist = "Matt Stewart"
        flavorText = "All the trees of the forest are his army, and every leaf his shield."
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8b4ebbf-1613-42a0-97ff-2f36dc8d984a.jpg"
    }
}
