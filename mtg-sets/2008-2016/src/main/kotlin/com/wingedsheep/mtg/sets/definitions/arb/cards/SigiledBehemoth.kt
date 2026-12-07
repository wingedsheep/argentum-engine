package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Sigiled Behemoth — Alara Reborn #79 (canonical printing)
 * {4}{G}{W} · Creature — Beast · 5/4
 *
 * Exalted
 */
val SigiledBehemoth = card("Sigiled Behemoth") {
    manaCost = "{4}{G}{W}"
    colorIdentity = "GW"
    typeLine = "Creature — Beast"
    power = 5
    toughness = 4
    oracleText = "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of turn.)"

    keywords(Keyword.EXALTED)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "Donato Giancola"
        flavorText = "\"Do not mistake a behemoth's assistance for subservience.\"\n—Mayael the Anima"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e0195ee6-c5d9-402e-8339-2caa50c4e46b.jpg?1783942425"
    }
}
