package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Game-Trail Changeling — Morningtide #123
 * {3}{G}{G} · Creature — Shapeshifter · 4/4
 *
 * Changeling (This card is every creature type.)
 * Trample
 */
val GameTrailChangeling = card("Game-Trail Changeling") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Shapeshifter"
    power = 4
    toughness = 4
    oracleText = "Changeling (This card is every creature type.)\nTrample"

    keywords(Keyword.CHANGELING, Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "123"
        artist = "Martina Pilcerova"
        flavorText = "\"I pity them, never knowing the pleasures of a single familiar form, but at " +
            "least they find a noble shape at times.\"\n—Desmera, perfect of Wren's Run"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bc76a7f-516f-4d0b-b024-39d5c8096a9f.jpg"
    }
}
