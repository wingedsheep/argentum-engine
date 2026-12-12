package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Tombstalker
 * {6}{B}{B}
 * Creature — Demon
 * 5/5
 *
 * Flying
 * Delve (Each card you exile from your graveyard while casting this spell pays for {1}.)
 */
val Tombstalker = card("Tombstalker") {
    manaCost = "{6}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "Delve (Each card you exile from your graveyard while casting this spell pays for {1}.)"

    keywords(Keyword.FLYING, Keyword.DELVE)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8bd55a11-8658-4b92-9151-d6173a11991a.jpg"
    }
}
