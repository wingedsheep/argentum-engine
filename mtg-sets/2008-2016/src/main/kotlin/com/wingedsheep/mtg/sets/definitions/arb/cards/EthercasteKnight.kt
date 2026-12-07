package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Ethercaste Knight — Alara Reborn #3 (canonical printing)
 * {W}{U} · Artifact Creature — Human Knight · 1/3
 *
 * Exalted
 */
val EthercasteKnight = card("Ethercaste Knight") {
    manaCost = "{W}{U}"
    colorIdentity = "WU"
    typeLine = "Artifact Creature — Human Knight"
    power = 1
    toughness = 3
    oracleText = "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of turn.)"

    keywords(Keyword.EXALTED)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "Steven Belledin"
        flavorText = "\"We coat ourselves in steel every day. What is etherium but the next logical step?\""
        imageUri = "https://cards.scryfall.io/normal/front/0/9/094a235d-a5b8-434e-b4b0-c982da45a54d.jpg?1783942443"
    }
}
