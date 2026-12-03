package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Mirran Crusader
 * {1}{W}{W}
 * Creature — Human Knight
 * 2/2
 * Double strike, protection from black and from green
 */
val MirranCrusader = card("Mirran Crusader") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "Double strike, protection from black and from green"

    keywords(Keyword.DOUBLE_STRIKE)
    keywordAbility(KeywordAbility.protectionFrom(Color.BLACK))
    keywordAbility(KeywordAbility.protectionFrom(Color.GREEN))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Eric Deschamps"
        flavorText = "A symbol of what Mirrodin once was and hope for what it will be again."
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aaf7a821-3587-4aad-8411-fca5c96ab5c4.jpg"
    }
}
