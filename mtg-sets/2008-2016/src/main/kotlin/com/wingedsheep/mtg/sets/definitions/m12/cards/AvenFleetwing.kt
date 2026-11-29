package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Aven Fleetwing
 * {3}{U}
 * Creature — Bird Soldier
 * 2 / 2
 *
 * Flying
 * Hexproof (This creature can't be the target of spells or abilities your opponents control.)
 */
val AvenFleetwing = card("Aven Fleetwing") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird Soldier"
    oracleText = "Flying\nHexproof (This creature can't be the target of spells or abilities your opponents control.)"
    power = 2
    toughness = 2

    keywords(Keyword.FLYING, Keyword.HEXPROOF)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "44"
        artist = "Wayne Reynolds"
        flavorText = "\"It was too fast, even for our veteran archers. They might as well have been blowing it kisses.\"\n—Vulok, elvish archer"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57626fd2-d101-4e23-946f-8309c9676fe5.jpg"
    }
}
