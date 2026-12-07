package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Sanctum Plowbeast
 * {4}{W}{U}
 * Artifact Creature — Beast
 * 3/6
 *
 * Two typecycling abilities: each is its own activated ability from hand.
 */
val SanctumPlowbeast = card("Sanctum Plowbeast") {
    manaCost = "{4}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Artifact Creature — Beast"
    power = 3
    toughness = 6
    oracleText = "Defender\nPlainscycling {2}, islandcycling {2} ({2}, Discard this card: Search your library for a Plains or Island card, reveal it, put it into your hand, then shuffle.)"

    keywords(Keyword.DEFENDER)
    keywordAbility(KeywordAbility.typecycling("Plains", "{2}"))
    keywordAbility(KeywordAbility.typecycling("Island", "{2}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10"
        artist = "Anthony Francisco"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73887514-7644-4b2b-8c67-4b7e64150478.jpg?1783942441"
    }
}
