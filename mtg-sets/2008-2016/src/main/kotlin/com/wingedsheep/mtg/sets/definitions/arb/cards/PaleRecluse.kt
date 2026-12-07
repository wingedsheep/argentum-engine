package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Pale Recluse
 * {4}{G}{W}
 * Creature — Spider
 * 4/5
 *
 * Two typecycling abilities: each is its own activated ability from hand.
 */
val PaleRecluse = card("Pale Recluse") {
    manaCost = "{4}{G}{W}"
    colorIdentity = "GW"
    typeLine = "Creature — Spider"
    power = 4
    toughness = 5
    oracleText = "Reach (This creature can block creatures with flying.)\nForestcycling {2}, plainscycling {2} ({2}, Discard this card: Search your library for a Forest or Plains card, reveal it, put it into your hand, then shuffle.)"

    keywords(Keyword.REACH)
    keywordAbility(KeywordAbility.typecycling("Forest", "{2}"))
    keywordAbility(KeywordAbility.typecycling("Plains", "{2}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "74"
        artist = "Cyril Van Der Haegen"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13fad19c-fd45-45cf-b58c-82cdcdf49b06.jpg?1783942425"
    }
}
