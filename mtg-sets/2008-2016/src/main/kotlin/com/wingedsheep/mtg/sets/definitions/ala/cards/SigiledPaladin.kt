package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Sigiled Paladin — Shards of Alara #27 (canonical printing)
 * {W}{W} · Creature — Human Knight · 2/2
 *
 * First strike
 * Exalted
 */
val SigiledPaladin = card("Sigiled Paladin") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    oracleText = "First strike\nExalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of turn.)"
    power = 2
    toughness = 2

    keywords(Keyword.FIRST_STRIKE, Keyword.EXALTED)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "27"
        artist = "Greg Staples"
        flavorText = "Each sigil marks the recognition of a great deed and signifies a duty owed to the one who granted it."
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b22520d-c495-4528-9b24-4aa19e046a9e.jpg?1783942579"
    }
}
